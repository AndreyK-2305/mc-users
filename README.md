# Users Microservice — Pragma Power-Up

User management microservice for the Pragma Power-Up
food court backend challenge.

## Technologies

- Java 21
- Spring Boot 3.5.14
- Gradle 8.14.3
- MySQL 8.4
- Spring Data JPA
- MapStruct
- Lombok
- BCrypt
- Swagger / OpenAPI
- JUnit 5, Mockito, MockMvc
- Testcontainers
- JaCoCo
- Docker Compose

## Architecture

The project follows hexagonal architecture:

- Domain: business models, rules and ports.
- Application: DTOs, handlers, mappers and input validation.
- Infrastructure: REST controllers, persistence adapters,
  security adapters and dependency configuration.

## Prerequisites

- JDK 21
- Docker and Docker Compose
- Git

Gradle Wrapper is included in the repository.

## Getting Started

Clone the repository:

```bash
git clone https://github.com/AndreyK-2305/mc-users.git
cd mc-users
```

Create a `.env` file based on `.env.example` and configure
the required database passwords.

Start MySQL:

```bash
docker compose up -d
```

On PowerShell, load the database password:

```powershell
$env:DB_PASSWORD = ((Get-Content .env |
    Where-Object { $_ -match '^DB_PASSWORD=' }) `
    -replace '^DB_PASSWORD=', '')
```

Start the application:

```powershell
.\gradlew.bat bootRun
```

The application automatically initializes the ADMIN,
OWNER, EMPLOYEE and CUSTOMER roles.

## API Documentation

- Swagger UI: http://localhost:8084/swagger-ui/index.html
- OpenAPI: http://localhost:8084/v3/api-docs

## Available Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /users/owners | Create a restaurant owner |
| GET | /users/{id}/role | Retrieve a user's role by ID |

The role lookup endpoint is intended for communication between microservices.
Authentication and authorization for this endpoint are pending.

## Testing

Docker must be running to execute integration tests.

```powershell
.\gradlew.bat clean test jacocoTestReport
```

Reports:

- Tests: build/reports/tests/test/index.html
- Coverage: build/reports/jacoco/test/html/index.html

Integration tests use an isolated MySQL container managed
by Testcontainers.

## Current Implementation Status

- Owner registration.
- Mandatory field validation.
- Minimum age validation.
- Email uniqueness.
- Automatic OWNER role assignment.
- BCrypt password hashing.
- HTTP exception handling.

Administrator-only authorization will be integrated
with the authentication implementation.

The current endpoint is intended for local development
and is not ready for production exposure.