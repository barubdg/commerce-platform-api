# Commerce Platform API

A Java 21 / Spring Boot 3.5 REST API starter for an e-commerce platform. The application includes stateless JWT
authentication, role-based access control, product and category catalogues, shopping carts, order lifecycle management,
and inventory-aware order processing.

## Technology

- Java 21
- Spring Boot 3.5.8
- Maven
- Spring Web, Security, Data JPA, Bean Validation
- PostgreSQL 16 (H2 for tests)
- JJWT 0.12.6
- JUnit 5, Mockito, Spring Boot Test, MockMvc

## Architecture

Package root: `com.example.commerce`.

```text
config/                 Spring configuration
controller/             REST endpoints
dto/request/             Validated request records
dto/response/            Response records
entity/                  JPA entities
enums/                   Roles, cart/order states and history events
exception/               Domain exceptions and centralized API errors
mapper/                  Entity-to-response mapping
repository/              Spring Data JPA repositories
security/filter/         JWT request filter
security/jwt/            JWT service and database UserDetailsService
service/                 Service contracts
service/impl/             Business logic
```

### ER diagram

```mermaid
erDiagram
    USER ||--o{ SHOPPING_CART : owns
    USER ||--o{ CUSTOMER_ORDER : places
    SHOPPING_CART ||--o{ CART_ITEM : contains
    PRODUCT ||--o{ CART_ITEM : selected
    CATEGORY ||--o{ PRODUCT : classifies
    CUSTOMER_ORDER ||--o{ ORDER_ITEM : contains
    PRODUCT o|--o{ ORDER_ITEM : referenced_by
    CUSTOMER_ORDER ||--o{ ORDER_HISTORY : records

    USER {
      bigint id PK
      string full_name
      string email UK
      string password_hash
      string role
    }
    CATEGORY {
      bigint id PK
      string name UK
      boolean active
    }
    PRODUCT {
      bigint id PK
      string sku UK
      decimal price
      int stock_quantity
      bigint version
      bigint category_id FK
    }
    SHOPPING_CART {
      bigint id PK
      bigint user_id FK
      string status
    }
    CART_ITEM {
      bigint id PK
      bigint cart_id FK
      bigint product_id FK
      int quantity
    }
    CUSTOMER_ORDER {
      bigint id PK
      bigint user_id FK
      string status
      decimal total_amount
    }
    ORDER_ITEM {
      bigint id PK
      bigint order_id FK
      bigint product_id FK
      string product_name_snapshot
      decimal unit_price
      int quantity
    }
    ORDER_HISTORY {
      bigint id PK
      bigint order_id FK
      string event_type
      string from_status
      string to_status
    }
```

## Business rules

- Public registration always creates a `USER`; administrative role assignment is not exposed through registration.
- Passwords are stored using BCrypt. Access tokens are signed JWTs and sent as `Authorization: Bearer <token>`.
- User profile, cart and order ownership is derived from the authenticated principal, never a client-provided user ID.
- Category names and product SKUs are unique. Product prices use `DECIMAL(19,2)` and stock cannot be negative.
- Product update requests intentionally omit `stockQuantity`; stock changes are kept separate from ordinary catalogue
  updates.
- Inactive products cannot be added to a cart or checked out.
- Order creation validates the cart and inventory, snapshots product name and unit price, decrements inventory, creates
  initial history and clears the cart in one transaction.
- Products use JPA `@Version`; the order/cart flows additionally acquire a database write lock when reserving or
  restoring stock. Conflicts are mapped to HTTP 409.
- Customers may cancel orders only in `PENDING` or `CONFIRMED`. Cancellation restores inventory transactionally.
- Allowed lifecycle: `PENDING -> CONFIRMED -> PROCESSING -> SHIPPED -> DELIVERED`; `PENDING` and `CONFIRMED` can also
  transition to `CANCELLED`.

## Configuration

The application reads environment variables and supplies local development defaults.

