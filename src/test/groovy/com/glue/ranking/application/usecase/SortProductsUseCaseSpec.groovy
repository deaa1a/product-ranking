package com.glue.ranking.application.usecase

import com.glue.ranking.domain.exception.UnknownCriteriaException
import com.glue.ranking.domain.model.*
import com.glue.ranking.domain.port.in.SortingCriteriaStrategy
import com.glue.ranking.domain.port.out.ProductRepository
import spock.lang.Specification

class SortProductsUseCaseSpec extends Specification {

    ProductRepository productRepository = Mock()
    SortingCriteriaStrategy salesUnitsCriteria = Mock()
    SortingCriteriaStrategy stockRatioCriteria = Mock()
    SortingCriteriaStrategy stockTotalCriteria = Mock()

    SortProductsUseCase useCase

    def setup() {
        salesUnitsCriteria.criteriaName() >> "SALES_UNITS"
        stockRatioCriteria.criteriaName() >> "STOCK_RATIO"
        stockTotalCriteria.criteriaName() >> "STOCK_TOTAL"

        useCase = new SortProductsUseCase(
            productRepository,
            [salesUnitsCriteria, stockRatioCriteria, stockTotalCriteria]
        )
    }

    def "sorts products by SALES_UNITS only"() {
        given:
        def products = createTestProducts()
        productRepository.findAll() >> products

        salesUnitsCriteria.calculateValue(_ as Product) >> { Product p -> p.salesUnits() }

        def weights = new SortingWeights(["SALES_UNITS": 100])

        when:
        def result = useCase.execute(weights)

        then:
        result.size() == 6
        result[0].product().id().value() == "5"  // 650 sales
        result[1].product().id().value() == "1"  // 100 sales
        result[2].product().id().value() == "3"  // 80 sales
        result[3].product().id().value() == "2"  // 50 sales
        result[4].product().id().value() == "6"  // 20 sales
        result[5].product().id().value() == "4"  // 3 sales
    }

    def "sorts products by STOCK_TOTAL only"() {
        given:
        def products = createTestProducts()
        productRepository.findAll() >> products

        stockTotalCriteria.calculateValue(_ as Product) >> { Product p -> p.totalStock() }

        def weights = new SortingWeights(["STOCK_TOTAL": 100])

        when:
        def result = useCase.execute(weights)

        then:
        result.size() == 6
        result[0].product().id().value() == "4"  // 65 stock
        result[1].product().id().value() == "2"  // 53 stock
        result[2].product().id().value() == "3"  // 42 stock
        result[3].product().id().value() == "6"  // 16 stock
        result[4].product().id().value() == "1"  // 13 stock
        result[5].product().id().value() == "5"  // 1 stock
    }

    def "sorts products with balanced weights (40/30/30)"() {
        given:
        def products = createTestProducts()
        productRepository.findAll() >> products

        salesUnitsCriteria.calculateValue(_ as Product) >> { Product p -> p.salesUnits() }
        stockRatioCriteria.calculateValue(_ as Product) >> { Product p -> p.stockRatio() }
        stockTotalCriteria.calculateValue(_ as Product) >> { Product p -> p.totalStock() }

        def weights = new SortingWeights([
            "SALES_UNITS": 40,
            "STOCK_RATIO": 30,
            "STOCK_TOTAL": 30
        ])

        when:
        def result = useCase.execute(weights)

        then:
        result.size() == 6
        result[0].product().id().value() == "4"  // Best balanced score
        result[1].product().id().value() == "2"
        result[2].product().id().value() == "3"
        result[3].product().id().value() == "5"
        result[4].product().id().value() == "6"
        result[5].product().id().value() == "1"
    }

    def "throws exception for unknown criteria"() {
        given:
        productRepository.findAll() >> []
        def weights = new SortingWeights(["UNKNOWN_CRITERIA": 100])

        when:
        useCase.execute(weights)

        then:
        def exception = thrown(UnknownCriteriaException)
        exception.message.contains("UNKNOWN_CRITERIA")
    }

    def "returns empty list when no products"() {
        given:
        productRepository.findAll() >> []
        def weights = new SortingWeights(["SALES_UNITS": 100])

        when:
        def result = useCase.execute(weights)

        then:
        result.isEmpty()
    }

    def "returns score 100 when single product"() {
        given:
        def product = new Product(
            new ProductId("1"),
            "Single Product",
            100,
            [new Stock(Size.M, 10)]
        )
        productRepository.findAll() >> [product]
        def weights = new SortingWeights(["SALES_UNITS": 100])

        when:
        def result = useCase.execute(weights)

        then:
        result.size() == 1
        result[0].score() == 100.0
    }

    def "handles all products with same value in criteria"() {
        given:
        def products = [
            new Product(new ProductId("1"), "Product 1", 100, [new Stock(Size.M, 10)]),
            new Product(new ProductId("2"), "Product 2", 100, [new Stock(Size.M, 10)]),
            new Product(new ProductId("3"), "Product 3", 100, [new Stock(Size.M, 10)])
        ]
        productRepository.findAll() >> products

        salesUnitsCriteria.calculateValue(_ as Product) >> 100.0

        def weights = new SortingWeights(["SALES_UNITS": 100])

        when:
        def result = useCase.execute(weights)

        then:
        result.size() == 3
        result.every { it.score() == 0.0 }
    }

    private List<Product> createTestProducts() {
        [
            new Product(new ProductId("1"), "V-NECK BASIC SHIRT", 100, [
                new Stock(Size.S, 4), new Stock(Size.M, 9), new Stock(Size.L, 0)
            ]),
            new Product(new ProductId("2"), "CONTRASTING FABRIC T-SHIRT", 50, [
                new Stock(Size.S, 35), new Stock(Size.M, 9), new Stock(Size.L, 9)
            ]),
            new Product(new ProductId("3"), "RAISED PRINT T-SHIRT", 80, [
                new Stock(Size.S, 20), new Stock(Size.M, 2), new Stock(Size.L, 20)
            ]),
            new Product(new ProductId("4"), "PLEATED T-SHIRT", 3, [
                new Stock(Size.S, 25), new Stock(Size.M, 30), new Stock(Size.L, 10)
            ]),
            new Product(new ProductId("5"), "CONTRASTING LACE T-SHIRT", 650, [
                new Stock(Size.S, 0), new Stock(Size.M, 1), new Stock(Size.L, 0)
            ]),
            new Product(new ProductId("6"), "SLOGAN T-SHIRT", 20, [
                new Stock(Size.S, 9), new Stock(Size.M, 2), new Stock(Size.L, 5)
            ])
        ]
    }
}
