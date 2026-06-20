package com.loiane.pit.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.loiane.pit.model.Product;
import com.loiane.pit.repository.ProductRepository;

@Service
public class ProductService {

    private final ProductRepository repository;

    public ProductService(ProductRepository repository) {
        this.repository = repository;
    }

    public List<Product> findAll() {
        return repository.findAll();
    }

    public Product findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    public Product create(Product product) {
        validate(product);
        return repository.save(product);
    }

    /**
     * Applies a percentage discount to a price. This is the running example
     * from the blog post: a single mutated operator (for example {@code *}
     * to {@code /}) changes the result, but only if a test asserts on it.
     */
    public double applyDiscount(double price, double discountPercent) {
        if (discountPercent < 0 || discountPercent > 100) {
            throw new IllegalArgumentException("Discount must be between 0 and 100");
        }
        return price - (price * discountPercent / 100);
    }

    /**
     * Tiered bulk discount. The boundary values (10, 50, 100) are exactly
     * what the CONDITIONALS_BOUNDARY mutator targets, so tests must assert
     * on the values right at each tier edge to kill those mutants.
     */
    public double bulkDiscountRate(int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative");
        }
        if (quantity >= 100) {
            return 0.20;
        }
        if (quantity >= 50) {
            return 0.10;
        }
        if (quantity >= 10) {
            return 0.05;
        }
        return 0.0;
    }

    public boolean isInStock(Product product) {
        return product.getStockQuantity() > 0;
    }

    private void validate(Product product) {
        if (product.getName() == null || product.getName().isBlank()) {
            throw new IllegalArgumentException("Name is required");
        }
        if (product.getPrice() <= 0) {
            throw new IllegalArgumentException("Price must be positive");
        }
        if (product.getStockQuantity() < 0) {
            throw new IllegalArgumentException("Stock cannot be negative");
        }
    }
}
