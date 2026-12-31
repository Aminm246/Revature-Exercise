package com.example.product.exception;

// Bad input: 400
public class InvalidProductException extends RuntimeException {

    public InvalidProductException(String message) {
        super(message);
    }
}