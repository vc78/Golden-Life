# Golden Life Private Limited — Architecture Documentation

## 1. System Overview

Golden Life Backend is a modular monolith built with:
- **Language**: Java 26 (Oracle JDK 26.0.2.1)
- **Framework**: Spring Boot 4.2.0
- **Database**: MySQL Server 8.0.40 (`golden_life_db`)
- **Security**: Spring Security with BCrypt password hashing & JWT token validation (stateless)
- **ORM / Persistence**: Spring Data JPA & Hibernate 7.4.x with strict schema validation (`spring.jpa.hibernate.ddl-auto=validate`)

## 2. Layered Architecture

```
Client Requests
       │
       ▼
[ Controller Layer ]      <── Thin, request validation, HTTP status mapping
       │
       ▼
  [ Service Layer ]       <── Business logic, transactions (@Transactional), domain rules
       │
       ▼
 [ Repository Layer ]     <── Spring Data JPA interfaces
       │
       ▼
   [ MySQL 8.0 ]          <── Pre-existing tables, strict foreign keys, indexes
```

DTOs and explicit Mappers isolate domain entities from client JSON boundaries. No JPA entity is exposed directly in API responses.

## 3. Implemented Modules

### Common Foundation
- **Standard Response**: `ApiResponse<T>` providing consistent `success`, `message`, `data`, and `timestamp`.
- **Error Response**: `ApiErrorResponse` providing status code, error phrase, detailed message, path, and per-field validation error maps.
- **Global Exception Handler**: `@RestControllerAdvice` mapping domain exceptions (`ResourceNotFoundException`, `DuplicateResourceException`, `BusinessRuleException`, `MethodArgumentNotValidException`) to clear HTTP status codes without leaking stack traces.
- **Security Configuration**: `SecurityConfig` configuring `BCryptPasswordEncoder` bean, stateless session management, and CSRF disabled for stateless REST APIs.

### Module 01: User Management
- **Endpoints**:
  - `POST /api/v1/customers/register` — Validates payload, verifies uniqueness of mobile number and email, hashes passwords via BCrypt, records user in `users` with `PENDING_VERIFICATION` status, assigns `CUSTOMER` role in `user_roles`, and returns HTTP 201 Created.
- **Entities**:
  - `User`: Mapped to `users` table.
  - `Role`: Mapped to `roles` table.
  - `UserRole`: Mapped to `user_roles` table with foreign keys to `users` and `roles`.
