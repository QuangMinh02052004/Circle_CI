package com.demo.j2ee;

import com.demo.j2ee.model.Product;
import com.demo.j2ee.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Seeds the H2 database with sample data on application startup.
 *
 * <p>Only active when the "prod" profile is NOT active, so CI/test runs
 * are not polluted with seed data unless explicitly desired.
 */
@Component
@Profile("!prod")
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final ProductRepository productRepository;

    @Override
    public void run(String... args) {
        if (productRepository.count() > 0) {
            log.info("Database already contains data — skipping seed.");
            return;
        }

        log.info("Seeding database with sample products...");

        productRepository.save(Product.builder()
                .name("Laptop Pro 15")
                .description("High-performance laptop with 15-inch display and 32GB RAM")
                .price(new BigDecimal("1299.99"))
                .stockQuantity(25)
                .build());

        productRepository.save(Product.builder()
                .name("Wireless Mouse")
                .description("Ergonomic wireless mouse with 12-month battery life")
                .price(new BigDecimal("29.99"))
                .stockQuantity(150)
                .build());

        productRepository.save(Product.builder()
                .name("Mechanical Keyboard")
                .description("Compact tenkeyless mechanical keyboard with RGB backlight")
                .price(new BigDecimal("89.95"))
                .stockQuantity(60)
                .build());

        productRepository.save(Product.builder()
                .name("USB-C Hub")
                .description("7-in-1 USB-C hub with HDMI, USB-A, SD card, and PD charging")
                .price(new BigDecimal("49.99"))
                .stockQuantity(0)   // out of stock demo
                .build());

        productRepository.save(Product.builder()
                .name("4K Monitor")
                .description("27-inch 4K IPS monitor with 99% sRGB color accuracy")
                .price(new BigDecimal("399.00"))
                .stockQuantity(10)
                .build());

        log.info("Seeded {} products.", productRepository.count());
    }
}
