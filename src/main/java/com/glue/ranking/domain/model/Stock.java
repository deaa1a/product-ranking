package com.glue.ranking.domain.model;

public record Stock(Size size, int quantity) {

    public Stock {
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative");
        }
    }

    public boolean hasStock() {
        return quantity > 0;
    }
}
