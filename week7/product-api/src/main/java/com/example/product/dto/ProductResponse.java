package com.example.product.dto;

import com.example.product.entity.Product;

// Data the API sends back
public record ProductResponse(Long id, String name, String description, Double price,
                              Integer quantity, String category) {

    public static ProductResponse from(Product p) {
        return new ProductResponse(p.getId(), p.getName(), p.getDescription(),
                p.getPrice(), p.getQuantity(), p.getCategory());
    }
}