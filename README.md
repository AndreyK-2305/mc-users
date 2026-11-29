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
- OpenSSL to generate a local RSA key pair

Gradle Wrapper is included in the repository.

## Getting Started

Clone the repository:

```bash
git clone https://github.com/AndreyK-2305/mc-users.git
cd mc-users
```

Copy `.env.example` to `.env` and set the database passwords. Docker Compose
reads this file when it starts MySQL.

Start MySQL with Docker Compose.

```bash
docker compose up -d
```

Generate a local RS256 key pair from the project root. The private key uses
PKCS#8 PEM and the public key uses X.509 SubjectPublicKeyInfo PEM. The
`.keys/` directory is ignored by Git. Restrict private-key access to the
account that runs the service.

```powershell
New-Item -ItemType Directory -Path .keys -Force | Out-Null
openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:2048 -out .keys/private.pem
openssl pkey -in .keys/private.pem -pubout -out .keys/public.pem
```

Set the Spring Boot settings in `.env` and load them into the current PowerShell
session before starting Gradle.

| Variable | Usage |
|----------|-------|
| `DB_PASSWORD` | MySQL application user password for Spring Boot and Docker Compose |
| `DB_ROOT_PASSWORD` | MySQL root password for Docker Compose |
| `DB_URL` | Local default is `jdbc:mysql://localhost:3306/users_db` |
| `DB_USERNAME` | Local default is `users_app` |
| `JWT_PRIVATE_KEY` | Signing key resource, defaults to `file:./.keys/private.pem` |
| `JWT_PUBLIC_KEY` | Verification key resource, defaults to `file:./.keys/public.pem` |
| `ADMIN_BOOTSTRAP_ENABLED` | Enables the initial administrator, defaults to `false` |
| `ADMIN_EMAIL` | Email address of the initial administrator |
| `ADMIN_PASSWORD` | Initial administrator password, at least 12 characters and at most 72 UTF-8 bytes |

```powershell
Get-Content -LiteralPath .env | ForEach-Object {
    if ($_ -match '^(DB_PASSWORD|DB_URL|DB_USERNAME|JWT_PRIVATE_KEY|JWT_PUBLIC_KEY|ADMIN_BOOTSTRAP_ENABLED|ADMIN_EMAIL|ADMIN_PASSWORD)=(.*)$') {
        Set-Item -Path "Env:$($Matches[1])" -Value $Matches[2]
    }
}
.\gradlew.bat bootRun
```

The application automatically initializes the ADMIN,
OWNER, EMPLOYEE and CUSTOMER roles.

### Initial administrator

For the first startup, set `ADMIN_BOOTSTRAP_ENABLED=true` and provide
`ADMIN_EMAIL` and `ADMIN_PASSWORD`. The initializer stores the password as a
BCrypt hash. On a subsequent startup, an existing ADMIN with the same email
is kept as-is. An account with the same email and any other role causes
startup to fail. After creating the account, set `ADMIN_BOOTSTRAP_ENABLED=false`
and remove the bootstrap password from the deployment configuration.

## API Documentation

- Swagger UI: http://localhost:8084/swagger-ui/index.html
- OpenAPI: http://localhost:8084/v3/api-docs

## Available Endpoints

| Method and endpoint | Anonymous | ADMIN | OWNER, EMPLOYEE, CUSTOMER |
|---------------------|-----------|-------|---------------------------|
| `POST /auth/login` | Public | Public | Public |
| `POST /users/owners` | 401 | Create a restaurant owner | 403 |
| `GET /users/{id}/role` | 401 | Retrieve a user's role by ID | 403 |
| Swagger UI and OpenAPI | Public | Public | Public |

Role lookup is intended for communication between microservices and currently
requires an ADMIN token.

### Login and authorization

Send a JSON body with `email` and `password` to `POST /auth/login`.
Successful login returns HTTP 200 with `token` and `tokenType` (`Bearer`).
Send that token in the `Authorization: Bearer <token>` header or enter it in
Swagger UI using **Authorize**.

```powershell
$credential = Get-Credential -UserName 'admin@example.test' -Message 'Users service login'
$body = @{
    email = $credential.UserName
    password = $credential.GetNetworkCredential().Password
} | ConvertTo-Json

$login = Invoke-RestMethod 'http://localhost:8084/auth/login' -Method Post `
    -ContentType 'application/json' -Body $body
$headers = @{ Authorization = "Bearer $($login.token)" }
Invoke-RestMethod 'http://localhost:8084/users/1/role' -Headers $headers
```

Use the configured administrator email and substitute the ID of an existing user.
Invalid login input returns HTTP 400. An unknown email and an incorrect password
both return HTTP 401 with `{"message":"Invalid email or password"}`.
Protected endpoints return HTTP 401 for a missing or invalid token and HTTP 403
when a valid token belongs to a user without the ADMIN role.

## Testing

Docker must be running to execute integration tests.

```powershell
.\gradlew.bat clean test jacocoTestReport
```

Reports:

- Tests: build/reports/tests/test/index.html
- Coverage HTML: build/reports/jacoco/test/html/index.html
- Coverage XML: build/reports/jacoco/test/jacocoTestReport.xml

Integration tests use MySQL 8.4 in an isolated Testcontainers container. The
tests generate their own RSA keys and bootstrap credentials.

## Current Implementation Status

- Owner registration.
- Mandatory field validation.
- Minimum age validation.
- Email uniqueness.
- Automatic OWNER role assignment.
- BCrypt password hashing.
- JWT login with RS256 and ADMIN-only authorization for owner creation and role lookup.

Access tokens are issued for 30 minutes. Refresh tokens and immediate token
revocation are unavailable. An issued token can remain valid until expiration
even after the user's role or password changes.
