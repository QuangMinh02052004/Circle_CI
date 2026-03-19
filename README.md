# J2EE Spring Boot Demo with CircleCI

A Spring Boot 3 demo application showcasing J2EE/Jakarta EE concepts integrated with a CircleCI CI/CD pipeline.

## Tech Stack

| Layer | Technology |
|---|---|
| Framework | Spring Boot 3.2 |
| Language | Java 17 |
| Persistence | JPA / Hibernate (Spring Data JPA) |
| Validation | Jakarta Bean Validation 3.x |
| Database | H2 (in-memory) |
| Templating | Thymeleaf |
| Build tool | Maven |
| CI/CD | CircleCI |
| Testing | JUnit 5, MockMvc |

## Project Structure

```
J2EE_CircleCI/
├── .circleci/
│   └── config.yml                   # CircleCI pipeline
├── src/
│   ├── main/
│   │   ├── java/com/demo/j2ee/
│   │   │   ├── DemoApplication.java          # Spring Boot entry point
│   │   │   ├── DataInitializer.java          # Sample data seeder
│   │   │   ├── model/Product.java            # JPA entity
│   │   │   ├── repository/ProductRepository.java
│   │   │   ├── service/ProductService.java
│   │   │   └── controller/
│   │   │       ├── ProductController.java    # REST API (/api/products)
│   │   │       └── HomeController.java       # Thymeleaf page (/)
│   │   └── resources/
│   │       ├── application.properties
│   │       └── templates/index.html
│   └── test/
│       ├── java/com/demo/j2ee/
│       │   ├── DemoApplicationTests.java
│       │   └── controller/
│       │       ├── ProductControllerTest.java            # MockMvc slice tests
│       │       └── ProductControllerIntegrationTest.java # Full-stack tests
│       └── resources/
│           └── application-test.properties
└── pom.xml
```

## Running Locally

```bash
# Build and run
mvn spring-boot:run

# Run tests only
mvn test

# Build a JAR
mvn package -DskipTests
```

The application starts on **http://localhost:8080**

| URL | Description |
|---|---|
| `http://localhost:8080/` | Thymeleaf dashboard |
| `http://localhost:8080/api/products` | List all products (JSON) |
| `http://localhost:8080/api/products/{id}` | Get product by ID |
| `http://localhost:8080/api/products/search?q=laptop` | Keyword search |
| `http://localhost:8080/api/products/in-stock` | In-stock products |
| `http://localhost:8080/api/products/by-max-price?max=100` | Price filter |
| `http://localhost:8080/h2-console` | H2 database console |

## REST API Quick Reference

```bash
# List all products
curl http://localhost:8080/api/products

# Create a product
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{"name":"Widget","description":"A demo widget","price":19.99,"stockQuantity":50}'

# Update a product
curl -X PUT http://localhost:8080/api/products/1 \
  -H "Content-Type: application/json" \
  -d '{"name":"Widget v2","price":24.99,"stockQuantity":45}'

# Delete a product
curl -X DELETE http://localhost:8080/api/products/1
```

## CircleCI Pipeline

The pipeline has three sequential jobs:

```
build ──► test ──► package
```

- **build** – compiles sources, caches Maven dependencies
- **test** – runs all JUnit 5 tests, publishes test results
- **package** – creates the executable JAR (only on `main`, `master`, `release/*` branches)

To connect to CircleCI, push this repository to GitHub/Bitbucket and add it as a project in [app.circleci.com](https://app.circleci.com).
