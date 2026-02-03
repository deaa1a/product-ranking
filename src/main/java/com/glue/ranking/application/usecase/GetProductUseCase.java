package com.glue.ranking.application.usecase;

import com.glue.ranking.domain.exception.ProductNotFoundException;
import com.glue.ranking.domain.model.Product;
import com.glue.ranking.domain.model.ProductId;
import com.glue.ranking.domain.port.out.ProductRepository;

public class GetProductUseCase {

    private final ProductRepository productRepository;

    public GetProductUseCase(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public Product execute(ProductId id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }
}
