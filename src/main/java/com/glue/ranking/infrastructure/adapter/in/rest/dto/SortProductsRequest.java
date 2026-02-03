package com.glue.ranking.infrastructure.adapter.in.rest.dto;

import com.glue.ranking.domain.model.SortingWeights;
import jakarta.validation.constraints.NotEmpty;

import java.util.Map;

public record SortProductsRequest(
        @NotEmpty(message = "Criteria cannot be empty")
        Map<String, Integer> criteria
) {
    public SortingWeights toDomain() {
        return new SortingWeights(criteria);
    }
}
