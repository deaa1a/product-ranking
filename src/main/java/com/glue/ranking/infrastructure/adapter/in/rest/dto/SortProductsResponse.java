package com.glue.ranking.infrastructure.adapter.in.rest.dto;

import com.glue.ranking.domain.model.ScoredProduct;

import java.util.List;

public record SortProductsResponse(List<ScoredProductResponse> products) {

    public static SortProductsResponse fromDomain(List<ScoredProduct> scoredProducts) {
        List<ScoredProductResponse> responses = scoredProducts.stream()
                .map(ScoredProductResponse::fromDomain)
                .toList();
        return new SortProductsResponse(responses);
    }
}
