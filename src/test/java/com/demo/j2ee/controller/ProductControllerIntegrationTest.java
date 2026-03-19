package com.demo.j2ee.controller;

import com.demo.j2ee.model.Product;
import com.demo.j2ee.repository.ProductRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Full integration test that spins up the real application context
 * (with H2 in-memory database) and exercises the entire stack through MockMvc.
 *
 * <p>The "test" profile disables the {@link com.demo.j2ee.DataInitializer}
 * seed data so each test class starts with a clean database.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("Product API Integration Tests")
class ProductControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ProductRepository productRepository;

    private Product savedProduct;

    @BeforeEach
    void setUp() {
        productRepository.deleteAll();
        savedProduct = productRepository.save(Product.builder()
                .name("Integration Test Product")
                .description("Created in integration test")
                .price(new BigDecimal("199.99"))
                .stockQuantity(15)
                .build());
    }

    @AfterEach
    void tearDown() {
        productRepository.deleteAll();
    }

    @Test
    @DisplayName("Full CRUD lifecycle: create, read, update, delete")
    void fullCrudLifecycle() throws Exception {
        // CREATE
        Product newProduct = Product.builder()
                .name("New Integration Product")
                .description("Full lifecycle test")
                .price(new BigDecimal("59.99"))
                .stockQuantity(20)
                .build();

        String createResponse = mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newProduct)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.name", is("New Integration Product")))
                .andReturn().getResponse().getContentAsString();

        Long newId = objectMapper.readTree(createResponse).get("id").asLong();

        // READ
        mockMvc.perform(get("/api/products/" + newId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("New Integration Product")));

        // UPDATE
        newProduct.setName("Updated Integration Product");
        newProduct.setPrice(new BigDecimal("79.99"));

        mockMvc.perform(put("/api/products/" + newId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newProduct)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Updated Integration Product")))
                .andExpect(jsonPath("$.price", is(79.99)));

        // DELETE
        mockMvc.perform(delete("/api/products/" + newId))
                .andExpect(status().isOk());

        // VERIFY DELETED
        mockMvc.perform(get("/api/products/" + newId))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("GET /api/products returns seeded product")
    void listAll_containsSeedProduct() throws Exception {
        mockMvc.perform(get("/api/products").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$[0].name", is("Integration Test Product")));
    }

    @Test
    @DisplayName("GET /api/products/{id} - returns 404 for unknown ID")
    void getById_unknownId_returns404() throws Exception {
        mockMvc.perform(get("/api/products/99999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("GET /api/products/search - finds by keyword")
    void search_byKeyword() throws Exception {
        mockMvc.perform(get("/api/products/search")
                        .param("q", "Integration")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));
    }

    @Test
    @DisplayName("GET /api/products/in-stock - returns only products with stock > 0")
    void inStock_onlyPositiveStock() throws Exception {
        // Add an out-of-stock product
        productRepository.save(Product.builder()
                .name("Out of Stock Item")
                .price(new BigDecimal("9.99"))
                .stockQuantity(0)
                .build());

        mockMvc.perform(get("/api/products/in-stock").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].stockQuantity", everyItem(greaterThan(0))));
    }

    @Test
    @DisplayName("POST /api/products - validation rejects negative price")
    void create_negativePrice_returns400() throws Exception {
        Product bad = Product.builder()
                .name("Bad Product")
                .price(new BigDecimal("-1.00"))
                .stockQuantity(1)
                .build();

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(bad)))
                .andExpect(status().isBadRequest());
    }
}
