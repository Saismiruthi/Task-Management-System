# Task Management API Documentation

## 1. Overview

The Task Management API is a RESTful backend application developed using Java 17 and Spring Boot.

It provides user and task management, JWT authentication, cursor pagination, idempotent task creation and background email job processing.

### Base URLs

| Environment | URL |
|---|---|
| Production | `https://task-management-system-rt4l.onrender.com` |
| Local through Nginx | `http://localhost:8080` |
| Local Spring Boot | `http://localhost:8081` |

Content type: `application/json`

## 2. Authentication

### 2.1 Login

**POST** `/api/auth/login`

Authenticates a user using their email and password.

Request:

```json
{
  "email": "user@example.com",
  "password": "your-password"
}
```

Successful response: `200 OK`

```json
{
  "token": "<JWT_TOKEN>"
}
```

Invalid credentials return `401 Unauthorized`.

### 2.2 JWT Details

- Algorithm: RS256.
- Issuer: Configured using `security.jwt.issuer`.
- Subject: Authenticated user's ID.
- Expiration: 15 minutes.
- Signing: RSA private key.
- Verification: RSA public key.

Protected requests must include:

```http
Authorization: Bearer <JWT_TOKEN>
```

The application validates the token signature, issuer and expiration.

## 3. User APIs

The following endpoints are provided by the user controller.

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/users` | Create a user |
| GET | `/api/users` | Retrieve users |
| GET | `/api/users/{id}` | Retrieve a user |
| PUT | `/api/users/{id}` | Update a user |
| DELETE | `/api/users/{id}` | Delete a user |

User creation and update requests use the application's user DTO validation rules.

Email addresses must be unique.

A user cannot be deleted while tasks are assigned to that user.

## 4. Task APIs

All task endpoints require JWT authentication.

### 4.1 Create Task

**POST** `/api/tasks`

Creates a task for the authenticated user.

Request:

```json
{
  "title": "Prepare API documentation",
  "description": "Write API documentation",
  "status": "TODO",
  "userId": 4,
  "dueDate": "2026-12-30"
}
```

Optional header:

```http
Idempotency-Key: b0dd8e3d-54c7-4de2-84ea-81f6dabf2b00
```

Successful response: `201 Created`.

The authenticated user must own the assigned user ID.

The optional idempotency key must be a valid UUID.

Repeated requests using the same key and same request data return the original task result instead of creating another task.

Reusing the same key with different request data results in an idempotency conflict.

### 4.2 Get Tasks

**GET** `/api/tasks`

Returns a cursor-paginated list of tasks belonging to the authenticated user.

Query parameters:

| Parameter | Description |
|---|---|
| `limit` | Maximum number of tasks returned |
| `after` | Cursor containing the previous page's last task ID |
| `status` | Optional task status filter |

Example:

```http
GET /api/tasks?limit=2
```

Example response:

```json
{
  "items": [
    {
      "id": 9,
      "title": "Prepare documentation",
      "status": "TODO"
    },
    {
      "id": 8,
      "title": "Review API",
      "status": "IN_PROGRESS"
    }
  ],
  "nextCursor": "8"
}
```

The exact task response fields are determined by `TaskResponseDTO`.

To retrieve the next page:

```http
GET /api/tasks?limit=2&after=8
```

If there are no more records, `nextCursor` is `null`.

The service limits page size to a maximum of 100.

### 4.3 Get Task by ID

**GET** `/api/tasks/{id}`

Returns the requested task if it belongs to the authenticated user.

### 4.4 Update Task

**PUT** `/api/tasks/{id}`

Updates an existing task.

Request:

```json
{
  "title": "Complete API documentation",
  "description": "Review and finish documentation",
  "status": "IN_PROGRESS",
  "userId": 4,
  "dueDate": "2026-12-30"
}
```

The task owner is checked before updating.

Task status transitions are validated using the task status policy.

### 4.5 Delete Task

**DELETE** `/api/tasks/{id}`

Deletes a task belonging to the authenticated user.

Successful response: `204 No Content`.

### 4.6 Get Tasks by User

**GET** `/api/tasks/user/{userId}`

Returns tasks belonging to the authenticated user.

A user cannot retrieve another user's tasks.

### 4.7 Get Tasks by Status

**GET** `/api/tasks/status/{status}`

Supported values:

```text
TODO
IN_PROGRESS
COMPLETED
```

Returns tasks belonging to the authenticated user that match the specified status.

### 4.8 Native Search

**GET** `/api/tasks/search/native`

Query parameters:

| Parameter | Description |
|---|---|
| `status` | Optional task status |
| `userId` | Optional user ID; must match the authenticated user |

Example:

```http
GET /api/tasks/search/native?status=TODO
```

## 5. Idempotency

Idempotency prevents duplicate task creation when clients retry the same POST request.

Header:

```http
Idempotency-Key: <UUID>
```

Behavior:

1. Client sends a task creation request with an idempotency key.
2. Application calculates a request hash.
3. Application checks whether the key already exists.
4. If the key and request match, the previous task response is returned.
5. If the key is reused with different data, an idempotency conflict is returned.
6. New keys create new tasks and store their idempotency records.

Idempotency records have a 24-hour expiration.

## 6. Mock Email Provider

### Send Mock Email

**POST** `/mock/email`

Request header:

```http
Idempotency-Key: email-review-001
```

Request body:

```json
{
  "to": "review@example.com",
  "subject": "System Design Review"
}
```

Successful response: `200 OK`

```json
{
  "status": "sent"
}
```

The mock provider simulates email delivery and prevents duplicate sends using the idempotency key.

It does not deliver actual emails.

### Failure and Delay Configuration

| Property | Purpose |
|---|---|
| `mock.failure-rate` | Controls simulated email failure probability |
| `mock.delay-ms` | Adds simulated processing delay |

Example:

```properties
mock.failure-rate=0.0
mock.delay-ms=0
```

A failure rate of `1.0` simulates failure on every send attempt.

## 7. Email Jobs and Outbox

When a task is created, the task and its corresponding email job are saved inside the same database transaction.

The email job stores information including:

- Job ID
- Associated task
- Recipient
- Status
- Attempt count
- Next attempt time

### Job Status Values

| Status | Description |
|---|---|
| `PENDING` | Waiting to be processed |
| `DONE` | Successfully processed |
| `DEAD` | Maximum retry attempts reached |

### Background Worker

The scheduled `EmailJobWorker` executes every second.

It fetches due jobs and sends them using the mock email provider.

Successful jobs are marked `DONE`.

Failed jobs have their attempt count incremented and their next execution time updated.

### Retry Strategy

The worker uses exponential backoff.

| Failed attempt | Retry delay |
|---|---:|
| 1 | 2 seconds |
| 2 | 4 seconds |
| 3 | 8 seconds |
| 4 | 16 seconds |
| 5 | Marked DEAD |

After five failed attempts, the job is moved to `DEAD`.

## 8. Admin Job APIs

### 8.1 List Jobs

**GET** `/api/admin/jobs`

Returns jobs with the requested status.

The default status is `PENDING`.

Example:

```http
GET /api/admin/jobs?status=DONE
```

Supported statuses:

```text
PENDING
DONE
DEAD
```

Example response:

```json
[
  {
    "id": 8,
    "taskId": 10,
    "recipient": "user@example.com",
    "status": "DONE",
    "attempts": 0,
    "nextAttemptAt": "2026-12-22T23:05:17"
  }
]
```

### 8.2 Manually Retry a Job

**POST** `/api/admin/jobs/{id}/retry`

Example:

```http
POST /api/admin/jobs/8/retry
```

Successful response: `202 Accepted`.

The controller resets the job:

- Status becomes `PENDING`.
- Attempts become `0`.
- Next attempt time becomes the current time.

The background worker can then process the job again.

A nonexistent job returns `404 Not Found`.

Note: The controller's access restrictions should be configured appropriately before exposing admin endpoints publicly.

## 9. Nginx Configuration

Nginx acts as the reverse proxy in front of Spring Boot.

| Component | Port |
|---|---:|
| Nginx | 8080 |
| Spring Boot | 8081 |

Nginx forwards API requests to the Spring Boot application.

The API configuration includes request rate limiting.

The configured rate is:

```nginx
rate=5r/s
```

Excess requests receive:

```http
429 Too Many Requests
```

## 10. HTTP Status Codes

| Status | Meaning |
|---|---|
| `200 OK` | Request completed successfully |
| `201 Created` | Resource created |
| `202 Accepted` | Retry request accepted |
| `204 No Content` | Resource deleted |
| `400 Bad Request` | Invalid request or validation failure |
| `401 Unauthorized` | Missing or invalid authentication |
| `403 Forbidden` | Access denied |
| `404 Not Found` | Resource does not exist |
| `409 Conflict` | Idempotency or business-rule conflict |
| `429 Too Many Requests` | Rate limit exceeded |

## 11. Error Handling

The application uses centralized exception handling through `@RestControllerAdvice`.

Common errors include:

- Invalid request fields.
- Missing resources.
- Duplicate user email.
- Invalid task status transitions.
- Access to another user's tasks.
- Idempotency key conflicts.
- Authentication failures.

Exact error response bodies depend on the exception handler.

## 12. Database Design

Main entities:

- `User`
- `Task`
- `TaskIdempotency`
- `EmailJob`

A user can have multiple tasks. Each task belongs to one user.

The task and email job are persisted in MySQL.

Spring Data JPA and Hibernate handle persistence.

## 13. Testing

Run tests:

```powershell
.\mvnw.cmd test
```

Run complete verification:

```powershell
.\mvnw.cmd clean verify
```

JaCoCo report:

```text
target/site/jacoco/index.html
```

The test suite uses JUnit 5, Mockito, Spring Boot Test and H2.

## 14. Postman Collection

Import:

```text
postman/Task_Management_API.postman_collection.json
```

Configure the `baseUrl` variable.

Local:

```text
http://localhost:8080
```

Production:

```text
https://task-management-system-rt4l.onrender.com
```

Authenticate using `/api/auth/login` and use the returned JWT for protected requests.

## 15. Deployment

The backend is deployed on Render.

Production base URL:

```text
https://task-management-system-rt4l.onrender.com
```

## 16. Security Notes

- Never commit RSA private keys.
- Never commit real database credentials.
- Keep JWT tokens private.
- Configure admin endpoint authorization before public deployment.
- Use environment variables for sensitive configuration.