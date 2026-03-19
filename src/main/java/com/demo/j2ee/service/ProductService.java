package com.demo.j2ee.service;

import com.demo.j2ee.model.Product;
import com.demo.j2ee.repository.ProductRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Service layer for Product business logic.
 *
 * <p>Handles transactional boundaries and delegates persistence
 * to {@link ProductRepository}.
 */
@Service
@Validated
@Transactional(readOnly = true)
@RequiredArgsConstructor
@Slf4j
public class ProductService {

    private final ProductRepository productRepository;

    /**
     * Retrieve all products.
     */
    public List<Product> findAll() {
        log.debug("Fetching all products");
        return productRepository.findAll();
    }

    /**
     * Find a product by its ID.
     *
     * @param id the product identifier
     * @return an {@link Optional} containing the found product, or empty
     */
    public Optional<Product> findById(Long id) {
        log.debug("Fetching product with id={}", id);
        return productRepository.findById(id);
    }

    /**
     * Create a new product. Runs in a write transaction.
     *
     * @param product the product to persist (must pass Bean Validation)
     * @return the saved product with generated ID
     */
    @Transactional
    public Product create(@Valid Product product) {
        log.info("Creating new product: {}", product.getName());
        return productRepository.save(product);
    }

    /**
     * Update an existing product.
     *
     * @param id      the ID of the product to update
     * @param updated the updated product data
     * @return the updated product
     * @throws IllegalArgumentException if no product with the given ID exists
     */
    @Transactional
    public Product update(Long id, @Valid Product updated) {
        log.info("Updating product id={}", id);
        Product existing = productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + id));

        existing.setName(updated.getName());
        existing.setDescription(updated.getDescription());
        existing.setPrice(updated.getPrice());
        existing.setStockQuantity(updated.getStockQuantity());

        return productRepository.save(existing);
    }

    /**
     * Delete a product by ID.
     *
     * @param id the product identifier
     * @throws IllegalArgumentException if no product with the given ID exists
     */
    @Transactional
    public void delete(Long id) {
        log.info("Deleting product id={}", id);
        if (!productRepository.existsById(id)) {
            throw new IllegalArgumentException("Product not found: " + id);
        }
        productRepository.deleteById(id);
    }

    /**
     * Search products by keyword across name and description.
     */
    public List<Product> search(String keyword) {
        log.debug("Searching products with keyword='{}'", keyword);
        return productRepository.searchByKeyword(keyword);
    }

    /**
     * Find products within a given price ceiling.
     */
    public List<Product> findByMaxPrice(BigDecimal maxPrice) {
        return productRepository.findByPriceLessThanEqual(maxPrice);
    }

    /**
     * Find products with available stock.
     */
    public List<Product> findInStock() {
        return productRepository.findByStockQuantityGreaterThan(0);
    }
}
