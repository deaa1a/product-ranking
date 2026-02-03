package com.glue.ranking.infrastructure.adapter.in.rest.dto;

import com.glue.ranking.domain.model.Size;
import com.glue.ranking.domain.model.Stock;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record StockRequest(
        @NotBlank(message = "Size is required")
        String size,
        @Min(value = 0, message = "Quantity must be non-negative")
        int quantity
) {
    public Stock toDomain() {
        return new Stock(Size.valueOf(size), quantity);
    }
}
