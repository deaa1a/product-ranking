package com.glue.ranking.infrastructure.adapter.in.rest;

import com.glue.ranking.application.usecase.*;
import com.glue.ranking.domain.model.Product;
import com.glue.ranking.domain.model.ProductId;
import com.glue.ranking.domain.model.ScoredProduct;
import com.glue.ranking.domain.model.SortingWeights;
import com.glue.ranking.infrastructure.adapter.in.rest.dto.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final SortProductsUseCase sortProductsUseCase;
    private final ListProductsUseCase listProductsUseCase;
    private final GetProductUseCase getProductUseCase;
    private final CreateProductUseCase createProductUseCase;
    private final UpdateProductUseCase updateProductUseCase;

    public ProductController(SortProductsUseCase sortProductsUseCase,
                             ListProductsUseCase listProductsUseCase,
                             GetProductUseCase getProductUseCase,
                             CreateProductUseCase createProductUseCase,
                             UpdateProductUseCase updateProductUseCase) {
        this.sortProductsUseCase = sortProductsUseCase;
        this.listProductsUseCase = listProductsUseCase;
        this.getProductUseCase = getProductUseCase;
        this.createProductUseCase = createProductUseCase;
        this.updateProductUseCase = updateProductUseCase;
    }

    @PostMapping("/sort")
    public SortProductsResponse sort(@RequestBody @Valid SortProductsRequest request) {
        SortingWeights weights = request.toDomain();
        List<ScoredProduct> sorted = sortProductsUseCase.execute(weights);
        return SortProductsResponse.fromDomain(sorted);
    }

    @GetMapping
    public List<ProductResponse> list() {
        List<Product> products = listProductsUseCase.execute();
        return products.stream()
                .map(ProductResponse::fromDomain)
                .toList();
    }

    @GetMapping("/{id}")
    public ProductResponse get(@PathVariable String id) {
        Product product = getProductUseCase.execute(new ProductId(id));
        return ProductResponse.fromDomain(product);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse create(@RequestBody @Valid ProductRequest request) {
        Product product = createProductUseCase.execute(request.toDomain());
        return ProductResponse.fromDomain(product);
    }

    @PutMapping("/{id}")
    public ProductResponse update(@PathVariable String id,
                                  @RequestBody @Valid ProductRequest request) {
        Product updated = updateProductUseCase.execute(
                new ProductId(id),
                request.name(),
                request.salesUnits(),
                request.stocksToDomain()
        );
        return ProductResponse.fromDomain(updated);
    }
}
