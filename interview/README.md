# Zest India – Product REST API

A production-ready RESTful API for managing Products, built with Java 17, Spring Boot 3, Spring Security (JWT + Refresh Token), JPA/Hibernate, PostgreSQL, and Swagger/OpenAPI documentation.

---

## Architecture

```
src/main/java/com/zest/productapi/
├── config/           # Security, OpenAPI configuration
├── controller/       # REST controllers (AuthController, ProductController, ItemController)
├── dto/
│   ├── request/      # Incoming request DTOs with validation
│   └── response/     # Outgoing response DTOs
├── entity/           # JPA entities (Product, Item, User, RefreshToken, Role)
├── exception/        # Custom exceptions + GlobalExceptionHandler
├── repository/       # Spring Data JPA repositories
├── security/         # JwtService, JwtAuthenticationFilter
└── service/
    ├── AuthService / ProductService / ItemService  (interfaces)
    └── impl/         # AuthServiceImpl, ProductServiceImpl, ItemServiceImpl
```

---

## Tech Stack

| Technology       | Version  |
|------------------|----------|
| Java             | 17       |
| Spring Boot      | 3.2.0    |
| Spring Security  | 6.x      |
| Spring Data JPA  | 3.x      |
| PostgreSQL       | 15       |
| JJWT             | 0.12.3   |
| springdoc-openapi| 2.3.0    |
| JUnit 5 / Mockito| bundled  |
| Docker           | –        |

---

## Getting Started

### Prerequisites
- Java 17+
- Maven 3.8+
- Docker & Docker Compose (for containerized setup)

### Option 1 — Docker Compose (Recommended)

```bash
# Clone the repo
git clone <repo-url>
cd product-api

# Build and run
docker-compose up --build
```

The API will be available at `http://localhost:8080`.  
Swagger UI: `http://localhost:8080/swagger-ui.html`

### Option 2 — Local Setup

1. Create a PostgreSQL database:
```sql
CREATE DATABASE zest_product_db;
```

2. Update `src/main/resources/application.properties` with your DB credentials.

3. Build and run:
```bash
mvn clean package -DskipTests
java -jar target/product-api-1.0.0.jar
```

---

## API Endpoints

### Authentication
| Method | URL | Description |
|--------|-----|-------------|
| POST | `/api/v1/auth/register` | Register new user |
| POST | `/api/v1/auth/login` | Login, get JWT + refresh token |
| POST | `/api/v1/auth/refresh` | Rotate refresh token |
| POST | `/api/v1/auth/logout` | Invalidate refresh token |

### Products
| Method | URL | Role | Description |
|--------|-----|------|-------------|
| GET | `/api/v1/products` | USER, ADMIN | List products (paginated) |
| GET | `/api/v1/products/{id}` | USER, ADMIN | Get product by ID |
| POST | `/api/v1/products` | ADMIN | Create product |
| PUT | `/api/v1/products/{id}` | ADMIN | Update product |
| DELETE | `/api/v1/products/{id}` | ADMIN | Delete product |
| GET | `/api/v1/products/{id}/items` | USER, ADMIN | Get product items |

### Items
| Method | URL | Description |
|--------|-----|-------------|
| POST | `/api/v1/items/product/{productId}` | Add item to product |
| PUT | `/api/v1/items/{itemId}` | Update item |
| DELETE | `/api/v1/items/{itemId}` | Delete item |

---

## Security

- **JWT Access Token** — expires in 15 minutes (configurable via `jwt.expiration`)
- **Refresh Token** — expires in 7 days with rotation on each refresh (`jwt.refresh-expiration`)
- **Role-based access** — `ADMIN` can write; `USER` can read
- **CORS configured** for all origins (customize in `SecurityConfig`)
- **Passwords** hashed with BCrypt

---

## Running Tests

```bash
mvn test
```

Tests use an H2 in-memory database. Includes:
- Unit tests for `ProductService` and `ItemService` (Mockito)
- Integration tests for `ProductController` (Spring Boot Test + MockMvc)

---

## Environment Variables (Docker)

| Variable | Default | Description |
|----------|---------|-------------|
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://postgres:5432/zest_product_db` | DB URL |
| `SPRING_DATASOURCE_USERNAME` | `postgres` | DB username |
| `SPRING_DATASOURCE_PASSWORD` | `postgres` | DB password |
| `JWT_SECRET` | (base64 key) | JWT signing secret |
| `JWT_EXPIRATION` | `900000` | Access token TTL (ms) |
| `JWT_REFRESH_EXPIRATION` | `604800000` | Refresh token TTL (ms) |
