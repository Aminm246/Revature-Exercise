package com.example.product.service;

import java.util.List;
import java.util.Set;

import com.example.product.dto.ProductRequest;
import com.example.product.dto.ProductResponse;
import com.example.product.entity.Product;
import com.example.product.exception.DuplicateProductException;
import com.example.product.exception.InvalidProductException;
import com.example.product.exception.ProductNotFoundException;
import com.example.product.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Business rules
@Service
@Transactional
public class ProductService {

    private static final Set<String> CATEGORIES = Set.of("ELECTRONICS", "BOOKS", "CLOTHING", "GROCERY");

    private final ProductRepository repository;

    public ProductService(ProductRepository repository) {
        this.repository = repository;
    }

    public ProductResponse create(ProductRequest request) {
        validate(request);
        // Same name + category is not allowed
        if (repository.existsByNameIgnoreCaseAndCategory(request.name().strip(), request.category())) {
            throw new DuplicateProductException();
        }
        Product product = new Product();
        apply(product, request);
        return ProductResponse.from(repository.save(product));
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> findAll() {
        return repository.findAll().stream().map(ProductResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ProductResponse findById(Long id) {
        return ProductResponse.from(find(id));
    }

    public ProductResponse update(Long id, ProductRequest request) {
        Product product = find(id);
        // Validate before changing anything
        validate(request);
        apply(product, request);
        return ProductResponse.from(product);
    }

    public void delete(Long id) {
        repository.delete(find(id));
    }

    private Product find(Long id) {
        return repository.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
    }

    private void apply(Product product, ProductRequest request) {
        product.update(request.name().strip(), request.description(), request.price(),
                request.quantity(), request.category());
    }

    private void validate(ProductRequest request) {
        String name = request.name() == null ? "" : request.name().strip();
        if (name.length() < 3 || name.length() > 50) {
            throw new InvalidProductException("Name must be 3 to 50 characters");
        }
        Double price = request.price();
        if (price == null || !(price > 0 && price <= 100000)) {
            throw new InvalidProductException("Price must be greater than 0 and at most 100000");
        }
        Integer quantity = request.quantity();
        if (quantity == null || quantity < 0 || quantity > 1000) {
            throw new InvalidProductException("Quantity must be 0 to 1000");
        }
        if (request.category() == null || !CATEGORIES.contains(request.category())) {
            throw new InvalidProductException("Invalid category");
        }
    }
}