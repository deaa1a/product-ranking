package com.glue.ranking.infrastructure.adapter.out.persistence;

import com.glue.ranking.infrastructure.adapter.out.persistence.document.ProductDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface SpringDataProductRepository extends MongoRepository<ProductDocument, String> {
}
