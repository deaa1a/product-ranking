package com.glue.ranking.infrastructure.adapter.out.persistence.document;

import com.glue.ranking.domain.model.Size;
import com.glue.ranking.domain.model.Stock;

public class StockDocument {

    private String size;
    private int quantity;

    public StockDocument() {
    }

    public Stock toDomain() {
        return new Stock(Size.valueOf(size), quantity);
    }

    public static StockDocument fromDomain(Stock stock) {
        StockDocument doc = new StockDocument();
        doc.size = stock.size().name();
        doc.quantity = stock.quantity();
        return doc;
    }

    public String getSize() {
        return size;
    }

    public void setSize(String size) {
        this.size = size;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}
