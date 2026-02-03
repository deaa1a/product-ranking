package com.glue.ranking.application.usecase;

import com.glue.ranking.domain.model.Product;
import com.glue.ranking.domain.port.out.ProductRepository;

public class CreateProductUseCase {

    private final ProductRepository productRepository;

    public CreateProductUseCase(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public Product execute(Product product) {
        return productRepository.save(product);
    }
}
