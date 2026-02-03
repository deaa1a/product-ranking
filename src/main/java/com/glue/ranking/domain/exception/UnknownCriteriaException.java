package com.glue.ranking.domain.exception;

public class UnknownCriteriaException extends RuntimeException {

    public UnknownCriteriaException(String criteriaName) {
        super("Unknown criteria: " + criteriaName);
    }
}
