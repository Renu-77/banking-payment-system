<h1 align="center">Payment Service</h1>

<p align="center">
  Payment Management · Transaction Integrity · Idempotency
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-25-ED8B00?style=flat-square&logo=openjdk&logoColor=white" alt="Java"/>
  <img src="https://img.shields.io/badge/Spring%20Boot-4.2.1-6DB33F?style=flat-square&logo=springboot&logoColor=white" alt="Spring Boot"/>
  <img src="https://img.shields.io/badge/API-REST-0078D4?style=flat-square" alt="REST API"/>
  <img src="https://img.shields.io/badge/Persistence-Spring%20Data%20JPA-59666C?style=flat-square" alt="Spring Data JPA"/>
  <img src="https://img.shields.io/badge/Testing-JUnit%206-25A162?style=flat-square&logo=junit5&logoColor=white" alt="JUnit"/>
</p>

<p align="center">
  <a href="../README.md">Banking Payment System</a> •
  <a href="#overview">Overview</a> •
  <a href="#application-architecture">Architecture</a> •
  <a href="#api-reference">API Reference</a> •
  <a href="#engineering-design-decisions">Design Decisions</a> •
  <a href="#testing">Testing</a>
</p>

---

## Overview

The Payment Service is a banking-domain backend module responsible for managing payment instructions between accounts, validating business rules, maintaining payment lifecycle states, and ensuring transactional data consistency.

Built using Java and Spring Boot, the service exposes RESTful APIs with structured request validation, idempotent payment creation, centralized exception handling, and transactional persistence.

It serves as the foundational component of the Banking Payment System, with planned enhancements for concurrent processing, distributed communication, security, and scalability.

## Core Capabilities

| Capability | Description |
|:-----------|:------------|
| Payment Management | Create, retrieve, list, amend, and cancel payment instructions |
| Idempotency | Prevent duplicate payment creation using client-provided idempotency keys |
| Lifecycle Management | Enforce valid payment state transitions |
| Monetary Precision | Represent financial amounts using BigDecimal |
| Transaction Integrity | Manage persistence operations through declarative transactions |
| Request Validation | Validate incoming requests using Jakarta Bean Validation |
| Data Protection | Mask account numbers in API responses |
| Error Handling | Return consistent and structured API error responses |
| Automated Testing | Validate controller and service behavior using JUnit and Mockito |

## Application Architecture

The service follows a layered architecture that separates HTTP communication, business logic, and persistence responsibilities.

```mermaid
graph TD
    A["API Client"] --> B["Payment Controller"]
    B --> C["Payment Service"]
    C --> D["Payment Repository"]
    D --> E[("H2 Database")]
```

### Architectural Responsibilities

| Component | Responsibility |
|:----------|:---------------|
| Controller | REST endpoints, HTTP status codes, headers, and request validation |
| Service | Business rules, idempotency, lifecycle validation, and transaction management |
| Repository | Database access through Spring Data JPA |
| DTO | Request and response contracts, independent of persistence entities |
| Entity | Payment domain model and database mapping |
| Exception Handler | Centralized exception handling using RestControllerAdvice |

## Payment Lifecycle

Payment instructions are governed by explicit lifecycle states.

```mermaid
graph TD
    A["Create Payment"] --> B["PENDING"]
    B -->|"Cancel Payment"| C["CANCELLED"]
    B -.->|"Future Payment Processor"| D["COMPLETED"]
```

| Status | Description |
|:-------|:------------|
| PENDING | Payment instruction created and awaiting processing |
| CANCELLED | Payment instruction cancelled before completion |
| COMPLETED | Payment successfully processed by a future processing component |

### Lifecycle Rules

- Newly created payments are assigned the PENDING status.
- Only PENDING payments can be amended.
- Only PENDING payments can transition to CANCELLED.
- Repeated cancellation requests are handled idempotently.
- Completed payments cannot be amended or cancelled.
- Payment cancellation preserves the database record instead of physically deleting it.

