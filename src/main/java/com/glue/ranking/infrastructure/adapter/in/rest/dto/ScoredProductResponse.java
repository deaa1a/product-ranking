package com.glue.ranking.infrastructure.adapter.in.rest.dto;

import com.glue.ranking.domain.model.ScoredProduct;

import java.util.List;

public record ScoredProductResponse(
        String id,
        String name,
        int salesUnits,
        List<StockResponse> stocks,
        double score
) {

    public static ScoredProductResponse fromDomain(ScoredProduct scored) {
        List<StockResponse> stockResponses = scored.product().stocks().stream()
                .map(StockResponse::fromDomain)
                .toList();

        return new ScoredProductResponse(
                scored.product().id().value(),
                scored.product().name(),
                scored.product().salesUnits(),
                stockResponses,
                scored.score()
        );
    }
}
