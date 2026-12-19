# Payment API (banking domain, simple CRUD)

Spring Boot 3.3 · Java 17 · Maven

A small service that accepts payment instructions between two accounts, tracks their
status, and lets you amend or cancel a payment while it is still PENDING.

## Dependencies (only 4 + test)

| Dependency | Why it is here |
|---|---|
| spring-boot-starter-web | REST controllers, JSON, embedded Tomcat |
| spring-boot-starter-data-jpa | Entity + repository, no SQL needed |
| spring-boot-starter-validation | `@Valid`, `@Pattern`, `@DecimalMin` on the request |
| h2 (runtime) | In-memory DB, nothing to install |
| spring-boot-starter-test (test) | JUnit 5, Mockito, MockMvc |

## Run and test

```bash
mvn spring-boot:run     # http://localhost:8080
mvn test
```

H2 console: http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:paymentdb`, user `sa`, empty password).

## Endpoints

| Action | Call | Success |
|---|---|---|
| Create payment | `POST /api/v1/payments` + `Idempotency-Key` header | 201 + Location (200 if replayed) |
| Get one | `GET /api/v1/payments/{id}` | 200 |
| List (optional filter) | `GET /api/v1/payments?status=PENDING` | 200 |
| Amend amount/description | `PUT /api/v1/payments/{id}` | 200 |
| Cancel | `DELETE /api/v1/payments/{id}` | 204 |

Errors: 400 bad input · 404 not found · 409 wrong state or duplicate · 422 business rule · 500 unexpected.

## Try it

```bash
# Create a payment (note the Idempotency-Key header)
curl -i -X POST http://localhost:8080/api/v1/payments \
  -H "Content-Type: application/json" \
  -H "Idempotency-Key: order-1001" \
  -d '{"fromAccount":"1234567890","toAccount":"0987654321","amount":2500.50,"currency":"INR","description":"Rent"}'

# Send the SAME request again: you get 200 and the same payment, not a second one
curl -i -X POST http://localhost:8080/api/v1/payments \
  -H "Content-Type: application/json" \
  -H "Idempotency-Key: order-1001" \
  -d '{"fromAccount":"1234567890","toAccount":"0987654321","amount":2500.50,"currency":"INR","description":"Rent"}'

# Use the id from the response
curl http://localhost:8080/api/v1/payments
curl http://localhost:8080/api/v1/payments/<id>
curl "http://localhost:8080/api/v1/payments?status=PENDING"

curl -X PUT http://localhost:8080/api/v1/payments/<id> \
  -H "Content-Type: application/json" \
  -d '{"amount":3000.00,"description":"Rent + maintenance"}'

curl -i -X DELETE http://localhost:8080/api/v1/payments/<id>

# Same account on both sides -> 422
curl -i -X POST http://localhost:8080/api/v1/payments \
  -H "Content-Type: application/json" -H "Idempotency-Key: bad-1" \
  -d '{"fromAccount":"1234567890","toAccount":"1234567890","amount":10,"currency":"INR"}'

# Invalid fields -> 400 with fieldErrors
curl -i -X POST http://localhost:8080/api/v1/payments \
  -H "Content-Type: application/json" -H "Idempotency-Key: bad-2" \
  -d '{"fromAccount":"123","toAccount":"0987654321","amount":0,"currency":"usd"}'
```

## Payment lifecycle

```
POST --> PENDING --(processor, later phase)--> COMPLETED
            |
            +--(DELETE)--> CANCELLED
```

Only PENDING payments can be amended or cancelled. A COMPLETED payment returns 409.
Nothing in this phase moves a payment to COMPLETED; in the Kafka phase a consumer will do that.

## Layers

```
Controller  ->  Service  ->  Repository  ->  H2
(HTTP, DTO)    (rules,       (JPA)
               transactions)
```

- `controller/` handles HTTP only: status codes, headers, `@Valid`
- `service/` holds the rules (idempotency, same-account check, state checks) and `@Transactional`
- `repository/` is an interface; Spring Data generates the implementation
- `dto/` request and response records, so the entity never leaks and account numbers are masked
- `exception/` custom exceptions plus one `@RestControllerAdvice` for consistent errors

## Banking decisions you can explain in an interview

1. **BigDecimal for money, never double.** Floating point cannot represent 0.10 exactly; a payment system cannot be off by a fraction.
2. **Idempotency-Key header.** Networks retry. If the client times out and resends, the key lets the server return the original payment instead of debiting twice. The service checks the key first, and a unique DB constraint catches two requests racing in at the same moment (handled as 409).
3. **DELETE cancels, it does not erase.** Banks keep an audit trail, so the row stays and the status becomes CANCELLED. Cancelling twice is harmless, so DELETE stays idempotent.
4. **State machine.** Amend or cancel only while PENDING. The rule lives on the service, not scattered across controllers.
5. **Account numbers are masked** in responses (`******7890`) and never logged in full.
6. **Status codes with meaning.** 400 malformed, 422 valid shape but breaks a business rule, 409 conflicts with current state, 404 not found.
7. **Accounts and currency are immutable** after creation (`updatable = false`).
8. **No stack traces to clients.** The 500 handler logs the cause and returns a generic message.

## If the interviewer gives a time limit

Each step is runnable, so stop whenever time runs out:
1. `Payment` entity + repository + `POST` and `GET /{id}`
2. `GET` list, `PUT`, `DELETE` (cancel)
3. `@Valid` on the request
4. `GlobalExceptionHandler`
5. Idempotency-Key check
6. Mockito test for the service

## Honest limitations (say these before they ask)

- No real money movement or account balance checks; that belongs to a separate account/ledger service.
- No authentication yet (production would use OAuth2/JWT via Spring Security).
- A replayed key with a different body just returns the original payment; stricter systems compare a request hash and return 422.
- In-memory H2; production would use a real database and Flyway migrations instead of `ddl-auto`.
