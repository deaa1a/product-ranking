package com.glue.ranking.infrastructure.adapter.out.persistence;

import com.glue.ranking.domain.model.Product;
import com.glue.ranking.domain.model.ProductId;
import com.glue.ranking.domain.port.out.ProductRepository;
import com.glue.ranking.infrastructure.adapter.out.persistence.document.ProductDocument;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class MongoProductRepository implements ProductRepository {

    private final SpringDataProductRepository springRepository;

    public MongoProductRepository(SpringDataProductRepository springRepository) {
        this.springRepository = springRepository;
    }

    @Override
    public List<Product> findAll() {
        return springRepository.findAll().stream()
                .map(ProductDocument::toDomain)
                .toList();
    }

    @Override
    public Optional<Product> findById(ProductId id) {
        return springRepository.findById(String.valueOf(id.value()))
                .map(ProductDocument::toDomain);
    }

    @Override
    public Product save(Product product) {
        ProductDocument document = ProductDocument.fromDomain(product);
        ProductDocument saved = springRepository.save(document);
        return saved.toDomain();
    }
}
