<h1 align="center">Banking Payment System</h1>

<p align="center">
  Reliable Payments · Scalable Architecture · Data Consistency
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-25-ED8B00?style=flat-square&logo=openjdk&logoColor=white" alt="Java"/>
  <img src="https://img.shields.io/badge/Spring%20Boot-4.2.1-6DB33F?style=flat-square&logo=springboot&logoColor=white" alt="Spring Boot"/>
  <img src="https://img.shields.io/badge/Maven-3.9.16-C71A36?style=flat-square&logo=apachemaven&logoColor=white" alt="Maven"/>
  <img src="https://img.shields.io/badge/JUnit-6-25A162?style=flat-square&logo=junit5&logoColor=white" alt="JUnit"/>
  <img src="https://img.shields.io/badge/Database-H2-4479A1?style=flat-square" alt="H2 Database"/>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Status-Active%20Development-blue?style=flat-square" alt="Project Status"/>
</p>

<p align="center">
  <a href="#overview">Overview</a> •
  <a href="#application-architecture">Architecture</a> •
  <a href="#key-features">Features</a> •
  <a href="#getting-started">Getting Started</a> •
  <a href="#development-roadmap">Roadmap</a>
</p>

---

## Overview

Banking Payment System is a backend engineering project built using Java and Spring Boot, designed around reliable payment processing, transaction consistency, and maintainable REST APIs.

The project starts with a modular payment service and progressively evolves towards a scalable, secure, concurrent, and event-driven microservices architecture.

### Engineering Objectives

- Reliable and idempotent payment processing
- Clean architecture and separation of concerns
- Transaction integrity and data consistency
- High-performance concurrent processing
- Secure and resilient distributed systems
- Automated testing and reproducible builds

## Key Features

| Capability | Implementation |
|:-----------|:---------------|
| Payment Management | RESTful APIs for creating, retrieving, updating, and deleting payments |
| Request Validation | Jakarta Bean Validation and DTO-based request handling |
| Error Handling | Centralized exception handling and structured error responses |
| Payment Lifecycle | Payment status and state transition validation |
| Idempotency | Idempotent payment creation to prevent duplicate requests |
| Transaction Management | Declarative transaction management using Spring |
| Data Persistence | Spring Data JPA, Hibernate, and H2 |
| Automated Testing | Controller and service layer tests using JUnit and Mockito |
| Build Management | Multi-module Maven architecture and Maven Wrapper |

## Application Architecture

The current implementation follows a layered architecture, separating API handling, business logic, and data persistence.

```mermaid
graph TD
    A["API Client"] --> B["REST Controller"]
    B --> C["Service Layer"]
    C --> D["Repository Layer"]
    D --> E[("H2 Database")]
```

### Architectural Responsibilities

| Layer | Responsibility |
|:------|:---------------|
| Controller | REST endpoints, request handling, and input validation |
| Service | Business rules, payment lifecycle, and transaction management |
| Repository | Data access and persistence operations |
| DTO | Request and response contracts |
| Entity | Domain model and database mapping |
| Exception Handler | Consistent error handling across REST endpoints |

## Technology Stack

| Category | Technologies |
|:---------|:-------------|
| Programming Language | Java 25 |
| Backend Framework | Spring Boot 4.2.1 |
| API Development | Spring MVC, REST APIs |
| Persistence | Spring Data JPA, Hibernate |
| Database | H2 |
| Validation | Jakarta Bean Validation |
| Testing | JUnit 6, Mockito |
| Build Tool | Maven 3.9.16, Maven Wrapper |
| Version Control | Git, GitHub |

## Platform Modernization

The project was initially developed using Java 17 and Spring Boot 3.3.5 and subsequently migrated to Java 25 and Spring Boot 4.2.1.

| Component | Previous | Current |
|:----------|:---------|:--------|
| Java | 17 | 25 |
| Spring Boot | 3.3.5 | 4.2.1 |
| Jackson | 2 | 3 |
| JUnit | 5 | 6 |

### Migration Highlights

- Migrated Spring MVC and testing dependencies to Spring Boot 4 modules.
- Adapted test serialization to Jackson 3 and replaced `@MockBean` with `@MockitoBean`.
- Integrated the dedicated H2 Console module for local database inspection.
- Retained Maven 3.9.16 after successful compatibility verification.
- Preserved existing API contracts and business logic.

### Migration Validation

- Successful Maven clean build.
- All 30 automated tests passed with zero failures.
- Executable JAR startup verified using Java 25.
- Payment API regression testing completed through Postman.

## Project Structure

```text
banking-payment-system/
│
├── .mvn/
│   └── wrapper/
│       └── maven-wrapper.properties
│
├── payment-service/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/example/payment/
│   │   │   │   ├── controller/
│   │   │   │   ├── dto/
│   │   │   │   ├── entity/
│   │   │   │   ├── exception/
│   │   │   │   ├── repository/
│   │   │   │   ├── service/
│   │   │   │   └── PaymentApiApplication.java
│   │   │   └── resources/
│   │   │       └── application.properties
│   │   └── test/
│   ├── pom.xml
│   └── README.md
│
├── .gitattributes
├── .gitignore
├── mvnw
├── mvnw.cmd
├── pom.xml
└── README.md
```

