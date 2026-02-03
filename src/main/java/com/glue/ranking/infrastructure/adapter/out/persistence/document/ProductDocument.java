package com.glue.ranking.infrastructure.adapter.out.persistence.document;

import com.glue.ranking.domain.model.Product;
import com.glue.ranking.domain.model.ProductId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Document(collection = "products")
public class ProductDocument {

    @Id
    private String id;
    private String name;
    private int salesUnits;
    private List<StockDocument> stocks;

    public ProductDocument() {
    }

    public Product toDomain() {
        return new Product(
                new ProductId(id),
                name,
                salesUnits,
                stocks.stream().map(StockDocument::toDomain).toList()
        );
    }

    public static ProductDocument fromDomain(Product product) {
        ProductDocument doc = new ProductDocument();
        if (product.id() != null) {
            doc.id = product.id().value();
        }
        doc.name = product.name();
        doc.salesUnits = product.salesUnits();
        doc.stocks = product.stocks().stream()
                .map(StockDocument::fromDomain)
                .toList();
        return doc;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getSalesUnits() {
        return salesUnits;
    }

    public void setSalesUnits(int salesUnits) {
        this.salesUnits = salesUnits;
    }

    public List<StockDocument> getStocks() {
        return stocks;
    }

    public void setStocks(List<StockDocument> stocks) {
        this.stocks = stocks;
    }
}