> The current implementation manages payment instructions and their lifecycle. Actual fund transfers and the transition to COMPLETED are planned for a future processing phase.

## Technology Stack & Dependencies

| Dependency | Responsibility |
|:-----------|:---------------|
| spring-boot-starter-webmvc | REST APIs, JSON serialization, and embedded Tomcat |
| spring-boot-starter-data-jpa | Data persistence, repositories, and transaction support |
| spring-boot-starter-validation | Request validation using Jakarta Bean Validation |
| h2 | In-memory database for local development |
| spring-boot-h2console | Browser-based database inspection and SQL execution during local development |
| spring-boot-starter-webmvc-test | JUnit 6, Mockito, and MockMvc |

## Package Structure

```text
payment-service/
├── src/
│   ├── main/
│   │   ├── java/com/example/payment/
│   │   │   ├── controller/
│   │   │   │   └── PaymentController.java
│   │   │   ├── dto/
│   │   │   │   ├── PaymentRequest.java
│   │   │   │   ├── PaymentResponse.java
│   │   │   │   └── PaymentUpdateRequest.java
│   │   │   ├── entity/
│   │   │   │   ├── Payment.java
│   │   │   │   └── PaymentStatus.java
│   │   │   ├── exception/
│   │   │   │   ├── ErrorResponse.java
│   │   │   │   ├── GlobalExceptionHandler.java
│   │   │   │   ├── InvalidPaymentException.java
│   │   │   │   ├── InvalidPaymentStateException.java
│   │   │   │   └── PaymentNotFoundException.java
│   │   │   ├── repository/
│   │   │   │   └── PaymentRepository.java
│   │   │   ├── service/
│   │   │   │   ├── PaymentCreationResult.java
│   │   │   │   └── PaymentService.java
│   │   │   └── PaymentApiApplication.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/com/example/payment/
│           ├── controller/
│           │   └── PaymentControllerTest.java
│           └── service/
│               └── PaymentServiceTest.java
├── pom.xml
└── README.md
```

## Getting Started

### Prerequisites

- JDK 25
- Git

The project uses Maven Wrapper. A separate Maven installation is not required.

Execute the following commands from the root `banking-payment-system` directory.

### Build the Service

**Windows**

```powershell
.\mvnw.cmd -pl payment-service clean install
```

**Linux / macOS**

```bash
./mvnw -pl payment-service clean install
```

### Run the Service

**Windows**

```powershell
.\mvnw.cmd -pl payment-service spring-boot:run
```

**Linux / macOS**

```bash
./mvnw -pl payment-service spring-boot:run
```

The service runs locally at:

```text
http://localhost:8080
```

## API Reference

### Base URL

```text
/api/v1/payments
```

### Available Endpoints

| Method | Endpoint | Description | Success |
|:-------|:---------|:------------|:--------|
| POST | `/api/v1/payments` | Create a payment | 201 / 200 |
| GET | `/api/v1/payments/{id}` | Retrieve a payment by ID | 200 |
| GET | `/api/v1/payments` | Retrieve all payments | 200 |
| GET | `/api/v1/payments?status=PENDING` | Filter payments by status | 200 |
| PUT | `/api/v1/payments/{id}` | Amend payment details | 200 |
| DELETE | `/api/v1/payments/{id}` | Cancel a payment | 204 |

### HTTP Response Codes

| Status Code | Meaning |
|:------------|:--------|
| 200 OK | Successful retrieval, update, or idempotent replay |
| 201 Created | Payment instruction successfully created |
| 204 No Content | Payment successfully cancelled |
| 400 Bad Request | Invalid request parameters or validation failure |
| 404 Not Found | Requested payment does not exist |
| 409 Conflict | Invalid payment state or conflicting creation |
| 422 Unprocessable Entity | Request violates a business rule |
| 500 Internal Server Error | Unexpected server-side failure |

## API Usage & Examples

The following examples use fictional account numbers for local testing.

The following API request examples use Bash syntax and can be executed through Git Bash, Linux, or macOS. Alternatively, the requests can be imported into Postman.

