package com.glue.ranking.infrastructure.strategy;

import com.glue.ranking.domain.model.Product;
import com.glue.ranking.domain.port.in.SortingCriteriaStrategy;
import org.springframework.stereotype.Component;

@Component
public class StockTotalCriteria implements SortingCriteriaStrategy {

    @Override
    public String criteriaName() {
        return "STOCK_TOTAL";
    }

    @Override
    public double calculateValue(Product product) {
        return product.totalStock();
    }
}
