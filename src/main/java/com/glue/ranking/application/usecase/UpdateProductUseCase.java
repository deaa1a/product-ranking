package com.glue.ranking.application.usecase;

import com.glue.ranking.domain.exception.ProductNotFoundException;
import com.glue.ranking.domain.model.Product;
import com.glue.ranking.domain.model.ProductId;
import com.glue.ranking.domain.model.Stock;
import com.glue.ranking.domain.port.out.ProductRepository;

import java.util.List;

public class UpdateProductUseCase {

    private final ProductRepository productRepository;

    public UpdateProductUseCase(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public Product execute(ProductId id, String name, int salesUnits, List<Stock> stocks) {
        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));

        Product updatedProduct = new Product(id, name, salesUnits, stocks);

        return productRepository.save(updatedProduct);
    }
}
