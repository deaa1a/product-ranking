package com.glue.ranking.domain.port.in;

import com.glue.ranking.domain.model.Product;

public interface SortingCriteriaStrategy {

    String criteriaName();

    double calculateValue(Product product);
}
