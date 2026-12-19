
# Banking Payment System

A banking-domain backend system built using Java and Spring Boot,
focused on reliable payment processing, scalable backend architecture,
data consistency, and maintainable REST APIs.

The project is being developed incrementally, starting with a
payment service and evolving towards a distributed microservices
architecture.

## Current Features

- RESTful payment CRUD APIs
- Request validation using Jakarta Bean Validation
- DTO-based request and response handling
- Centralized exception handling
- Payment status and state validation
- Idempotent payment creation
- Transaction management using Spring Data JPA
- H2 in-memory database integration
- Controller and service test coverage

## Technology Stack

| Technology | Purpose |
|------------|---------|
| Java 17 | Core application development |
| Spring Boot 3.3.5 | Backend application framework |
| Spring Data JPA | Data persistence |
| Hibernate | Object-relational mapping |
| H2 Database | Local development database |
| Maven | Build and dependency management |
| JUnit 5 | Application testing |
| Mockito | Dependency mocking |
| Git | Version control |

## Project Structure

```text
banking-payment-system/
├── payment-service/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   └── resources/
│   │   └── test/
│   ├── pom.xml
│   └── README.md
├── .gitignore
└── README.md
```

## Application Architecture

```mermaid
flowchart TD
    A[API Client] --> B[REST Controller]
    B --> C[Service Layer]
    C --> D[Repository Layer]
    D --> E[(H2 Database)]
```

The application follows a layered architecture with separation
of concerns between API handling, business logic, and data access.

## Getting Started

### Prerequisites

- Java 17
- Maven 3.6.3 or later
- Git

### Build the Application

```bash
cd payment-service
mvn clean install
```

### Run the Application

```bash
mvn spring-boot:run
```

### Application Endpoints

- Payment API: http://localhost:8080/api/v1/payments
- H2 Console: http://localhost:8080/h2-console

### Run Tests

```bash
mvn test
```

## Development Roadmap

- [x] Payment CRUD APIs
- [x] Request validation and exception handling
- [x] Payment idempotency
- [ ] Java 25 migration
- [ ] Pagination, sorting, and filtering
- [ ] PostgreSQL integration
- [ ] Database indexing and Flyway migrations
- [ ] Concurrency and thread-safe payment processing
- [ ] Optimistic and pessimistic locking
- [ ] Redis caching
- [ ] Spring Security, JWT, and OAuth 2.0
- [ ] Microservices architecture
- [ ] Apache Kafka and event-driven communication
- [ ] Distributed transaction management
- [ ] Fault tolerance and resilience
- [ ] Monitoring and distributed tracing
- [ ] Docker and CI/CD integration

## Service Documentation

- [Payment Service](payment-service/README.md)

## Project Status

Active development.

This is an independent portfolio project designed to explore
production-oriented backend engineering practices in the banking domain.
