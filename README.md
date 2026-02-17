# API Users – Technical Test

Spring Boot REST API for user management using an in-memory data store.

This project demonstrates clean architecture principles, dynamic filtering logic, encrypted authentication, validation, logging, and OpenAPI documentation.

---

## 📌 Overview

The application provides:

- CRUD operations for users
- Dynamic filtering using `field + operator + value`
- AES-256 (GCM) encrypted authentication
- Input validation
- Structured logging
- Swagger documentation

The implementation intentionally avoids database usage to focus on business logic and extensibility.

---

## 🧰 Tech Stack

- Java 17
- Spring Boot 3
- In-memory storage (List)
- AES-256 (GCM mode)
- Spring Validation
- SLF4J Logging
- Springdoc OpenAPI (Swagger)

---

App runs on:
http://localhost:8080

## Swagger
http://localhost:8080/swagger-ui/index.html

## Endpoints

GET /users
POST /users
PATCH /users/{id}
DELETE /users/{id}
POST /login

## Extras implemented
- Postman collection
- Swagger~~~~
    