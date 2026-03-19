package com.demo.j2ee;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main entry point for the J2EE Spring Boot Demo application.
 *
 * <p>Demonstrates J2EE/Jakarta EE concepts on top of Spring Boot 3:
 * <ul>
 *   <li>Servlets via Spring MVC DispatcherServlet</li>
 *   <li>JPA / Hibernate for persistence</li>
 *   <li>Jakarta Bean Validation (@Valid, @NotNull, etc.)</li>
 *   <li>Thymeleaf server-side templating</li>
 * </ul>
 */
@SpringBootApplication
public class DemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args);
    }
}
