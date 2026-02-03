package com.glue.ranking.domain.model

import com.glue.ranking.domain.exception.InvalidWeightsException
import spock.lang.Specification

class SortingWeightsSpec extends Specification {

    def "creates successfully when weights sum 100"() {
        when:
        def weights = new SortingWeights([
            "SALES_UNITS": 40,
            "STOCK_RATIO": 30,
            "STOCK_TOTAL": 30
        ])

        then:
        weights.criteriaNames().size() == 3
        weights.weightFor("SALES_UNITS") == 40
        weights.weightFor("STOCK_RATIO") == 30
        weights.weightFor("STOCK_TOTAL") == 30
    }

    def "creates successfully with single criterion at 100"() {
        when:
        def weights = new SortingWeights(["SALES_UNITS": 100])

        then:
        weights.criteriaNames().size() == 1
        weights.weightFor("SALES_UNITS") == 100
    }

    def "throws exception when weights do not sum 100"() {
        when:
        new SortingWeights([
            "SALES_UNITS": 50,
            "STOCK_RATIO": 30
        ])

        then:
        def exception = thrown(InvalidWeightsException)
        exception.message == "Weights must sum 100, current sum: 80"
    }

    def "throws exception when weights sum more than 100"() {
        when:
        new SortingWeights([
            "SALES_UNITS": 60,
            "STOCK_RATIO": 50
        ])

        then:
        def exception = thrown(InvalidWeightsException)
        exception.message == "Weights must sum 100, current sum: 110"
    }

    def "throws exception for negative weight"() {
        when:
        new SortingWeights([
            "SALES_UNITS": 110,
            "STOCK_RATIO": -10
        ])

        then:
        def exception = thrown(InvalidWeightsException)
        exception.message == "Weights cannot be negative"
    }

    def "throws exception for empty map"() {
        when:
        new SortingWeights([:])

        then:
        def exception = thrown(InvalidWeightsException)
        exception.message == "Weights cannot be empty"
    }

    def "throws exception for null map"() {
        when:
        new SortingWeights(null)

        then:
        def exception = thrown(InvalidWeightsException)
        exception.message == "Weights cannot be empty"
    }

    def "weightFor returns 0 for unknown criteria"() {
        given:
        def weights = new SortingWeights(["SALES_UNITS": 100])

        expect:
        weights.weightFor("UNKNOWN") == 0
    }

    def "weights map is immutable"() {
        given:
        def originalMap = ["SALES_UNITS": 100] as HashMap
        def weights = new SortingWeights(originalMap)

        when:
        originalMap["NEW_CRITERIA"] = 50

        then:
        weights.criteriaNames().size() == 1
        !weights.criteriaNames().contains("NEW_CRITERIA")
    }
}
