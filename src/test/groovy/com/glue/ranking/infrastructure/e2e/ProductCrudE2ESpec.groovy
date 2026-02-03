package com.glue.ranking.infrastructure.e2e

import com.glue.ranking.Application
import com.glue.ranking.infrastructure.adapter.out.persistence.SpringDataProductRepository
import com.glue.ranking.infrastructure.adapter.out.persistence.document.ProductDocument
import com.glue.ranking.infrastructure.adapter.out.persistence.document.StockDocument
import io.restassured.RestAssured
import io.restassured.http.ContentType
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.testcontainers.containers.MongoDBContainer
import org.testcontainers.spock.Testcontainers
import spock.lang.Specification

import static io.restassured.RestAssured.given

@Testcontainers
@SpringBootTest(classes = Application, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ProductCrudE2ESpec extends Specification {

    static MongoDBContainer mongoDBContainer = new MongoDBContainer("mongo:7")
            .withExposedPorts(27017)

    @LocalServerPort
    int port

    @Autowired
    SpringDataProductRepository repository

    @DynamicPropertySource
    static void setProperties(DynamicPropertyRegistry registry) {
        mongoDBContainer.start()
        registry.add("spring.data.mongodb.uri", mongoDBContainer::getReplicaSetUrl)
    }

    def setup() {
        RestAssured.port = port
        repository.deleteAll()
    }

    def "GET /api/products returns all products"() {
        given:
        insertTestProduct("1", "Product 1", 100)
        insertTestProduct("2", "Product 2", 200)

        when:
        def response = given()
            .contentType(ContentType.JSON)
        .when()
            .get("/api/products")
        .then()
            .statusCode(200)
            .extract()
            .response()

        then:
        def products = response.jsonPath().getList("")
        products.size() == 2
    }

    def "GET /api/products/{id} returns product by id"() {
        given:
        insertTestProduct("1", "V-NECK BASIC SHIRT", 100)

        when:
        def response = given()
            .contentType(ContentType.JSON)
        .when()
            .get("/api/products/1")
        .then()
            .statusCode(200)
            .extract()
            .response()

        then:
        response.jsonPath().getString("id") == "1"
        response.jsonPath().getString("name") == "V-NECK BASIC SHIRT"
        response.jsonPath().getInt("salesUnits") == 100
    }

    def "GET /api/products/{id} returns 404 when product not found"() {
        when:
        def response = given()
            .contentType(ContentType.JSON)
        .when()
            .get("/api/products/999")
        .then()
            .statusCode(404)
            .extract()
            .response()

        then:
        response.jsonPath().getString("code") == "PRODUCT_NOT_FOUND"
    }

    def "POST /api/products creates a new product"() {
        when:
        def response = given()
            .contentType(ContentType.JSON)
            .body('''
                {
                    "name": "NEW T-SHIRT",
                    "salesUnits": 50,
                    "stocks": [
                        {"size": "S", "quantity": 10},
                        {"size": "M", "quantity": 15},
                        {"size": "L", "quantity": 5}
                    ]
                }
            ''')
        .when()
            .post("/api/products")
        .then()
            .statusCode(201)
            .extract()
            .response()

        then:
        response.jsonPath().getString("name") == "NEW T-SHIRT"
        response.jsonPath().getInt("salesUnits") == 50
        response.jsonPath().getList("stocks").size() == 3
    }

    def "PUT /api/products/{id} updates an existing product"() {
        given:
        insertTestProduct("1", "OLD NAME", 100)

        when:
        def response = given()
            .contentType(ContentType.JSON)
            .body('''
                {
                    "name": "UPDATED NAME",
                    "salesUnits": 200,
                    "stocks": [
                        {"size": "S", "quantity": 20},
                        {"size": "M", "quantity": 30},
                        {"size": "L", "quantity": 10}
                    ]
                }
            ''')
        .when()
            .put("/api/products/1")
        .then()
            .statusCode(200)
            .extract()
            .response()

        then:
        response.jsonPath().getString("name") == "UPDATED NAME"
        response.jsonPath().getInt("salesUnits") == 200

        and:
        def updated = repository.findById("1").get()
        updated.getName() == "UPDATED NAME"
        updated.getSalesUnits() == 200
    }

    def "PUT /api/products/{id} returns 404 when product not found"() {
        when:
        def response = given()
            .contentType(ContentType.JSON)
            .body('''
                {
                    "name": "UPDATED NAME",
                    "salesUnits": 200,
                    "stocks": [{"size": "S", "quantity": 10}]
                }
            ''')
        .when()
            .put("/api/products/999")
        .then()
            .statusCode(404)
            .extract()
            .response()

        then:
        response.jsonPath().getString("code") == "PRODUCT_NOT_FOUND"
    }

    private void insertTestProduct(String id, String name, int salesUnits) {
        def doc = new ProductDocument()
        doc.setId(id)
        doc.setName(name)
        doc.setSalesUnits(salesUnits)

        def stock = new StockDocument()
        stock.setSize("M")
        stock.setQuantity(10)
        doc.setStocks([stock])

        repository.save(doc)
    }
}
