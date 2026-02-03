package com.glue.ranking.application.usecase;

import com.glue.ranking.domain.model.Product;
import com.glue.ranking.domain.port.out.ProductRepository;

import java.util.List;

public class ListProductsUseCase {

    private final ProductRepository productRepository;

    public ListProductsUseCase(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<Product> execute() {
        return productRepository.findAll();
    }
}
