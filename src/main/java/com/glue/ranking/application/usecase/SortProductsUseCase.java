package com.glue.ranking.application.usecase;

import com.glue.ranking.domain.exception.UnknownCriteriaException;
import com.glue.ranking.domain.model.Product;
import com.glue.ranking.domain.model.ScoredProduct;
import com.glue.ranking.domain.model.SortingWeights;
import com.glue.ranking.domain.port.in.SortingCriteriaStrategy;
import com.glue.ranking.domain.port.out.ProductRepository;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class SortProductsUseCase {

    private final ProductRepository productRepository;
    private final Map<String, SortingCriteriaStrategy> strategiesByName;

    public SortProductsUseCase(ProductRepository productRepository,
                               List<SortingCriteriaStrategy> strategies) {
        this.productRepository = productRepository;
        this.strategiesByName = strategies.stream()
                .collect(Collectors.toMap(
                        SortingCriteriaStrategy::criteriaName,
                        strategy -> strategy
                ));
    }

    public List<ScoredProduct> execute(SortingWeights weights) {
        validateCriteriaExist(weights);

        List<Product> products = productRepository.findAll();

        if (products.isEmpty()) {
            return List.of();
        }

        if (products.size() == 1) {
            return List.of(new ScoredProduct(products.getFirst(), 100.0));
        }

        return calculateAndSort(products, weights);
    }

    private void validateCriteriaExist(SortingWeights weights) {
        Set<String> availableCriteria = strategiesByName.keySet();

        for (String criteriaName : weights.criteriaNames()) {
            if (!availableCriteria.contains(criteriaName)) {
                throw new UnknownCriteriaException(criteriaName);
            }
        }
    }

    private List<ScoredProduct> calculateAndSort(List<Product> products, SortingWeights weights) {
        Map<Product, Map<String, Double>> criteriaValues = calculateCriteriaValues(products, weights);
        Map<String, MinMax> minMaxByCriteria = calculateMinMax(criteriaValues, weights);

        return products.stream()
                .map(product -> {
                    double score = calculateScore(product, criteriaValues, minMaxByCriteria, weights);
                    return new ScoredProduct(product, score);
                })
                .sorted(Comparator.comparing(ScoredProduct::score).reversed())
                .toList();
    }

    private Map<Product, Map<String, Double>> calculateCriteriaValues(List<Product> products,
                                                                       SortingWeights weights) {
        Map<Product, Map<String, Double>> result = new HashMap<>();

        for (Product product : products) {
            Map<String, Double> values = new HashMap<>();
            for (String criteriaName : weights.criteriaNames()) {
                SortingCriteriaStrategy strategy = strategiesByName.get(criteriaName);
                values.put(criteriaName, strategy.calculateValue(product));
            }
            result.put(product, values);
        }

        return result;
    }

    private Map<String, MinMax> calculateMinMax(Map<Product, Map<String, Double>> criteriaValues,
                                                 SortingWeights weights) {
        Map<String, MinMax> result = new HashMap<>();

        for (String criteriaName : weights.criteriaNames()) {
            double min = Double.MAX_VALUE;
            double max = Double.MIN_VALUE;

            for (Map<String, Double> values : criteriaValues.values()) {
                double value = values.get(criteriaName);
                min = Math.min(min, value);
                max = Math.max(max, value);
            }

            result.put(criteriaName, new MinMax(min, max));
        }

        return result;
    }

    private double calculateScore(Product product,
                                  Map<Product, Map<String, Double>> criteriaValues,
                                  Map<String, MinMax> minMaxByCriteria,
                                  SortingWeights weights) {
        double score = 0.0;

        Map<String, Double> productValues = criteriaValues.get(product);

        for (String criteriaName : weights.criteriaNames()) {
            double value = productValues.get(criteriaName);
            MinMax minMax = minMaxByCriteria.get(criteriaName);
            double normalized = normalize(value, minMax);
            int weight = weights.weightFor(criteriaName);
            score += normalized * weight;
        }

        return Math.round(score * 100.0) / 100.0;
    }

    private double normalize(double value, MinMax minMax) {
        if (minMax.max() == minMax.min()) {
            return 0.0;
        }
        return (value - minMax.min()) / (minMax.max() - minMax.min());
    }

    private record MinMax(double min, double max) {}
}