The repository uses a multi-module Maven structure to support the independent development and future expansion of backend services.

## Getting Started

### Prerequisites

- JDK 25
- Git

> Maven is provided through the Maven Wrapper. A separate Maven installation is not required.

### 1. Clone the Repository

```bash
git clone https://github.com/Renu-77/banking-payment-system.git
cd banking-payment-system
```

### 2. Build the Project

**Windows**

```powershell
.\mvnw.cmd clean install
```

**Linux / macOS**

```bash
./mvnw clean install
```

### 3. Start the Payment Service

**Windows**

```powershell
.\mvnw.cmd -pl payment-service spring-boot:run
```

**Linux / macOS**

```bash
./mvnw -pl payment-service spring-boot:run
```

### 4. Access the Application

| Resource | URL |
|:---------|:----|
| Payment API | http://localhost:8080/api/v1/payments |
| H2 Database Console | http://localhost:8080/h2-console |

## Database Configuration

The current implementation uses an H2 in-memory database for local development.

| Property | Value |
|:---------|:------|
| JDBC URL | `jdbc:h2:mem:paymentdb` |
| Username | `sa` |
| Password | Empty |

> Data is stored in memory and is not retained after application shutdown. PostgreSQL integration is planned as part of the database enhancement phase.

## Testing

The project includes automated controller and service layer tests using JUnit 6 and Mockito.

**Windows**

```powershell
.\mvnw.cmd test
```

**Linux / macOS**

```bash
./mvnw test
```

Test execution reports are generated by Maven Surefire at:

```text
payment-service/target/surefire-reports/
```

## Development Roadmap

The system is being developed incrementally through the following engineering milestones.

| Phase | Engineering Milestone | Status |
|:------|:----------------------|:-------|
| 01 | Backend Foundation | Completed |
| 02 | Java and Database Engineering | Planned |
| 03 | Concurrency and Performance | Planned |
| 04 | Caching and Security | Planned |
| 05 | Distributed Microservices | Planned |
| 06 | Production Readiness | Planned |

<details>
<summary><b>Phase 01 — Backend Foundation</b></summary>

- [x] RESTful payment CRUD APIs
- [x] DTO-based request and response handling
- [x] Request validation
- [x] Centralized exception handling
- [x] Payment lifecycle validation
- [x] Idempotent payment creation
- [x] Transaction management
- [x] Controller and service layer testing
- [x] Multi-module Maven architecture
- [x] Maven Wrapper integration

</details>

<details>
<summary><b>Phase 02 — Java and Database Engineering</b></summary>

- [x] Java 25 migration
- [ ] Pagination, sorting, and advanced filtering
- [ ] PostgreSQL integration
- [ ] Database indexing and query optimization
- [ ] Flyway database migrations
- [ ] Database connection pooling
- [ ] Transaction isolation and propagation
- [ ] Advanced persistence strategies

</details>

<details>
<summary><b>Phase 03 — Concurrency and Performance</b></summary>

- [ ] Multithreading and thread lifecycle
- [ ] Executor Framework and thread pools
- [ ] CompletableFuture and asynchronous processing
- [ ] Race condition prevention
- [ ] Thread safety and synchronization
- [ ] ReentrantLock and locking mechanisms
- [ ] Concurrent collections and atomic operations
- [ ] Virtual threads
- [ ] Optimistic and pessimistic locking
- [ ] Concurrent payment processing
- [ ] Performance benchmarking

</details>

<details>
<summary><b>Phase 04 — Caching and Security</b></summary>

- [ ] Redis caching
- [ ] Cache invalidation strategies
- [ ] Distributed caching
- [ ] Spring Security
- [ ] JWT authentication
- [ ] OAuth 2.0
- [ ] Role-based access control
- [ ] Secure API development

</details>

<details>
<summary><b>Phase 05 — Distributed Microservices</b></summary>

- [ ] Microservices decomposition
- [ ] Synchronous and asynchronous communication
- [ ] API Gateway
- [ ] Service discovery and load balancing
- [ ] Apache Kafka and event-driven architecture
- [ ] Distributed transaction management
- [ ] Saga pattern and compensating transactions
- [ ] Transactional outbox pattern
- [ ] Circuit breakers, retries, and timeouts
- [ ] Fault tolerance and resilience

</details>

<details>
<summary><b>Phase 06 — Production Readiness</b></summary>

- [ ] Integration testing
- [ ] Testcontainers
- [ ] OpenAPI and Swagger documentation
- [ ] Application health checks and monitoring
- [ ] Centralized logging
- [ ] Distributed tracing
- [ ] Performance and load testing
- [ ] Docker containerization
- [ ] CI/CD automation

</details>

## Service Documentation

| Service | Responsibility | Documentation |
|:--------|:---------------|:--------------|
| Payment Service | Payment management and transaction processing | [View Documentation](./payment-service/README.md) |

---

<p align="center">
  <b>Banking Payment System</b>
  <br/>
  An independent backend engineering portfolio project.
  <br/>
  Designed with a focus on reliability, scalability, and maintainability.
</p>
