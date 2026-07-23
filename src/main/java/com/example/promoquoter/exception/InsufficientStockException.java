package com.example.promoquoter.exception;

// Maps to 409 CONFLICT when stock runs out or race condition happens
public class InsufficientStockException extends RuntimeException {
    public InsufficientStockException(String message) {
        super(message);
    }
}
