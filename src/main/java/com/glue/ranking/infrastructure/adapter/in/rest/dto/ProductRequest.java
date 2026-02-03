package com.glue.ranking.infrastructure.adapter.in.rest.dto;

import com.glue.ranking.domain.model.Product;
import com.glue.ranking.domain.model.ProductId;
import com.glue.ranking.domain.model.Stock;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record ProductRequest(
        @NotBlank(message = "Name is required")
        String name,
        @Min(value = 0, message = "Sales units must be non-negative")
        int salesUnits,
        @NotEmpty(message = "Stocks cannot be empty")
        @Valid
        List<StockRequest> stocks
) {
    public Product toDomain() {
        List<Stock> domainStocks = stocks.stream()
                .map(StockRequest::toDomain)
                .toList();
        return new Product(null, name, salesUnits, domainStocks);
    }

    public List<Stock> stocksToDomain() {
        return stocks.stream()
                .map(StockRequest::toDomain)
                .toList();
    }
}
