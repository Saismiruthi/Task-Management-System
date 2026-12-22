# Task Management System

A RESTful Task Management API built using Java 17, Spring Boot, Spring Security, Spring Data JPA and MySQL. It supports secure user authentication, task management, idempotent requests, cursor-based pagination and asynchronous email job processing.

## Live Deployment

- **Production API:** https://task-management-system-rt4l.onrender.com
- **Local API through Nginx:** http://localhost:8080
- **Spring Boot backend:** http://localhost:8081

## Features

### Core Task Management
- Create, retrieve, update and delete users.
- Create, retrieve, update and delete tasks.
- Retrieve tasks by user and status.
- MySQL persistence using Spring Data JPA and Hibernate.
- DTO-based request and response handling.
- Input validation and centralized exception handling.
- Task ownership validation and status transition rules.

### Security
- JWT-based authentication.
- RSA RS256 token signing and verification.
- Token expiration and issuer validation.
- Password hashing using Spring Security PasswordEncoder.
- User-specific task access control.

### System Design Features
- Nginx reverse proxy.
- Nginx API rate limiting.
- Idempotency-Key support for duplicate task creation requests.
- Cursor-based task pagination.
- Transactional email job persistence.
- Scheduled background email processing.
- Mock email provider for testing.
- Automatic retry with exponential backoff.
- DEAD status after five failed attempts.
- Admin API for monitoring and manually retrying email jobs.

## Technology Stack

| Category | Technologies |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot |
| Security | Spring Security, JWT, RSA RS256 |
| Backend | Spring Web MVC |
| ORM | Hibernate |
| Persistence | Spring Data JPA |
| Database | MySQL |
| Validation | Jakarta Bean Validation |
| Reverse Proxy | Nginx |
| Background Jobs | Spring Scheduling |
| Testing | JUnit 5, Mockito, Spring Boot Test |
| Test Database | H2 |
| Build Tool | Maven |
| Code Coverage | JaCoCo |
| API Testing | Postman |
| CI/CD | GitHub Actions |
| Deployment | Render |
| Version Control | Git, GitHub |

## Architecture

```text
                 Client / Postman
                        |
                        v
                     Nginx
                   Port 8080
                        |
                        v
                Spring Boot API
                   Port 8081
                        |
             +----------+----------+
             |          |          |
        Controllers  Security   Services
             |        (JWT)        |
             +----------+----------+
                        |
                   Repositories
                        |
                      MySQL
                        |
                   Email Jobs
                        |
                 EmailJobWorker
                        |
                MockEmailProvider
```

### Important Components

- **Controllers:** Handle HTTP requests and responses.
- **Services:** Implement application business logic.
- **Repositories:** Handle database operations.
- **DTOs:** Separate API data from database entities.
- **Mappers:** Convert entities into DTOs and vice versa.
- **JWT Security:** Authenticates users and validates access.
- **Nginx:** Acts as a reverse proxy and applies rate limiting.
- **EmailJobWorker:** Processes pending email jobs in the background.
- **MockEmailProvider:** Simulates external email delivery.

## Transactional Outbox and Background Jobs

When a task is created, the application saves the task and its associated email job within the same database transaction.

The scheduled worker checks for due email jobs every second.

Processing flow:

1. Task and email job are saved.
2. Worker fetches due pending jobs.
3. Mock email provider processes the job.
4. Successful jobs are marked `DONE`.
5. Failed jobs are retried using exponential backoff.
6. Jobs that fail five times are marked `DEAD`.
7. Administrators can manually retry dead jobs.

The current implementation creates an email job when a task is created.

## Authentication

Login endpoint:

```http
POST /api/auth/login
```

Example request:

```json
{
  "email": "user@example.com",
  "password": "your-password"
}
```

Successful authentication returns a JWT token.

Use the token in protected API requests:

```http
Authorization: Bearer <JWT_TOKEN>
```

Tokens use RS256 signing and expire after 15 minutes.

## API Documentation

See [API_DOCUMENTATION.md](API_DOCUMENTATION.md) for complete endpoint details, authentication, request examples, pagination, idempotency, email jobs and error responses.

## Run Locally

### Prerequisites

- JDK 17 or later
- Maven wrapper
- MySQL Server
- Git
- Postman (optional)
- Nginx (for reverse-proxy testing)

### 1. Clone the repository

```bash
git clone https://github.com/Saismiruthi/Task-Management-System.git
cd Task-Management-System
```

### 2. Configure environment variables

Configure database and JWT settings using environment variables:

```text
DB_URL
DB_USERNAME
DB_PASSWORD
JWT_ISSUER
JWT_PRIVATE_KEY
JWT_PUBLIC_KEY
MOCK_FAILURE_RATE
MOCK_DELAY_MS
```

Keep RSA private keys and database credentials outside Git.

### 3. Run Spring Boot

Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

macOS/Linux:

```bash
./mvnw spring-boot:run
```

Spring Boot runs on port `8081` by default.

### 4. Run Nginx

Configure Nginx to forward requests to:

```text
http://127.0.0.1:8081
```

The Nginx-facing API is available on port `8080`.

## Testing

Run all tests:

```powershell
.\mvnw.cmd test
```

Run complete Maven verification:

```powershell
.\mvnw.cmd clean verify
```

JaCoCo HTML report:

```text
target/site/jacoco/index.html
```

Integration tests use H2 as the test database.

## Postman

Import the Postman collection:

```text
postman/Task_Management_API.postman_collection.json
```

Configure the `baseUrl` collection variable:

Production:

```text
https://task-management-system-rt4l.onrender.com
```

Local through Nginx:

```text
http://localhost:8080
```

## CI/CD

GitHub Actions workflow:

```text
.github/workflows/ci.yml
```

The workflow automates the configured build and test checks.

## Documentation

- `README.md` – Project overview and setup.
- `API_DOCUMENTATION.md` – API reference.
- Postman collection – API testing examples.

## License

No license has been specified for this project yet.