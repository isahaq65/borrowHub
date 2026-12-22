# BorrowHub

A loan management system built with Spring Boot, featuring JWT authentication, role-based access control, and PostgreSQL persistence.

---

## Table of Contents

- [Overview](#overview)
- [Tech Stack](#tech-stack)
- [Project Structure](#project-structure)
- [Getting Started](#getting-started)
  - [Prerequisites](#prerequisites)
  - [Run with Docker Compose](#run-with-docker-compose)
  - [Run Locally](#run-locally)
- [Environment Variables](#environment-variables)
- [Authentication](#authentication)
- [API Endpoints](#api-endpoints)
- [Database](#database)
- [User Roles](#user-roles)

---

## Overview

BorrowHub is a backend REST API for managing borrowing and lending operations. It supports multiple user roles — Admin, Field Officer, and Member — with JWT-secured endpoints and automatic database schema management via Flyway.

---

## Tech Stack

| Layer        | Technology                  |
|--------------|-----------------------------|
| Framework    | Spring Boot 4.2.1           |
| Language     | Java 17                     |
| Build Tool   | Maven                       |
| Database     | PostgreSQL 16               |
| Auth         | JWT (jjwt 0.11.5)           |
| Security     | Spring Security             |
| ORM          | Spring Data JPA / Hibernate |
| Migrations   | Flyway                      |
| API Docs     | SpringDoc OpenAPI 3.x       |
| Email        | Spring Mail (Gmail SMTP)    |
| Container    | Docker + Docker Compose     |

---

## Project Structure

```
borrowHub/
├── src/main/java/com/ir12/borrowHub/
│   ├── config/             # Security, JWT filter, CORS, Web config
│   ├── controller/         # REST controllers (in progress)
│   ├── domain/             # JPA entities (AppUser)
│   ├── dto/                # Request/Response DTOs (in progress)
│   ├── enums/              # Enumerations
│   ├── exception/          # Exception handlers
│   ├── repository/         # Spring Data repositories
│   ├── service/            # Business logic layer
│   ├── utils/              # JwtUtil, ApiResponse
│   ├── validation/         # Custom validators (UniqueEmail)
│   └── BorrowHubApplication.java
├── src/main/resources/
│   ├── application.yaml
│   └── db/migration/
│       └── V1__create_tables.sql
├── Dockerfile
├── docker-compose.yml
└── .env
```

---

## Getting Started

### Prerequisites

- Docker & Docker Compose
- Java 17+ and Maven (for local development)

### Run with Docker Compose

1. Clone the repository:

   ```bash
   git clone <repo-url>
   cd borrowHub
   ```

2. Create a `.env` file at the project root (see [Environment Variables](#environment-variables)).

3. Start all services:

   ```bash
   docker compose up --build
   ```

   This starts:
   - **app** — Spring Boot API on `http://localhost:8080`
   - **db** — PostgreSQL 16 on port `5432`
   - **pgadmin** — PgAdmin UI on `http://localhost:5050`

4. The application runs Flyway migrations automatically on startup.

### Run Locally

1. Start a PostgreSQL instance and create a database named `borrowhubdb`.

2. Export environment variables or update `application.yaml`.

3. Build and run:

   ```bash
   mvn clean install -DskipTests
   mvn spring-boot:run
   ```

---

## Environment Variables

Create a `.env` file at the project root:

```env
DB_HOST=localhost
DB_PORT=5432
DB_NAME=borrowhubdb
DB_USER=borrowhub
DB_PASSWORD=your_db_password

JWT_SECRET=your_strong_secret_key
```

> **Important:** Use a strong, random value for `JWT_SECRET` in production. Never commit real secrets to version control.

---

## Authentication

BorrowHub uses stateless JWT authentication.

**Flow:**
1. Client sends credentials to `POST /auth/login`.
2. Server validates credentials and returns a signed JWT.
3. Client includes the token in subsequent requests as a Bearer token:
   ```
   Authorization: Bearer <token>
   ```
4. Tokens expire after **10 hours**.

**Token verification is handled by `JwtAuthFilter`**, which runs on every request, extracts the Bearer token, validates the signature and expiration, and sets the Spring Security context.

---

## API Endpoints

| Path              | Access                        | Description                   |
|-------------------|-------------------------------|-------------------------------|
| `POST /auth/**`   | Public                        | Authentication endpoints      |
| `GET /user/**`    | Authenticated                 | User profile operations       |
| `GET /loans/**`   | Authenticated                 | Loan management               |
| `GET /admin/**`   | `ROLE_ADMIN` only             | Admin operations              |
| `/field-officer/**` | `ROLE_FIELD_OFFICER` only   | Field officer operations      |
| `/member/**`      | `ROLE_MEMBER` only            | Member operations             |

> Swagger UI is available at `http://localhost:8080/swagger-ui.html` once the application is running.

**Standard API Response Format:**

```json
{
  "success": true,
  "message": "Operation successful",
  "data": {},
  "status": "OK"
}
```

---

## Database

**Engine:** PostgreSQL 16  
**Schema Management:** Flyway (migrations in `src/main/resources/db/migration/`)

### `app_user` table

| Column                       | Type           | Notes                          |
|------------------------------|----------------|--------------------------------|
| `id`                         | BIGSERIAL PK   | Auto-increment                 |
| `username`                   | VARCHAR(100)   | Unique, required               |
| `email`                      | VARCHAR(255)   | Unique, required               |
| `password_hash`              | VARCHAR(255)   | BCrypt hashed                  |
| `role`                       | VARCHAR(50)    | Default: `ROLE_MEMBER`         |
| `first_name`                 | VARCHAR(100)   | Optional                       |
| `last_name`                  | VARCHAR(100)   | Optional                       |
| `phone_number`               | VARCHAR(30)    | Optional                       |
| `status`                     | VARCHAR(20)    | ACTIVE / INACTIVE / SUSPENDED  |
| `is_account_non_expired`     | BOOLEAN        | Default: true                  |
| `is_account_non_locked`      | BOOLEAN        | Default: true                  |
| `is_credentials_non_expired` | BOOLEAN        | Default: true                  |
| `failed_login_attempts`      | INTEGER        | Default: 0                     |
| `last_login_at`              | TIMESTAMP      |                                |
| `created_at`                 | TIMESTAMP      | Auto-set on insert             |
| `updated_at`                 | TIMESTAMP      | Auto-set on insert             |

---

## User Roles

| Role                | Description                                        |
|---------------------|----------------------------------------------------|
| `ROLE_ADMIN`        | Full system access; manages users and configuration |
| `ROLE_FIELD_OFFICER`| Manages field-level loan operations                |
| `ROLE_MEMBER`       | End-user; applies for and tracks loans             |
