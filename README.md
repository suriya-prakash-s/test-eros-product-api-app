# Product Order API

A RESTful API for a simple Product Ordering system built with **Java 17 + Spring Boot 3 + H2 + JPA**.

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 3.2.5 |
| Persistence | Spring Data JPA + Hibernate |
| Database | H2 (in-memory) |
| Validation | Jakarta Bean Validation |
| API Docs | SpringDoc OpenAPI (Swagger UI) |
| Build Tool | Gradle 8 |
| Testing | JUnit 5 + Mockito |
| Boilerplate | Lombok |

---

## Project Structure

```
src/main/java/com/eros/productapi/
├── ProductApiApplication.java
├── controller/
│   ├── ProductController.java        # POST /api/v1/products, GET, PATCH quantity
│   └── OrderController.java          # POST /api/v1/orders
├── service/
│   ├── ProductService.java           # interface
│   ├── OrderService.java             # interface
│   └── impl/
│       ├── ProductServiceImpl.java
│       └── OrderServiceImpl.java     # stock validation, qty deduction, total calc
├── entity/
│   ├── Product.java
│   └── Order.java
├── repository/
│   ├── ProductRepository.java
│   └── OrderRepository.java
├── dto/
│   ├── request/
│   │   ├── CreateProductRequest.java
│   │   ├── UpdateProductQuantityRequest.java
│   │   └── PlaceOrderRequest.java
│   └── response/
│       ├── ProductResponse.java
│       ├── OrderResponse.java
│       └── ApiErrorResponse.java
└── exception/
    ├── ResourceNotFoundException.java    # → 404
    ├── InsufficientStockException.java   # → 409
    └── GlobalExceptionHandler.java       # @RestControllerAdvice
```

---

## Getting Started

### Prerequisites

- Java 17+
- No external database setup needed — H2 runs in-memory

### Run the app

```bash
./gradlew bootRun
```

The server starts on **http://localhost:8080**

### Run tests

```bash
./gradlew test
```

### Build JAR

```bash
./gradlew clean build
```

---

## API Endpoints

### Product APIs — `/api/v1/products`

#### Create Product
```
POST /api/v1/products
Content-Type: application/json

{
  "name": "Laptop",
  "price": 75000.00,
  "availableQuantity": 50
}
```

**Response `201 Created`**
```json
{
  "id": 1,
  "name": "Laptop",
  "price": 75000.00,
  "availableQuantity": 50
}
```

---

#### Get All Products
```
GET /api/v1/products
```

**Response `200 OK`**
```json
[
  { "id": 1, "name": "Laptop", "price": 75000.00, "availableQuantity": 50 },
  { "id": 2, "name": "Wireless Mouse", "price": 999.00, "availableQuantity": 200 }
]
```

---

#### Update Product Quantity
```
PATCH /api/v1/products/{productId}/quantity
Content-Type: application/json

{
  "availableQuantity": 120
}
```

**Response `200 OK`**
```json
{
  "id": 1,
  "name": "Laptop",
  "price": 75000.00,
  "availableQuantity": 120
}
```

---

### Order API — `/api/v1/orders`

#### Place Order
```
POST /api/v1/orders
Content-Type: application/json

{
  "customerName": "Suriya",
  "productId": 1,
  "quantity": 2
}
```

**Response `201 Created`**
```json
{
  "orderId": 1,
  "customerName": "Suriya",
  "productId": 1,
  "productName": "Laptop",
  "quantity": 2,
  "totalAmount": 150000.00,
  "orderedAt": "2026-05-12T10:30:00"
}
```

**Order behavior:**
- Validates that the product exists → `404` if not
- Validates stock availability → `409 Conflict` if requested qty exceeds available
- Deducts quantity from product stock atomically
- Returns full order summary with computed `totalAmount = price × quantity`

---

## Error Responses

All errors return a consistent envelope:

```json
{
  "status": 404,
  "error": "Not Found",
  "message": "Product not found with ID: 99",
  "timestamp": "2026-05-12T10:30:00",
  "validationErrors": null
}
```

| Scenario | HTTP Status |
|---|---|
| Product / resource not found | `404 Not Found` |
| Insufficient stock | `409 Conflict` |
| Validation failure (blank name, negative price, etc.) | `400 Bad Request` |
| Unexpected server error | `500 Internal Server Error` |

For validation errors, the `validationErrors` field is populated with per-field messages:

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "timestamp": "2026-05-12T10:30:00",
  "validationErrors": {
    "name": "Product name must not be blank",
    "price": "Price must be non-negative"
  }
}
```

---

## Developer Tools

### Swagger UI
Interactive API documentation available at:
```
http://localhost:8080/swagger-ui.html
```

### H2 Console
Browser-based database console for inspecting in-memory data:
```
http://localhost:8080/h2-console

JDBC URL:  jdbc:h2:mem:productdb
Username:  sa
Password:  (leave blank)
```

### OpenAPI JSON
```
http://localhost:8080/api-docs
```

---

## Seed Data

On startup, 4 sample products are inserted automatically via `data.sql`:

| ID | Name | Price (₹) | Stock |
|---|---|---|---|
| 1 | Laptop | 75,000 | 50 |
| 2 | Wireless Mouse | 999 | 200 |
| 3 | USB-C Hub | 2,499 | 100 |
| 4 | Mechanical Keyboard | 5,499 | 75 |

---

## Design Decisions

- **`PATCH` for quantity update** — semantically correct for a partial update rather than replacing the full resource with `PUT`
- **`409 Conflict` for insufficient stock** — reflects a state conflict, not a malformed request
- **`@Transactional` on service methods** — stock deduction and order creation are atomic; a failure rolls back both
- **Interface + impl separation** — `ProductService` / `OrderService` interfaces keep the controller decoupled from implementation, making it easy to swap or mock
- **`defer-datasource-initialization=true`** — ensures `data.sql` runs after Hibernate creates the schema (required in Spring Boot 2.5+)
