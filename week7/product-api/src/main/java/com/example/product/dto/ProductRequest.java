package com.example.product.dto;

// Data the client sends
public record ProductRequest(String name, String description, Double price,
                             Integer quantity, String category) {
}