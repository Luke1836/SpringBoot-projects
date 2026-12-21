# Store Backend - Spring Boot

## Requirements
- Java 17+
- Maven 3.9+

## Run
```bash
mvn spring-boot:run
```

The default profile uses an in-memory H2 database. H2 console: `http://localhost:8080/h2-console`
(JDBC URL: `jdbc:h2:mem:storedb`, username `sa`, blank password).

All endpoints use the `/api/v1` prefix.

## Product API
- `GET /api/v1/products?page=0&size=10&q=shoe&category=Footwear&sortBy=createdAt&direction=desc`
- `GET /api/v1/products/{id}`
- `POST /api/v1/products`
- `PUT /api/v1/products/{id}`
- `DELETE /api/v1/products/{id}`

Create/update product JSON:
```json
{
  "sku": "SHOE-001",
  "name": "Everyday Running Shoe",
  "category": "Footwear",
  "price": 2499.00,
  "stockQty": 12
}
```

## Order API
- `POST /api/v1/orders`
- `GET /api/v1/orders`
- `GET /api/v1/orders/{id}`
- `POST /api/v1/orders/{id}/cancel`

Place order JSON:
```json
{
  "customerName": "Alex",
  "items": [
    { "productId": 1, "quantity": 2 },
    { "productId": 3, "quantity": 1 }
  ]
}
```

Client-supplied prices are not accepted. The server calculates all amounts from the current product prices.

## Notes
- Product updates use PUT and require the complete product request, including SKU.
- Duplicate SKUs are checked case-insensitively in the service and protected by a database unique constraint.
- Orders aggregate repeated product IDs into one order item and validate the combined quantity.
- Products are locked in ascending ID order during order placement/cancellation to reduce race conditions and deadlocks.
- The exception handler returns a consistent `{status,error,message,details}` response.
- For production, use PostgreSQL, Flyway/Liquibase migrations, and configure database credentials through environment variables. Replace `ddl-auto=update` with `validate`.
