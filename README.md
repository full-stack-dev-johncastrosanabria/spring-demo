# Product Service API

A **RESTful Product Service** built with **Java 17**, **Spring Boot**, **Spring Data JPA**, and **MySQL**.

This project was developed as a **backend portfolio piece** to demonstrate practical skills in:

* REST API design
* layered architecture
* DTO-based request/response handling
* input validation
* global exception handling
* relational database integration with JPA/Hibernate

It also serves as a solid foundation for a future **microservices architecture**, where this application can evolve into a dedicated `product-service`.

---

## Recruiter Snapshot

This project showcases experience with:

* **Java 17**
* **Spring Boot**
* **Spring MVC**
* **Spring Data JPA**
* **Hibernate**
* **MySQL**
* **Maven**
* **DTO pattern**
* **Bean Validation**
* **Global exception handling**
* **Clean layered structure**
* **CRUD API development**

---

## Features

* Retrieve all products
* Retrieve a product by ID
* Create a new product
* Update an existing product
* Delete a product
* Validate incoming request data
* Return structured API error responses
* Use DTOs instead of exposing entities directly
* Integrate with MySQL through JPA/Hibernate

---

## Tech Stack

* **Language:** Java 17
* **Framework:** Spring Boot 4.0.5
* **Build Tool:** Maven
* **Database:** MySQL
* **ORM:** Spring Data JPA / Hibernate
* **Validation:** Spring Validation / Jakarta Validation
* **Utilities:** Lombok
* **Dev Experience:** Spring Boot DevTools

---

## Project Structure

```text
src/main/java/com/john/springdemo
├── controllers
│   └── ProductController.java
├── dto
│   ├── ProductRequestDto.java
│   └── ProductResponseDto.java
├── entity
│   └── Product.java
├── exception
│   ├── GlobalExceptionHandler.java
│   └── ResourceNotFoundException.java
├── repository
│   └── ProductRepository.java
├── service
│   └── ProductService.java
└── SpringDemoApplication.java
```

---

## Prerequisites

Before running the project, make sure you have installed:

* **Java 17**
* **Maven**
* **MySQL Server**
* **IntelliJ IDEA** or any IDE compatible with Spring Boot

---

## Database Configuration

The project uses MySQL with the following configuration in `application.yaml`:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/InterviewCleanApiDb?useSSL=false&serverTimezone=UTC
    username: root
    password: YOUR_PASSWORD
    driver-class-name: com.mysql.cj.jdbc.Driver

  jpa:
    hibernate:
      ddl-auto: none
      naming:
        physical-strategy: org.hibernate.boot.model.naming.PhysicalNamingStrategyStandardImpl
    show-sql: true
    open-in-view: false
    properties:
      hibernate:
        format_sql: true

server:
  port: 8080
  error:
    include-message: never
    include-binding-errors: never
    include-stacktrace: never
```

Replace `YOUR_PASSWORD` with your actual MySQL password.

---

## Database Schema

This service works with a `products` table using PascalCase column names:

* `Id`
* `Name`
* `Description`
* `Price`
* `Stock`
* `CreatedAtUtc`

### Example SQL Script

```sql
CREATE DATABASE IF NOT EXISTS InterviewCleanApiDb;
USE InterviewCleanApiDb;

CREATE TABLE IF NOT EXISTS products (
    Id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    Name VARCHAR(255) NOT NULL,
    Description VARCHAR(255),
    Price DECIMAL(10,2) NOT NULL,
    Stock INT NOT NULL,
    CreatedAtUtc DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);
```

---

## How to Run the Project

### Option 1: Run from IntelliJ IDEA

1. Open the project
2. Wait for Maven dependencies to load
3. Make sure MySQL is running
4. Run `SpringDemoApplication`

### Option 2: Run from Terminal

```bash
./mvnw spring-boot:run
```

---

## Base URL

```text
http://localhost:8080
```

---

## API Endpoints

### Get all products

**GET**

```http
/api/products
```

### Get product by ID

**GET**

```http
/api/products/{id}
```

Example:

```http
/api/products/1
```

### Create a product

**POST**

```http
/api/products
```

Request body:

```json
{
  "name": "Mechanical Keyboard",
  "description": "Red switches",
  "price": 150.00,
  "stock": 8
}
```

### Update a product

**PUT**

```http
/api/products/{id}
```

Request body:

```json
{
  "name": "Updated Laptop",
  "description": "Updated product description",
  "price": 999.99,
  "stock": 10
}
```

### Delete a product

**DELETE**

```http
/api/products/{id}
```

---

## Example Successful Response

```json
[
  {
    "id": 2,
    "name": "Laptop",
    "description": "Laptop for testing",
    "price": 850.50,
    "stock": 5,
    "createdAtUtc": "2026-04-20T18:34:33"
  }
]
```

---

## Validation Rules

The following validations are applied when creating or updating products:

* `name`: required
* `price`: required and must be greater than `0`
* `stock`: required and cannot be negative

### Example Validation Error Response

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Validation error",
  "errors": {
    "name": "Name is required",
    "price": "Price must be greater than 0",
    "stock": "Stock cannot be negative"
  },
  "timestamp": "2026-04-21T07:20:00Z"
}
```

---

## Error Handling

The project includes **global exception handling** to return cleaner and more professional API responses.

### Example: Product Not Found

```json
{
  "status": 404,
  "error": "Not Found",
  "message": "Product not found with id: 2",
  "timestamp": "2026-04-21T07:20:00Z"
}
```

This avoids exposing raw internal stack traces to API consumers.

---

## Why This Project Matters

This project demonstrates backend development practices that are relevant in real-world software engineering roles:

* building maintainable REST APIs
* separating concerns with controller/service/repository layers
* using DTOs for cleaner contracts
* validating requests before persistence
* handling exceptions consistently
* integrating Java applications with relational databases
* preparing an application to evolve into a microservice

---

## Suggested Next Improvements

* Pagination
* Search by product name
* Sorting
* Swagger / OpenAPI documentation
* Authentication and authorization with JWT
* Docker support
* Unit and integration tests
* Separation into microservices:

    * `product-service`
    * `auth-service`
    * `api-gateway`

---

## Author

**John Castro Sanabria**

Backend portfolio project built with Spring Boot and MySQL as a foundation for scalable API and microservices development.