| Variable            | Default                                     | Purpose                                 |
|---------------------|---------------------------------------------|-----------------------------------------|
| `DB_URL`            | `jdbc:postgresql://localhost:5432/commerce` | JDBC URL                                |
| `DB_USERNAME`       | `commerce`                                  | Database user                           |
| `DB_PASSWORD`       | `commerce`                                  | Database password                       |
| `JPA_DDL_AUTO`      | `update`                                    | Hibernate schema mode                   |
| `JWT_SECRET`        | local development value                     | HMAC signing secret (at least 32 bytes) |
| `JWT_EXPIRATION_MS` | `86400000`                                  | Token lifetime                          |
| `SERVER_PORT`       | `8080`                                      | HTTP port                               |

**Production:** supply a high-entropy secret through a secret manager, use managed PostgreSQL, set
`JPA_DDL_AUTO=validate`, enable TLS at the ingress, and configure database backups. The development JWT secret and
database credentials must not be reused in production.

## Run locally

Requirements: Java 21, Maven 3.9+, and PostgreSQL 16.

```bash
createdb commerce
export DB_URL=jdbc:postgresql://localhost:5432/commerce
export DB_USERNAME=commerce
export DB_PASSWORD=commerce
export JWT_SECRET='replace-with-a-random-secret-of-at-least-32-characters'
mvn spring-boot:run
```

Alternatively, start the database and API with Docker Compose:

```bash
cp .env.example .env
# Edit .env and set a strong JWT_SECRET and database password.
docker compose up --build
```

The API listens on `http://localhost:8080`.

## API endpoints

All endpoints are rooted at `/api/v1`. Public read endpoints do not require a token. Admin routes require `ROLE_ADMIN`;
all other user-specific routes require a valid JWT.

| Method | Endpoint                        | Access | Purpose                            |
|--------|---------------------------------|--------|------------------------------------|
| POST   | `/auth/register`                | Public | Register USER                      |
| POST   | `/auth/login`                   | Public | Login                              |
| GET    | `/users/me`                     | User   | Current profile                    |
| PATCH  | `/users/me`                     | User   | Update own profile                 |
| GET    | `/categories`                   | Public | List categories                    |
| GET    | `/categories/{id}`              | Public | Category detail                    |
| GET    | `/products`                     | Public | Search/filter/paginate products    |
| GET    | `/products/{id}`                | Public | Product detail                     |
| POST   | `/admin/categories`             | Admin  | Create category                    |
| PUT    | `/admin/categories/{id}`        | Admin  | Update category                    |
| PATCH  | `/admin/categories/{id}/status` | Admin  | Activate/deactivate category       |
| POST   | `/admin/products`               | Admin  | Create product with initial stock  |
| PUT    | `/admin/products/{id}`          | Admin  | Update product details (not stock) |
| PATCH  | `/admin/products/{id}/status`   | Admin  | Activate/deactivate product        |
| GET    | `/cart`                         | User   | Read own active cart               |
| POST   | `/cart/items`                   | User   | Add product                        |
| PATCH  | `/cart/items/{itemId}`          | User   | Change quantity                    |
| DELETE | `/cart/items/{itemId}`          | User   | Remove item                        |
| DELETE | `/cart`                         | User   | Clear cart                         |
| POST   | `/orders`                       | User   | Checkout                           |
| GET    | `/orders`                       | User   | Own paginated orders               |
| GET    | `/orders/{id}`                  | Owner  | Own order detail                   |
| PATCH  | `/orders/{id}/cancel`           | Owner  | Cancel eligible order              |
| GET    | `/admin/orders`                 | Admin  | All orders, optional status filter |
| GET    | `/admin/orders/{id}`            | Admin  | Order detail                       |
| PATCH  | `/admin/orders/{id}/status`     | Admin  | Change lifecycle status            |

### Example requests

Register:

