package com.glue.ranking.domain.model

import spock.lang.Specification

class ProductSpec extends Specification {

    def "stockRatio returns 1.0 when all sizes have stock"() {
        given:
        def product = createProduct([
            new Stock(Size.S, 10),
            new Stock(Size.M, 5),
            new Stock(Size.L, 3)
        ])

        expect:
        product.stockRatio() == 1.0
    }

    def "stockRatio returns 0.67 when 2 of 3 sizes have stock"() {
        given:
        def product = createProduct([
            new Stock(Size.S, 4),
            new Stock(Size.M, 9),
            new Stock(Size.L, 0)
        ])

        expect:
        Math.abs(product.stockRatio() - 0.6666666666666666) < 0.001
    }

    def "stockRatio returns 0.33 when 1 of 3 sizes has stock"() {
        given:
        def product = createProduct([
            new Stock(Size.S, 0),
            new Stock(Size.M, 1),
            new Stock(Size.L, 0)
        ])

        expect:
        Math.abs(product.stockRatio() - 0.3333333333333333) < 0.001
    }

    def "stockRatio returns 0.0 when no stocks"() {
        given:
        def product = createProduct([])

        expect:
        product.stockRatio() == 0.0
    }

    def "stockRatio returns 0.0 when all sizes have zero stock"() {
        given:
        def product = createProduct([
            new Stock(Size.S, 0),
            new Stock(Size.M, 0),
            new Stock(Size.L, 0)
        ])

        expect:
        product.stockRatio() == 0.0
    }

    def "totalStock sums all quantities correctly"() {
        given:
        def product = createProduct([
            new Stock(Size.S, 4),
            new Stock(Size.M, 9),
            new Stock(Size.L, 0)
        ])

        expect:
        product.totalStock() == 13
    }

    def "totalStock returns 0 when stocks is empty"() {
        given:
        def product = createProduct([])

        expect:
        product.totalStock() == 0
    }

    def "hasAvailableStock returns true when at least one size has stock"() {
        given:
        def product = createProduct([
            new Stock(Size.S, 0),
            new Stock(Size.M, 1),
            new Stock(Size.L, 0)
        ])

        expect:
        product.hasAvailableStock()
    }

    def "hasAvailableStock returns false when no size has stock"() {
        given:
        def product = createProduct([
            new Stock(Size.S, 0),
            new Stock(Size.M, 0),
            new Stock(Size.L, 0)
        ])

        expect:
        !product.hasAvailableStock()
    }

    def "updateStock updates the correct size"() {
        given:
        def product = createProduct([
            new Stock(Size.S, 5),
            new Stock(Size.M, 10),
            new Stock(Size.L, 3)
        ])

        when:
        product.updateStock(Size.M, 20)

        then:
        product.stocks().find { it.size() == Size.M }.quantity() == 20
        product.stocks().find { it.size() == Size.S }.quantity() == 5
        product.stocks().find { it.size() == Size.L }.quantity() == 3
    }

    def "updateStock throws exception for negative quantity"() {
        given:
        def product = createProduct([new Stock(Size.S, 5)])

        when:
        product.updateStock(Size.S, -1)

        then:
        thrown(IllegalArgumentException)
    }

    def "addSales increments sales units"() {
        given:
        def product = new Product(new ProductId("1"), "Test", 100, [])

        when:
        product.addSales(50)

        then:
        product.salesUnits() == 150
    }

    def "addSales throws exception for negative units"() {
        given:
        def product = new Product(new ProductId("1"), "Test", 100, [])

        when:
        product.addSales(-10)

        then:
        thrown(IllegalArgumentException)
    }

    def "rename changes the product name"() {
        given:
        def product = new Product(new ProductId("1"), "Old Name", 0, [])

        when:
        product.rename("New Name")

        then:
        product.name() == "New Name"
    }

    def "rename throws exception for empty name"() {
        given:
        def product = new Product(new ProductId("1"), "Test", 0, [])

        when:
        product.rename("")

        then:
        thrown(IllegalArgumentException)
    }

    def "rename throws exception for null name"() {
        given:
        def product = new Product(new ProductId("1"), "Test", 0, [])

        when:
        product.rename(null)

        then:
        thrown(IllegalArgumentException)
    }

    def "rename throws exception for blank name"() {
        given:
        def product = new Product(new ProductId("1"), "Test", 0, [])

        when:
        product.rename("   ")

        then:
        thrown(IllegalArgumentException)
    }

    private Product createProduct(List<Stock> stocks) {
        new Product(new ProductId("1"), "Test Product", 100, stocks)
    }
}
