package com.glue.ranking.infrastructure.config;

import com.glue.ranking.application.usecase.*;
import com.glue.ranking.domain.port.in.SortingCriteriaStrategy;
import com.glue.ranking.domain.port.out.ProductRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class BeanConfiguration {

    @Bean
    public SortProductsUseCase sortProductsUseCase(ProductRepository productRepository,
                                                    List<SortingCriteriaStrategy> strategies) {
        return new SortProductsUseCase(productRepository, strategies);
    }

    @Bean
    public ListProductsUseCase listProductsUseCase(ProductRepository productRepository) {
        return new ListProductsUseCase(productRepository);
    }

    @Bean
    public GetProductUseCase getProductUseCase(ProductRepository productRepository) {
        return new GetProductUseCase(productRepository);
    }

    @Bean
    public CreateProductUseCase createProductUseCase(ProductRepository productRepository) {
        return new CreateProductUseCase(productRepository);
    }

    @Bean
    public UpdateProductUseCase updateProductUseCase(ProductRepository productRepository) {
        return new UpdateProductUseCase(productRepository);
    }
}
