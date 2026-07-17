# Spring Boot Development Guide — `spring-demo`

An educational, step-by-step guide to a production-shaped Spring Boot REST API.
It is built around a single `Product` resource and a clean, layered architecture
backed by MySQL. Read the guides in order if you are new to Spring.

## The stack

| Concern            | Technology                                  |
| ------------------ | ------------------------------------------- |
| Language / Runtime | Java 17                                     |
| Framework          | Spring Boot 4.x (Spring Web MVC + Data JPA) |
| Persistence        | Hibernate (JPA) → MySQL                      |
| Boilerplate        | Lombok                                       |
| Validation         | Jakarta Bean Validation (Hibernate Validator)|
| Build              | Maven                                        |

## The layers at a glance

```
HTTP Request
    │
    ▼
┌─────────────────┐   controllers/   → maps HTTP ⇄ Java, no logic
│   Controller    │
└─────────────────┘
    │  calls
    ▼
┌─────────────────┐   service/       → business rules & orchestration
│    Service      │
└─────────────────┘
    │  calls
    ▼
┌─────────────────┐   repository/    → data access (Spring Data JPA)
│   Repository    │
└─────────────────┘
    │  ORM (Hibernate)
    ▼
┌─────────────────┐
│     MySQL       │
└─────────────────┘

Cross-cutting:  entity/ (DB model) · dto/ (API contract) · exception/ (global errors)
```

## Guides

1. [Data Flow Through the Architecture](01-data-flow-walkthrough.md) — trace one
   request from the controller down to MySQL and back.
2. [MySQL Environment Setup](02-mysql-environment-setup.md) — install, create the
   schema, and configure connection settings.
3. [Layered Architecture Best Practices — DTO vs Entity](03-layered-architecture-best-practices.md)
4. [Global Exception Handling](04-global-exception-handling.md)

## Run it locally (quick start)

```bash
# 1. Ensure MySQL is running and the schema exists (see guide 02).
# 2. Provide connection settings via environment variables:
export DB_URL="jdbc:mysql://localhost:3306/InterviewCleanApiDb?useSSL=false&serverTimezone=UTC"
export DB_USERNAME="root"
export DB_PASSWORD="your_password"

# 3. Start the app (embedded Tomcat on port 8080):
./mvnw spring-boot:run

# 4. Hit the API:
curl http://localhost:8080/api/products
```
