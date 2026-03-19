package com.demo.j2ee.controller;

import com.demo.j2ee.model.Product;
import com.demo.j2ee.service.ProductService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Slice test for {@link ProductController} using MockMvc.
 *
 * <p>Uses {@code @WebMvcTest} to load only the web layer and mocks
 * the service layer with Mockito.
 */
@WebMvcTest(ProductController.class)
@DisplayName("ProductController REST API Tests")
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ProductService productService;

    private Product sampleProduct;

    @BeforeEach
    void setUp() {
        sampleProduct = Product.builder()
                .id(1L)
                .name("Test Laptop")
                .description("A powerful laptop for testing")
                .price(new BigDecimal("999.99"))
                .stockQuantity(10)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    // -----------------------------------------------------------------------
    // GET /api/products
    // -----------------------------------------------------------------------

    @Test
    @DisplayName("GET /api/products - returns list of products with HTTP 200")
    void listAll_returnsOk() throws Exception {
        when(productService.findAll()).thenReturn(List.of(sampleProduct));

        mockMvc.perform(get("/api/products").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name", is("Test Laptop")))
                .andExpect(jsonPath("$[0].price", is(999.99)));
    }

    @Test
    @DisplayName("GET /api/products - returns empty array when no products")
    void listAll_emptyList() throws Exception {
        when(productService.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/api/products").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    // -----------------------------------------------------------------------
    // GET /api/products/{id}
    // -----------------------------------------------------------------------

    @Test
    @DisplayName("GET /api/products/{id} - returns product when found")
    void getById_found() throws Exception {
        when(productService.findById(1L)).thenReturn(Optional.of(sampleProduct));

        mockMvc.perform(get("/api/products/1").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.name", is("Test Laptop")));
    }

    @Test
    @DisplayName("GET /api/products/{id} - returns HTTP 404 when not found")
    void getById_notFound() throws Exception {
        when(productService.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/products/99").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    // -----------------------------------------------------------------------
    // POST /api/products
    // -----------------------------------------------------------------------

    @Test
    @DisplayName("POST /api/products - creates product and returns HTTP 201")
    void create_validProduct_returnsCreated() throws Exception {
        Product input = Product.builder()
                .name("New Product")
                .description("Brand new product")
                .price(new BigDecimal("49.99"))
                .stockQuantity(5)
                .build();

        Product saved = Product.builder()
                .id(2L)
                .name("New Product")
                .description("Brand new product")
                .price(new BigDecimal("49.99"))
                .stockQuantity(5)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(productService.create(any(Product.class))).thenReturn(saved);

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", is(2)))
                .andExpect(jsonPath("$.name", is("New Product")));
    }

    @Test
    @DisplayName("POST /api/products - returns HTTP 400 when name is blank")
    void create_blankName_returnsBadRequest() throws Exception {
        Product invalid = Product.builder()
                .name("")   // violates @NotBlank
                .price(new BigDecimal("10.00"))
                .stockQuantity(1)
                .build();

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/products - returns HTTP 400 when price is missing")
    void create_nullPrice_returnsBadRequest() throws Exception {
        Product invalid = Product.builder()
                .name("Valid Name")
                .price(null)  // violates @NotNull
                .stockQuantity(1)
                .build();

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest());
    }

    // -----------------------------------------------------------------------
    // PUT /api/products/{id}
    // -----------------------------------------------------------------------

    @Test
    @DisplayName("PUT /api/products/{id} - updates product and returns HTTP 200")
    void update_existingProduct_returnsOk() throws Exception {
        Product updated = Product.builder()
                .id(1L)
                .name("Updated Laptop")
                .description("Updated description")
                .price(new BigDecimal("899.99"))
                .stockQuantity(8)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(productService.update(eq(1L), any(Product.class))).thenReturn(updated);

        mockMvc.perform(put("/api/products/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updated)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Updated Laptop")))
                .andExpect(jsonPath("$.price", is(899.99)));
    }

    @Test
    @DisplayName("PUT /api/products/{id} - returns HTTP 404 when product not found")
    void update_notFound_returns404() throws Exception {
        when(productService.update(eq(99L), any(Product.class)))
                .thenThrow(new IllegalArgumentException("Product not found: 99"));

        Product payload = Product.builder()
                .name("Some Product")
                .price(new BigDecimal("10.00"))
                .stockQuantity(1)
                .build();

        mockMvc.perform(put("/api/products/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isNotFound());
    }

    // -----------------------------------------------------------------------
    // DELETE /api/products/{id}
    // -----------------------------------------------------------------------

    @Test
    @DisplayName("DELETE /api/products/{id} - deletes product and returns HTTP 200")
    void delete_existingProduct_returnsOk() throws Exception {
        doNothing().when(productService).delete(1L);

        mockMvc.perform(delete("/api/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message", containsString("deleted successfully")));
    }

    @Test
    @DisplayName("DELETE /api/products/{id} - returns HTTP 404 when product not found")
    void delete_notFound_returns404() throws Exception {
        doThrow(new IllegalArgumentException("Product not found: 99"))
                .when(productService).delete(99L);

        mockMvc.perform(delete("/api/products/99"))
                .andExpect(status().isNotFound());
    }

    // -----------------------------------------------------------------------
    // GET /api/products/search
    // -----------------------------------------------------------------------

    @Test
    @DisplayName("GET /api/products/search?q= - returns matching products")
    void search_returnsResults() throws Exception {
        when(productService.search("laptop")).thenReturn(List.of(sampleProduct));

        mockMvc.perform(get("/api/products/search")
                        .param("q", "laptop")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name", is("Test Laptop")));
    }

    // -----------------------------------------------------------------------
    // GET /api/products/in-stock
    // -----------------------------------------------------------------------

    @Test
    @DisplayName("GET /api/products/in-stock - returns only in-stock products")
    void inStock_returnsProducts() throws Exception {
        when(productService.findInStock()).thenReturn(List.of(sampleProduct));

        mockMvc.perform(get("/api/products/in-stock").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].stockQuantity", greaterThan(0)));
    }
}