<details open>
<summary><b>01 — Create a Payment</b></summary>

### Request

```http
POST /api/v1/payments
Content-Type: application/json
Idempotency-Key: order-1001
```

### Request Body

```json
{
  "fromAccount": "1234567890",
  "toAccount": "0987654321",
  "amount": 2500.50,
  "currency": "INR",
  "description": "Rent"
}
```

### Example API Request

```bash
curl -i -X POST http://localhost:8080/api/v1/payments \
  -H "Content-Type: application/json" \
  -H "Idempotency-Key: order-1001" \
  -d '{
    "fromAccount": "1234567890",
    "toAccount": "0987654321",
    "amount": 2500.50,
    "currency": "INR",
    "description": "Rent"
  }'
```

### Expected Behavior

- Returns HTTP 201 Created for a new payment.
- Includes a Location header identifying the created resource.
- Initializes the payment with PENDING status.
- Masks account numbers in the response.
- Returns HTTP 200 OK with the existing payment when the same request is replayed with the same idempotency key.

</details>

<details>
<summary><b>02 — Retrieve Payments</b></summary>

Retrieve all payments:

```bash
curl -i http://localhost:8080/api/v1/payments
```

Retrieve a specific payment:

```bash
curl -i http://localhost:8080/api/v1/payments/PAYMENT_ID
```

Filter payments by status:

```bash
curl -i "http://localhost:8080/api/v1/payments?status=PENDING"
```

Replace `PAYMENT_ID` with the identifier returned during payment creation.

</details>

<details>
<summary><b>03 — Amend a Payment</b></summary>

```bash
curl -i -X PUT http://localhost:8080/api/v1/payments/PAYMENT_ID \
  -H "Content-Type: application/json" \
  -d '{
    "amount": 3000.00,
    "description": "Rent + maintenance"
  }'
```

Only the permitted payment fields can be amended.

The payment must be in PENDING status.

</details>

<details>
<summary><b>04 — Cancel a Payment</b></summary>

```bash
curl -i -X DELETE http://localhost:8080/api/v1/payments/PAYMENT_ID
```

Expected response:

```http
HTTP/1.1 204 No Content
```

The payment record is retained and its status is changed to CANCELLED.

</details>

<details>
<summary><b>05 — Business Rule Validation</b></summary>

A payment cannot have the same source and destination account.

```bash
curl -i -X POST http://localhost:8080/api/v1/payments \
  -H "Content-Type: application/json" \
  -H "Idempotency-Key: invalid-payment-001" \
  -d '{
    "fromAccount": "1234567890",
    "toAccount": "1234567890",
    "amount": 10.00,
    "currency": "INR"
  }'
```

Expected response:

```http
HTTP/1.1 422 Unprocessable Entity
```

</details>

<details>
<summary><b>06 — Request Validation</b></summary>

```bash
curl -i -X POST http://localhost:8080/api/v1/payments \
  -H "Content-Type: application/json" \
  -H "Idempotency-Key: invalid-payment-002" \
  -d '{
    "fromAccount": "123",
    "toAccount": "0987654321",
    "amount": 0,
    "currency": "usd"
  }'
```

Expected response:

```http
HTTP/1.1 400 Bad Request
```

The structured error response identifies request validation failures.

</details>

## Idempotency

Payment creation supports client-provided idempotency keys to prevent duplicate payment instructions during retries.

```mermaid
graph TD
    A["Create Payment Request"] --> B{"Idempotency Key Exists?"}
    B -->|"Yes"| C["Return Existing Payment"]
    B -->|"No"| D["Validate and Create Payment"]
    D --> E["Persist Payment"]
    E --> F["201 Created"]
    C --> G["200 OK"]
```

The service checks for an existing payment associated with the idempotency key before creating a new record.

A database-level unique constraint provides an additional safeguard against duplicate records when concurrent requests use the same key.

Conflicting concurrent creation attempts may return HTTP 409 Conflict.

### Current Idempotency Behavior

