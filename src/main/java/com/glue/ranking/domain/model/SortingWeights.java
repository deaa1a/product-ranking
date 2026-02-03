package com.glue.ranking.domain.model;

import com.glue.ranking.domain.exception.InvalidWeightsException;

import java.util.Map;
import java.util.Set;

public record SortingWeights(Map<String, Integer> weights) {

    public SortingWeights {
        validateNotEmpty(weights);
        validateNoNegatives(weights);
        validateSumIsHundred(weights);
        weights = Map.copyOf(weights);
    }

    private static void validateNotEmpty(Map<String, Integer> weights) {
        if (weights == null || weights.isEmpty()) {
            throw new InvalidWeightsException("Weights cannot be empty");
        }
    }

    private static void validateNoNegatives(Map<String, Integer> weights) {
        boolean hasNegative = weights.values().stream().anyMatch(v -> v < 0);
        if (hasNegative) {
            throw new InvalidWeightsException("Weights cannot be negative");
        }
    }

    private static void validateSumIsHundred(Map<String, Integer> weights) {
        int sum = weights.values().stream().mapToInt(Integer::intValue).sum();
        if (sum != 100) {
            throw new InvalidWeightsException("Weights must sum 100, current sum: " + sum);
        }
    }

    public Set<String> criteriaNames() {
        return weights.keySet();
    }

    public int weightFor(String criteriaName) {
        return weights.getOrDefault(criteriaName, 0);
    }
}
