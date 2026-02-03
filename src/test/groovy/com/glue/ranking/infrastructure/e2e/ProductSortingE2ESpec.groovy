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
class ProductSortingE2ESpec extends Specification {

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
        insertTestProducts()
    }

    def "sorts products by SALES_UNITS only - order should be 5,1,3,2,6,4"() {
        when:
        def response = given()
            .contentType(ContentType.JSON)
            .body('{"criteria": {"SALES_UNITS": 100}}')
        .when()
            .post("/api/products/sort")
        .then()
            .statusCode(200)
            .extract()
            .response()

        then:
        def products = response.jsonPath().getList("products")
        products.size() == 6
        products[0].id == "5"
        products[1].id == "1"
        products[2].id == "3"
        products[3].id == "2"
        products[4].id == "6"
        products[5].id == "4"
    }

    def "returns full product information in sorted response"() {
        when:
        def response = given()
            .contentType(ContentType.JSON)
            .body('{"criteria": {"SALES_UNITS": 100}}')
        .when()
            .post("/api/products/sort")
        .then()
            .statusCode(200)
            .extract()
            .response()

        then: "first product should be id=5 (CONTRASTING LACE T-SHIRT with 650 sales)"
        def firstProduct = response.jsonPath().getMap("products[0]")
        firstProduct.id == "5"
        firstProduct.name == "CONTRASTING LACE T-SHIRT"
        firstProduct.salesUnits == 650
        firstProduct.score == 100.0

        and: "stocks should be included"
        def stocks = response.jsonPath().getList("products[0].stocks")
        stocks.size() == 3
        stocks.find { it.size == "S" }.quantity == 0
        stocks.find { it.size == "M" }.quantity == 1
        stocks.find { it.size == "L" }.quantity == 0
    }

    def "sorts products by STOCK_TOTAL only - order should be 4,2,3,6,1,5"() {
        when:
        def response = given()
            .contentType(ContentType.JSON)
            .body('{"criteria": {"STOCK_TOTAL": 100}}')
        .when()
            .post("/api/products/sort")
        .then()
            .statusCode(200)
            .extract()
            .response()

        then:
        def products = response.jsonPath().getList("products")
        products.size() == 6
        products[0].id == "4"
        products[1].id == "2"
        products[2].id == "3"
        products[3].id == "6"
        products[4].id == "1"
        products[5].id == "5"
    }

    def "sorts products with balanced weights (40/30/30) - order should be 4,2,3,5,6,1"() {
        when:
        def response = given()
            .contentType(ContentType.JSON)
            .body('{"criteria": {"SALES_UNITS": 40, "STOCK_RATIO": 30, "STOCK_TOTAL": 30}}')
        .when()
            .post("/api/products/sort")
        .then()
            .statusCode(200)
            .extract()
            .response()

        then:
        def products = response.jsonPath().getList("products")
        products.size() == 6
        products[0].id == "4"
        products[1].id == "2"
        products[2].id == "3"
        products[3].id == "5"
        products[4].id == "6"
        products[5].id == "1"
    }

    def "returns 400 when percentages do not sum 100"() {
        when:
        def response = given()
            .contentType(ContentType.JSON)
            .body('{"criteria": {"SALES_UNITS": 50, "STOCK_RATIO": 30}}')
        .when()
            .post("/api/products/sort")
        .then()
            .statusCode(400)
            .extract()
            .response()

        then:
        response.jsonPath().getString("code") == "INVALID_WEIGHTS"
        response.jsonPath().getString("error").contains("100")
    }

    def "returns 400 for unknown criteria"() {
        when:
        def response = given()
            .contentType(ContentType.JSON)
            .body('{"criteria": {"UNKNOWN_CRITERIA": 100}}')
        .when()
            .post("/api/products/sort")
        .then()
            .statusCode(400)
            .extract()
            .response()

        then:
        response.jsonPath().getString("code") == "UNKNOWN_CRITERIA"
        response.jsonPath().getString("error").contains("UNKNOWN_CRITERIA")
    }

    def "returns empty list when no products"() {
        given:
        repository.deleteAll()

        when:
        def response = given()
            .contentType(ContentType.JSON)
            .body('{"criteria": {"SALES_UNITS": 100}}')
        .when()
            .post("/api/products/sort")
        .then()
            .statusCode(200)
            .extract()
            .response()

        then:
        def products = response.jsonPath().getList("products")
        products.isEmpty()
    }

    private void insertTestProducts() {
        def products = [
            createProductDocument("1", "V-NECK BASIC SHIRT", 100, [
                createStock("S", 4), createStock("M", 9), createStock("L", 0)
            ]),
            createProductDocument("2", "CONTRASTING FABRIC T-SHIRT", 50, [
                createStock("S", 35), createStock("M", 9), createStock("L", 9)
            ]),
            createProductDocument("3", "RAISED PRINT T-SHIRT", 80, [
                createStock("S", 20), createStock("M", 2), createStock("L", 20)
            ]),
            createProductDocument("4", "PLEATED T-SHIRT", 3, [
                createStock("S", 25), createStock("M", 30), createStock("L", 10)
            ]),
            createProductDocument("5", "CONTRASTING LACE T-SHIRT", 650, [
                createStock("S", 0), createStock("M", 1), createStock("L", 0)
            ]),
            createProductDocument("6", "SLOGAN T-SHIRT", 20, [
                createStock("S", 9), createStock("M", 2), createStock("L", 5)
            ])
        ]
        repository.saveAll(products)
    }

    private ProductDocument createProductDocument(String id, String name, int salesUnits, List<StockDocument> stocks) {
        def doc = new ProductDocument()
        doc.setId(id)
        doc.setName(name)
        doc.setSalesUnits(salesUnits)
        doc.setStocks(stocks)
        return doc
    }

    private StockDocument createStock(String size, int quantity) {
        def stock = new StockDocument()
        stock.setSize(size)
        stock.setQuantity(quantity)
        return stock
    }
}