| Scenario | Behavior |
|:---------|:---------|
| New idempotency key | Create a new payment |
| Existing key with the same request | Return the existing payment |
| Existing key with a different request | Return the existing payment |
| Concurrent duplicate creation | Database uniqueness constraint prevents duplicate records |

Request fingerprinting and payload comparison are planned enhancements for stricter idempotency guarantees.

## Engineering Design Decisions

| Design Decision | Engineering Rationale |
|:----------------|:----------------------|
| BigDecimal for monetary values | Avoid floating-point precision errors in financial amounts |
| Idempotency keys | Prevent duplicate payment instructions during client retries |
| Database uniqueness constraint | Enforce uniqueness at the persistence layer |
| Logical cancellation | Preserve payment records instead of physically deleting them |
| Explicit lifecycle states | Prevent invalid payment state transitions |
| DTO-based API contracts | Decouple external API responses from persistence entities |
| Account number masking | Reduce exposure of sensitive account information in responses |
| Declarative transactions | Maintain consistency across persistence operations |
| Non-updatable account and currency fields | Protect immutable payment attributes during updates |
| Centralized exception handling | Provide consistent error responses without exposing internal stack traces |
| Layered architecture | Improve maintainability, testability, and separation of concerns |

## Database Configuration

The service currently uses an H2 in-memory database for local development.

| Property | Value |
|:---------|:------|
| Database | H2 |
| JDBC URL | `jdbc:h2:mem:paymentdb` |
| Username | `sa` |
| Password | Empty |
| H2 Console | `http://localhost:8080/h2-console` |

The H2 console is intended for local development only.

> Database contents are not retained after application shutdown. PostgreSQL and Flyway migrations are planned for persistent database management.

## Testing

The service includes automated controller and service layer tests.

| Test Component | Responsibility |
|:---------------|:---------------|
| PaymentControllerTest | REST API behavior, request validation, and HTTP responses |
| PaymentServiceTest | Payment business logic and service-level behavior |
| JUnit 6 | Test execution and assertions |
| Mockito | Mocking application dependencies |
| MockMvc | Testing Spring MVC endpoints |

### Run Tests

Execute from the root project directory.

**Windows**

```powershell
.\mvnw.cmd -pl payment-service test
```

**Linux / macOS**

```bash
./mvnw -pl payment-service test
```

### Test Reports

Maven Surefire generates test execution reports at:

```text
payment-service/target/surefire-reports/
```

These reports contain test execution summaries, failures, errors, and execution times.

## Current Scope & Limitations

The current implementation focuses on establishing a reliable payment management foundation.

| Area | Current Implementation | Planned Enhancement |
|:-----|:-----------------------|:--------------------|
| Payment Processing | Payment instruction management | Account and ledger integration |
| Database | H2 in-memory database | PostgreSQL and Flyway |
| Idempotency | Key-based duplicate prevention | Request fingerprinting and stricter conflict handling |
| Concurrency | Database uniqueness constraints | Advanced locking and thread-safe processing |
| Authentication | Not yet implemented | Spring Security, JWT, and OAuth 2.0 |
| Payment Completion | Lifecycle state defined | Event-driven payment processor |
| Observability | Basic application logging | Metrics, monitoring, and distributed tracing |

## Planned Enhancements

- Pagination, sorting, and advanced filtering
- PostgreSQL integration and database indexing
- Flyway database migrations
- Transaction isolation and propagation
- Optimistic and pessimistic locking
- Executor Framework and thread pool management
- CompletableFuture and asynchronous processing
- Virtual threads and concurrent payment processing
- Redis caching and cache invalidation
- Spring Security and API authorization
- Kafka-based event-driven communication
- Integration testing using Testcontainers
- OpenAPI documentation
- Monitoring, Docker, and CI/CD integration

For the complete system-level development roadmap, refer to the [Banking Payment System documentation](../README.md).

---

<p align="center">
  <b>Payment Service</b>
  <br/>
  A foundational module of the Banking Payment System.
  <br/>
  Built with a focus on reliability, data consistency, and maintainability.
</p>
