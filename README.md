# Task Management REST API

A RESTful task management API built with Java 17, Spring Boot, Spring Data JPA,
MySQL, Spring Security (JWT), and documented with Swagger/OpenAPI.

## Tech Stack
- Java 17, Spring Boot 3.3
- Spring Data JPA + MySQL
- Spring Security with JWT authentication
- springdoc-openapi (Swagger UI)
- JUnit 5 + Mockito for unit tests
- Docker + Docker Compose

## Project Structure
```
src/main/java/com/shanmukha/taskapi/
├── entity/        # JPA entities: User, Task
├── repository/    # Spring Data JPA repositories
├── service/       # Business logic: AuthService, TaskService
├── controller/     # REST controllers: AuthController, TaskController
├── dto/           # Request/response DTOs (never expose entities directly)
├── exception/     # Custom exceptions + @RestControllerAdvice global handler
├── security/      # JWT util, filter, UserDetailsService
└── config/        # SecurityConfig, OpenApiConfig
```

## Running locally (without Docker)

1. Create a MySQL database (or let `createDatabaseIfNotExist=true` handle it):
   ```sql
   CREATE DATABASE taskdb;
   ```
2. Set environment variables (or edit `application.yml` defaults directly):
   ```
   DB_USERNAME=root
   DB_PASSWORD=your_password
   ```
3. Run:
   ```bash
   mvn spring-boot:run
   ```
4. App runs on `http://localhost:8080`
5. Swagger UI: `http://localhost:8080/swagger-ui.html`

## Running with Docker Compose (recommended — one command)

```bash
docker-compose up --build
```
This starts MySQL and the app together. App available at `http://localhost:8080`.

## Running tests
```bash
mvn test
```
Tests use Mockito to mock the repository layer — no real database needed.

## Example usage

**1. Register a user**
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"shanmukha","password":"secret123"}'
```

**2. Login (returns a JWT)**
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"shanmukha","password":"secret123"}'
```

**3. Create a task (use the token from step 2)**
```bash
curl -X POST http://localhost:8080/api/tasks \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <PASTE_TOKEN_HERE>" \
  -d '{"title":"Learn Spring Security","status":"TODO","priority":"HIGH","dueDate":"2026-07-15"}'
```

**4. List tasks (paginated, optionally filtered)**
```bash
curl "http://localhost:8080/api/tasks?status=TODO&page=0&size=10" \
  -H "Authorization: Bearer <PASTE_TOKEN_HERE>"
```

## What to be able to explain in an interview

- **Why DTOs instead of returning entities directly** — decouples the API contract
  from the database schema, and prevents leaking sensitive fields (like password hashes).
- **Why BCrypt for passwords** — one-way hashing with built-in salting; passwords
  are never stored or compared in plain text.
- **Why JWT + STATELESS sessions** — no server-side session storage; each request
  carries its own proof of identity, which scales horizontally without sticky sessions.
- **Why the owner check in `findOwnedTaskOrThrow`** — prevents one user from reading
  or modifying another user's tasks just by guessing an id (an authorization, not just
  authentication, concern).
- **Why `@RestControllerAdvice`** — centralizes exception-to-HTTP-response mapping so
  controllers stay clean and clients always get consistent JSON error shapes.
