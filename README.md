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
| `INTERNAL_SERVICE_TOKEN` | Shared credential for the trusted employee workflow. An empty or missing value disables the two internal employee operations. |

```powershell
Get-Content -LiteralPath .env | ForEach-Object {
    if ($_ -match '^(DB_PASSWORD|DB_URL|DB_USERNAME|JWT_PRIVATE_KEY|JWT_PUBLIC_KEY|ADMIN_BOOTSTRAP_ENABLED|ADMIN_EMAIL|ADMIN_PASSWORD|INTERNAL_SERVICE_TOKEN)=(.*)$') {
        Set-Item -Path "Env:$($Matches[1])" -Value $Matches[2]
    }
}
.\gradlew.bat bootRun
```

The application automatically initializes the ADMIN,
OWNER, EMPLOYEE and CUSTOMER roles.

### Database migration

Flyway creates the schema on a fresh database. Hibernate validates the schema
on startup. For an existing HU 05 database, back up the schema and data and
confirm that `DB_URL` points to the expected Users database. For its first
startup with this version, set `SPRING_FLYWAY_BASELINE_ON_MIGRATE=true` in the
application environment. Flyway will mark the existing schema as version 1
and apply migrations 2 and 3. Remove the baseline setting after that startup.

Migration 2 makes `users.birth_date` nullable and adds
`users.enabled BOOLEAN NOT NULL DEFAULT TRUE`. MySQL assigns `true` to every
existing row as part of the ALTER. Existing IDs, roles, birth dates and
password hashes are retained. New OWNER accounts and the initial ADMIN are
enabled. The employee workflow explicitly writes `enabled=false`.

Migration 3 creates `employee_creation_operations`. The UUID is the primary
key and `employee_id` is unique. The owner and employee IDs reference
`users.id`. The table stores the restaurant ID alongside those identifiers.
The existing unique email constraint continues to apply to all users.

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
| `POST /users/customers` | Public | Public | Public |
| `POST /users/owners` | 401 | Create a restaurant owner | 403 |
| `GET /users/{id}/role` | 401 | Retrieve a user's role by ID | 403 |
| `POST /internal/employees` | 401 | 403 | OWNER with the internal credential can create or replay |
| `POST /internal/employees/{employeeId}/activate` | 401 | 403 | OWNER with the internal credential can activate |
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

### Public customer registration

Send JSON to `POST /users/customers` with `Content-Type: application/json`.
Registration is public and needs no Bearer token or internal credential.

```json
{
  "name": "Daniel",
  "lastName": "Rodriguez",
  "documentNumber": "1092000000",
  "phoneNumber": "+573000000000",
  "email": "customer@example.com",
  "roleId": 4,
  "password": "<customer-password>"
}
```

All seven fields are required. Names, document number and email can contain at
most 255 characters. The document number contains digits only. The phone
number contains digits with an optional leading `+` and has a maximum length
of 13 characters. The email must be valid and the password can contain at most
72 UTF-8 bytes. Send `roleId` as a positive JSON integer that identifies the
`CUSTOMER` role in this database. The example ID is illustrative.

The server assigns the role, generates the account ID and enables the account.
Birth date and age are outside the registration requirements. The server
ignores `id`, `role`, `birthDate` and `enabled` supplied in the request.

| HTTP status | Meaning |
|-------------|---------|
| 201 | Customer created. The response body is empty. |
| 400 | Invalid or missing request data, or a role ID that does not identify CUSTOMER. |
| 409 | The email is already registered. |

After registration, submit the same `email` and `password` as JSON to
`POST /auth/login`. A successful login returns a Bearer JWT with role
`CUSTOMER`. The protected ADMIN and OWNER endpoints keep their role requirements.

### Internal employee contract for Plazoleta

Send JSON with `Content-Type: application/json` and all three headers on both
requests.

| Header | Value |
|--------|-------|
| `Authorization` | `Bearer <owner-jwt>` with role `OWNER` |
| `X-Service-Token` | The configured `INTERNAL_SERVICE_TOKEN` |
| `Idempotency-Key` | UUID in standard hyphenated form. Reuse it for retries and activation. |

Plazoleta verifies restaurant ownership before calling these endpoints.
Users binds the operation to the subject of the authenticated JWT.
Sending `ownerId` in either request body returns HTTP 400.

`POST /internal/employees` requires every field shown below. Both IDs must
be positive. Resolve the current ID of the `EMPLOYEE` role instead of hardcoding
the illustrative value. Employee accounts do not have a required birth date
or minimum age.

```json
{
  "restaurantId": 1,
  "name": "Carlos",
  "lastName": "Perez",
  "documentNumber": "1092000000",
  "phoneNumber": "+573000000000",
  "email": "employee@example.com",
  "roleId": 3,
  "password": "<employee-password>"
}
```

HTTP 201 means a new disabled account was created. HTTP 200 means the same
operation already created the employee. Both responses contain only
`{"employeeId":10}`. Matching retries must carry the same owner, restaurant
and employee data. Users compares the password with BCrypt against the
stored hash. The account and operation commit together. After a unique-key
collision, Users rolls back the losing transaction before looking up the
winning operation.

After persisting the restaurant association, send
`POST /internal/employees/10/activate` with the original headers and
`{"restaurantId":1}`. The employee ID, owner, restaurant and operation UUID
must all match. HTTP 204 has an empty body and also applies to a matching
activation retry. Login returns the generic credentials error until activation.

| HTTP status | Meaning |
|-------------|---------|
| 400 | Invalid or missing request data or UUID, an `ownerId` supplied in the body, or a `roleId` that does not identify EMPLOYEE |
| 401 | Missing or invalid Bearer JWT |
| 403 | Authenticated caller lacks OWNER or the internal credential is missing, invalid or unconfigured |
| 404 | Activation has no operation for the supplied UUID |
| 409 | The email belongs to an account from another operation, the creation UUID was reused with different data, or the activation identifiers do not match |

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
- Public customer registration and login.
- Mandatory field validation.
- Minimum age validation.
- Email uniqueness.
- Automatic OWNER role assignment.
- BCrypt password hashing.
- JWT login with RS256 and ADMIN-only authorization for owner creation and role lookup.

Access tokens are issued for 30 minutes. Refresh tokens and immediate token
revocation are unavailable. An issued token can remain valid until expiration
even after the user's role or password changes.

## Internal customer contact lookup

`GET /internal/customers/{customerId}/contact`

This endpoint allows trusted internal services to retrieve the registered phone number of an enabled customer.

Authentication requires the `X-Service-Token` header, configured through the `INTERNAL_CUSTOMER_CONTACT_TOKEN` environment variable. This credential is independent of the employee-management service token. A user JWT is neither required nor sufficient for access.

Response example:

```json
{
    "customerId": 7,
    "phoneNumber": "+573001234567"
}
```

| Status | Description |
| --- | --- |
| 200 | Customer contact retrieved successfully. |
| 400 | Invalid customer identifier. |
| 401 | Missing or invalid service credential. |
| 404 | Customer does not exist, is disabled, or has a different role. |

The phone number is returned exactly as registered. International phone number normalization is delegated to the Messaging microservice.

The endpoint uses a dedicated stateless security filter chain and returns `Cache-Control: no-store`. Only the required contact information is retrieved from the database.

The existing JWT authentication and employee-management authorization remain unchanged.

The service credential must be configured through environment variables and must never be committed to source control.