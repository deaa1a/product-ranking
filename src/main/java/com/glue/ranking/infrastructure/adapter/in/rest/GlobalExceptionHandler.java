package com.glue.ranking.infrastructure.adapter.in.rest;

import com.glue.ranking.domain.exception.InvalidWeightsException;
import com.glue.ranking.domain.exception.ProductNotFoundException;
import com.glue.ranking.domain.exception.UnknownCriteriaException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(InvalidWeightsException.class)
    public ResponseEntity<Map<String, String>> handleInvalidWeights(InvalidWeightsException ex) {
        return ResponseEntity
                .badRequest()
                .body(Map.of(
                        "error", ex.getMessage(),
                        "code", "INVALID_WEIGHTS"
                ));
    }

    @ExceptionHandler(UnknownCriteriaException.class)
    public ResponseEntity<Map<String, String>> handleUnknownCriteria(UnknownCriteriaException ex) {
        return ResponseEntity
                .badRequest()
                .body(Map.of(
                        "error", ex.getMessage(),
                        "code", "UNKNOWN_CRITERIA"
                ));
    }

    @ExceptionHandler(ProductNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleProductNotFound(ProductNotFoundException ex) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(Map.of(
                        "error", ex.getMessage(),
                        "code", "PRODUCT_NOT_FOUND"
                ));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidation(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .findFirst()
                .orElse("Validation error");

        return ResponseEntity
                .badRequest()
                .body(Map.of(
                        "error", message,
                        "code", "VALIDATION_ERROR"
                ));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleIllegalArgument(IllegalArgumentException ex) {
        return ResponseEntity
                .badRequest()
                .body(Map.of(
                        "error", ex.getMessage(),
                        "code", "INVALID_ARGUMENT"
                ));
    }
}
