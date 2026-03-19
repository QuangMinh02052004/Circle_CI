package com.demo.j2ee;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Smoke test — verifies the Spring application context loads without errors.
 */
@SpringBootTest
@ActiveProfiles("test")
@DisplayName("Application Context Load Test")
class DemoApplicationTests {

    @Test
    @DisplayName("Spring application context loads successfully")
    void contextLoads() {
        // If the context fails to start, this test will fail with an exception.
    }
}
