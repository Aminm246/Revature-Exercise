package com.example.product.exception;

// Duplicate product: 409
public class DuplicateProductException extends RuntimeException {

    public DuplicateProductException() {
        super("Product already exists");
    }
}