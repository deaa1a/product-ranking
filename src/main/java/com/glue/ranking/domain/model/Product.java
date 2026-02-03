package com.glue.ranking.domain.model;

import java.util.ArrayList;
import java.util.List;

public class Product {

    private final ProductId id;
    private String name;
    private int salesUnits;
    private List<Stock> stocks;

    public Product(ProductId id, String name, int salesUnits, List<Stock> stocks) {
        this.id = id;
        this.name = name;
        this.salesUnits = salesUnits;
        this.stocks = new ArrayList<>(stocks);
    }

    public double stockRatio() {
        if (stocks.isEmpty()) {
            return 0.0;
        }
        long sizesWithStock = stocks.stream()
                .filter(Stock::hasStock)
                .count();
        return (double) sizesWithStock / stocks.size();
    }

    public int totalStock() {
        return stocks.stream()
                .mapToInt(Stock::quantity)
                .sum();
    }

    public boolean hasAvailableStock() {
        return stocks.stream().anyMatch(Stock::hasStock);
    }

    public void updateStock(Size size, int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative");
        }
        stocks = stocks.stream()
                .map(s -> s.size().equals(size) ? new Stock(size, quantity) : s)
                .toList();
    }

    public void addSales(int units) {
        if (units < 0) {
            throw new IllegalArgumentException("Sales units cannot be negative");
        }
        this.salesUnits += units;
    }

    public void rename(String newName) {
        if (newName == null || newName.isBlank()) {
            throw new IllegalArgumentException("Name cannot be empty");
        }
        this.name = newName;
    }

    public ProductId id() {
        return id;
    }

    public String name() {
        return name;
    }

    public int salesUnits() {
        return salesUnits;
    }

    public List<Stock> stocks() {
        return List.copyOf(stocks);
    }
}
