package com.demo.j2ee.controller;

import com.demo.j2ee.model.Product;
import com.demo.j2ee.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * REST controller exposing Product CRUD endpoints.
 *
 * <p>Base path: {@code /api/products}
 *
 * <ul>
 *   <li>GET    /api/products           - list all products</li>
 *   <li>GET    /api/products/{id}      - get product by ID</li>
 *   <li>GET    /api/products/search?q= - search by keyword</li>
 *   <li>GET    /api/products/in-stock  - list in-stock products</li>
 *   <li>POST   /api/products           - create a new product</li>
 *   <li>PUT    /api/products/{id}      - update an existing product</li>
 *   <li>DELETE /api/products/{id}      - delete a product</li>
 * </ul>
 */
@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Slf4j
public class ProductController {

    private final ProductService productService;

    // -----------------------------------------------------------------------
    // READ
    // -----------------------------------------------------------------------

    @GetMapping
    public ResponseEntity<List<Product>> listAll() {
        return ResponseEntity.ok(productService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Product> getById(@PathVariable Long id) {
        return productService.findById(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Product not found: " + id));
    }

    @GetMapping("/search")
    public ResponseEntity<List<Product>> search(@RequestParam("q") String keyword) {
        return ResponseEntity.ok(productService.search(keyword));
    }

    @GetMapping("/in-stock")
    public ResponseEntity<List<Product>> inStock() {
        return ResponseEntity.ok(productService.findInStock());
    }

    @GetMapping("/by-max-price")
    public ResponseEntity<List<Product>> byMaxPrice(
            @RequestParam("max") BigDecimal maxPrice) {
        return ResponseEntity.ok(productService.findByMaxPrice(maxPrice));
    }

    // -----------------------------------------------------------------------
    // CREATE
    // -----------------------------------------------------------------------

    @PostMapping
    public ResponseEntity<Product> create(@Valid @RequestBody Product product) {
        Product saved = productService.create(product);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // -----------------------------------------------------------------------
    // UPDATE
    // -----------------------------------------------------------------------

    @PutMapping("/{id}")
    public ResponseEntity<Product> update(
            @PathVariable Long id,
            @Valid @RequestBody Product product) {
        try {
            return ResponseEntity.ok(productService.update(id, product));
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, ex.getMessage());
        }
    }

    // -----------------------------------------------------------------------
    // DELETE
    // -----------------------------------------------------------------------

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> delete(@PathVariable Long id) {
        try {
            productService.delete(id);
            return ResponseEntity.ok(Map.of("message", "Product " + id + " deleted successfully"));
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, ex.getMessage());
        }
    }
}
