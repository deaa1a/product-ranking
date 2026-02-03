package com.glue.ranking.domain.port.out;

import com.glue.ranking.domain.model.Product;
import com.glue.ranking.domain.model.ProductId;

import java.util.List;
import java.util.Optional;

public interface ProductRepository {

    List<Product> findAll();

    Optional<Product> findById(ProductId id);

    Product save(Product product);
}
