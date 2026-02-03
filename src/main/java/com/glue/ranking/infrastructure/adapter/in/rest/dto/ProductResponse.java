package com.glue.ranking.infrastructure.adapter.in.rest.dto;

import com.glue.ranking.domain.model.Product;

import java.util.List;

public record ProductResponse(
        String id,
        String name,
        int salesUnits,
        List<StockResponse> stocks
) {
    public static ProductResponse fromDomain(Product product) {
        List<StockResponse> stockResponses = product.stocks().stream()
                .map(StockResponse::fromDomain)
                .toList();
        return new ProductResponse(
                product.id().value(),
                product.name(),
                product.salesUnits(),
                stockResponses
        );
    }
}