```bash
curl -i http://localhost:8080/api/v1/auth/register \
  -H 'Content-Type: application/json' \
  -d '{"fullName":"Ada Lovelace","email":"ada@example.com","password":"correct-horse-123"}'
```

Login and capture token:

```bash
TOKEN=$(curl -s http://localhost:8080/api/v1/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"email":"ada@example.com","password":"correct-horse-123"}' | jq -r .accessToken)
```

Browse products:

```bash
curl 'http://localhost:8080/api/v1/products?name=keyboard&available=true&page=0&size=20'
```

Read own cart and add an item:

```bash
curl http://localhost:8080/api/v1/cart -H "Authorization: Bearer $TOKEN"
curl -X POST http://localhost:8080/api/v1/cart/items \
  -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' \
  -d '{"productId":1,"quantity":2}'
```

Checkout and inspect order:

```bash
curl -X POST http://localhost:8080/api/v1/orders -H "Authorization: Bearer $TOKEN"
curl http://localhost:8080/api/v1/orders -H "Authorization: Bearer $TOKEN"
```

Admin examples (replace `$ADMIN_TOKEN` with a token for a provisioned administrator):

```bash
curl -X POST http://localhost:8080/api/v1/admin/categories \
  -H "Authorization: Bearer $ADMIN_TOKEN" -H 'Content-Type: application/json' \
  -d '{"name":"Accessories","description":"Computer accessories"}'

curl -X POST http://localhost:8080/api/v1/admin/products \
  -H "Authorization: Bearer $ADMIN_TOKEN" -H 'Content-Type: application/json' \
  -d '{"name":"Mechanical Keyboard","description":"Compact keyboard","sku":"KB-001","price":79.90,"stockQuantity":25,"categoryId":1}'
```

The application deliberately does not expose public admin registration. Provision the first administrator through a
controlled database/bootstrap operation and rotate credentials according to your deployment policy.

## Testing

Run the test suite with:

```bash
mvn test
```

Tests use the `test` Spring profile and an in-memory H2 database. The current suite includes application-context
startup, auth endpoint integration coverage, protected-route authentication, registration role enforcement, BCrypt/hash
and duplicate-email service behavior, and catalogue update invariants (including the rule that PUT does not alter
stock).

For a production CI pipeline, add PostgreSQL Testcontainers coverage for database-specific locking/isolation behavior
and parallel checkout race tests before deployment.

## Deployment guide

The container image uses a multi-stage Maven build and an Eclipse Temurin 21 JRE runtime. The supplied Compose file is
intended for local development.

- **Render:** create a PostgreSQL database and a Docker web service. Set `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`,
  `JWT_SECRET`, `JPA_DDL_AUTO=validate`, and `SERVER_PORT` as environment variables. Use the internal database URL.
- **Railway:** provision PostgreSQL and deploy the repository as a Docker service. Map the Railway database connection
  variables to `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD`; configure a persistent random `JWT_SECRET`.
- **Fly.io:** deploy the Dockerfile as an app, provision a managed PostgreSQL-compatible database, configure secrets
  with `fly secrets set`, and expose the configured HTTP port. Use a managed database or a properly backed-up volume
  rather than relying on ephemeral container storage.

For every provider, enforce HTTPS, restrict database network access, configure health checks and resource limits,
monitor logs/metrics, and run schema migrations as a controlled release step. Hibernate `ddl-auto=update` is a local
convenience, not a substitute for reviewed production migrations.

## Scope and limitations

This codebase does not integrate payment gateways, external shipping providers, Kafka, Redis, Kubernetes, or
microservices. It is a monolithic REST API with a relational persistence layer.

## Author

**Baruch B.D.G**

Junior Backend Java Developer

- GitHub: [Profile](https://github.com/barubdg)
- LinkedIn: [Profile](https://www.linkedin.com/in/barubdg/)

---

This project was developed as part of my backend development portfolio to demonstrate my skills in Java, Spring Boot, REST API development, and database management.*