package com.demo.j2ee.repository;

import com.demo.j2ee.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

/**
 * Spring Data JPA repository for {@link Product}.
 *
 * <p>Extends {@link JpaRepository} to inherit standard CRUD operations.
 * Custom finder methods are derived from method names (Spring Data query derivation)
 * or explicit JPQL queries.
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    /**
     * Find products whose name contains the given string (case-insensitive).
     */
    List<Product> findByNameContainingIgnoreCase(String name);

    /**
     * Find all products with price less than or equal to the given value.
     */
    List<Product> findByPriceLessThanEqual(BigDecimal maxPrice);

    /**
     * Find products with available stock (stockQuantity > 0).
     */
    List<Product> findByStockQuantityGreaterThan(int minStock);

    /**
     * Custom JPQL query: find products by name OR description keyword.
     */
    @Query("SELECT p FROM Product p WHERE " +
           "LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(p.description) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Product> searchByKeyword(@Param("keyword") String keyword);
}
