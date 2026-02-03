package com.glue.ranking.infrastructure.strategy;

import com.glue.ranking.domain.model.Product;
import com.glue.ranking.domain.port.in.SortingCriteriaStrategy;
import org.springframework.stereotype.Component;

@Component
public class SalesUnitsCriteria implements SortingCriteriaStrategy {

    @Override
    public String criteriaName() {
        return "SALES_UNITS";
    }

    @Override
    public double calculateValue(Product product) {
        return product.salesUnits();
    }
}
