package com.glue.ranking.infrastructure.adapter.in.rest.dto;

import com.glue.ranking.domain.model.Stock;

public record StockResponse(String size, int quantity) {

    public static StockResponse fromDomain(Stock stock) {
        return new StockResponse(stock.size().name(), stock.quantity());
    }
}
