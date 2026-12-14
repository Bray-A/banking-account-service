# Banking Account Service

Java 8 · Spring Boot 2.6 · Spring Data JPA (Hibernate) · H2 in-memory

## Run
    mvn spring-boot:run        # http://localhost:8080
    mvn test                   # unit + integration tests

H2 console: http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:bankdb`, user `sa`, empty password)

## Endpoints
### POST /api/v1/account  → 201 / 400
    {"customerName":"Test","customerMobile":"09081234567","customerEmail":"test12345@gmail.com",
     "address1":"test","address2":"test","accountType":"S"}

### GET /api/v1/account/{customerNumber}  → 302 / 401
Returns the customer with `savings` / `checking` account arrays.

## Design notes
- Normalized schema: `customer` (1) → (N) `account`, FK + index on `account.customer_number`.
- Customer numbers start at 10000001, account numbers at 10001 (sequences).
- Inquiry uses an `@EntityGraph` so customer + accounts load in one query (no N+1).
- Not-found returns HTTP 401 because the exam spec says so (change `CUSTOMER_NOT_FOUND_CODE` in
  `GlobalExceptionHandler` to 404 if preferred). Success inquiry returns 302 per the spec.
- New accounts start with a 0 balance.
