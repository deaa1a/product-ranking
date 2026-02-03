package com.glue.ranking.domain.model;

public record ProductId(String value) {

    public ProductId {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("ProductId value cannot be null or empty");
        }
    }
}
