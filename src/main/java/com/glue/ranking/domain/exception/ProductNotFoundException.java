package com.glue.ranking.domain.exception;

import com.glue.ranking.domain.model.ProductId;

public class ProductNotFoundException extends RuntimeException {

    public ProductNotFoundException(ProductId id) {
        super("Product not found with id: " + id.value());
    }
}
