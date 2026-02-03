package com.glue.ranking.domain.model

import spock.lang.Specification

class StockSpec extends Specification {

    def "hasStock returns true when quantity is greater than zero"() {
        given:
        def stock = new Stock(Size.M, 5)

        expect:
        stock.hasStock()
    }

    def "hasStock returns false when quantity is zero"() {
        given:
        def stock = new Stock(Size.L, 0)

        expect:
        !stock.hasStock()
    }

    def "constructor throws exception when quantity is negative"() {
        when:
        new Stock(Size.S, -1)

        then:
        def exception = thrown(IllegalArgumentException)
        exception.message == "Quantity cannot be negative"
    }

    def "stock is immutable"() {
        given:
        def stock = new Stock(Size.M, 10)

        expect:
        stock.size() == Size.M
        stock.quantity() == 10
    }
}
