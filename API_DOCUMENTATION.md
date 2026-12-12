# Task Management API Documentation

## 1. Overview

The Task Management API is a RESTful backend application developed using Java 17 and Spring Boot.

It provides endpoints to manage users and their tasks, with MySQL persistence through Spring Data JPA and Hibernate.

### Base URLs

**Production**

```text
https://task-management-system-rt4l.onrender.com
```

**Local**

```text
http://localhost:8080
```

**Content-Type:** `application/json`

## 2. Data Models

### 2.1 User

| Field | Type | Description |
|---|---|---|
| `id` | Long | Unique user identifier |
| `name` | String | User name |
| `email` | String | User email address |
| `createdAt` | LocalDateTime | Creation timestamp |
| `updatedAt` | LocalDateTime | Last update timestamp |

### 2.2 Task

| Field | Type | Description |
|---|---|---|
| `id` | Long | Unique task identifier |
| `title` | String | Task title |
| `description` | String | Task description |
| `status` | TaskStatus | Current task status |
| `userId` | Long | Assigned user's identifier |
| `dueDate` | LocalDate | Task due date |
| `createdAt` | LocalDateTime | Creation timestamp |
| `updatedAt` | LocalDateTime | Last update timestamp |

### 2.3 TaskStatus

The supported values are:

```text
TODO
IN_PROGRESS
COMPLETED
```

Use the exact enum spelling in JSON request bodies and status URLs.

## 3. User APIs

### 3.1 Create User

**POST** `/api/users`

Creates a new user.

Request body:

```json
{
  "name": "Anand",
  "email": "anand@example.com"
}
```

Successful response: `201 Created`

```json
{
  "id": 1,
  "name": "Anand",
  "email": "anand@example.com",
  "createdAt": "2026-12-12T10:00:00",
  "updatedAt": "2026-12-12T10:00:00"
}
```

Validation:
- Name is required.
- Name must contain 2–50 characters.
- Email is required.
- Email must have a valid format.
- Email must be unique.

### 3.2 Get All Users

**GET** `/api/users`

Returns all users.

Successful response: `200 OK`

```json
[
  {
    "id": 1,
    "name": "Anand",
    "email": "anand@example.com",
    "createdAt": "2026-12-12T10:00:00",
    "updatedAt": "2026-12-12T10:00:00"
  }
]
```

If no users exist, the response is an empty array:

```json
[]
```

### 3.3 Get User by ID

**GET** `/api/users/{id}`

Example:

```text
GET /api/users/1
```

Successful response: `200 OK`

```json
{
  "id": 1,
  "name": "Anand",
  "email": "anand@example.com",
  "createdAt": "2026-12-12T10:00:00",
  "updatedAt": "2026-12-12T10:00:00"
}
```

Returns `404 Not Found` if the user does not exist.

### 3.4 Update User

**PUT** `/api/users/{id}`

Updates an existing user.

Request body:

```json
{
  "name": "Anand Kumar",
  "email": "anand.kumar@example.com"
}
```

Successful response: `200 OK`

```json
{
  "id": 1,
  "name": "Anand Kumar",
  "email": "anand.kumar@example.com",
  "createdAt": "2026-12-12T10:00:00",
  "updatedAt": "2026-12-12T11:00:00"
}
```

The ID is supplied in the URL, not in the request body.

The same validation rules as Create User apply.

### 3.5 Delete User

**DELETE** `/api/users/{id}`

Example:

```text
DELETE /api/users/1
```

Successful response: `204 No Content`

Possible errors:

- `404 Not Found` – User does not exist.
- `409 Conflict` – User still has assigned tasks.

## 4. Task APIs

### 4.1 Create Task

**POST** `/api/tasks`

Creates a task assigned to an existing user.

Request body:

```json
{
  "title": "Prepare API documentation",
  "description": "Write API documentation",
  "status": "TODO",
  "userId": 1,
  "dueDate": "2026-12-20"
}
```

Successful response: `201 Created`

```json
{
  "id": 1,
  "title": "Prepare API documentation",
  "description": "Write API documentation",
  "status": "TODO",
  "userId": 1,
  "dueDate": "2026-12-20",
  "createdAt": "2026-12-12T10:00:00",
  "updatedAt": "2026-12-12T10:00:00"
}
```

Validation:
- Title is required.
- Title cannot exceed 100 characters.
- Status is required.
- User ID is required.
- User ID must refer to an existing user.
- Description is optional.
- Due date is optional.

### 4.2 Get All Tasks

**GET** `/api/tasks`

Returns all tasks.

Successful response: `200 OK`

```json
[
  {
    "id": 1,
    "title": "Prepare API documentation",
    "description": "Write API documentation",
    "status": "TODO",
    "userId": 1,
    "dueDate": "2026-12-20",
    "createdAt": "2026-12-12T10:00:00",
    "updatedAt": "2026-12-12T10:00:00"
  }
]
```

If no tasks exist, the response is an empty array.

### 4.3 Get Task by ID

**GET** `/api/tasks/{id}`

Example:

```text
GET /api/tasks/1
```

Successful response: `200 OK`

Returns the task details.

Returns `404 Not Found` if the task does not exist.

### 4.4 Update Task

**PUT** `/api/tasks/{id}`

Updates an existing task.

Request body:

```json
{
  "title": "Complete API documentation",
  "description": "Review and finish the API documentation",
  "status": "IN_PROGRESS",
  "userId": 1,
  "dueDate": "2026-12-22"
}
```

Successful response: `200 OK`

Returns the updated task details.

The task ID is supplied in the URL. The user ID must refer to an existing user.

The task status policy validates permitted status transitions.

### 4.5 Delete Task

**DELETE** `/api/tasks/{id}`

Example:

```text
DELETE /api/tasks/1
```

Successful response: `204 No Content`

Returns `404 Not Found` if the task does not exist.

### 4.6 Get Tasks by User ID

**GET** `/api/tasks/user/{userId}`

Example:

```text
GET /api/tasks/user/1
```

Returns tasks assigned to the specified user.

Successful response: `200 OK`

```json
[
  {
    "id": 1,
    "title": "Complete API documentation",
    "description": "Review the documentation",
    "status": "IN_PROGRESS",
    "userId": 1,
    "dueDate": "2026-12-22",
    "createdAt": "2026-12-12T10:00:00",
    "updatedAt": "2026-12-12T11:00:00"
  }
]
```

If the user exists but has no tasks, the response is an empty array.

Returns `404 Not Found` if the user does not exist.

### 4.7 Get Tasks by Status

**GET** `/api/tasks/status/{status}`

Example:

```text
GET /api/tasks/status/IN_PROGRESS
```

Returns tasks matching the specified status.

Successful response: `200 OK`

```json
[
  {
    "id": 1,
    "title": "Complete API documentation",
    "description": "Review the documentation",
    "status": "IN_PROGRESS",
    "userId": 1,
    "dueDate": "2026-12-22",
    "createdAt": "2026-12-12T10:00:00",
    "updatedAt": "2026-12-12T11:00:00"
  }
]
```

Supported status values:

- `TODO`
- `IN_PROGRESS`
- `COMPLETED`

## 5. HTTP Status Codes

| Status | Meaning |
|---|---|
| `200 OK` | Request completed successfully |
| `201 Created` | Resource created successfully |
| `204 No Content` | Resource deleted successfully |
| `400 Bad Request` | Request validation failed |
| `404 Not Found` | Requested resource does not exist |
| `409 Conflict` | Request conflicts with existing data or business rules |

## 6. Error Handling

The application uses centralized exception handling through `@RestControllerAdvice`.

### 6.1 Resource Not Found – 404

Example:

```json
{
  "error": "Not found",
  "message": "Task not found with ID: 999"
}
```

### 6.2 Validation Failure – 400

Example:

```json
{
  "name": "Name is required",
  "email": "Enter a valid email address"
}
```

The returned fields depend on the validation errors.

### 6.3 Conflict – 409

A conflict may occur when:
- Attempting to delete a user who still has tasks.
- Attempting to create a user with an email address that already exists.
- A task status transition violates the application's business rules.

The exact error message depends on the exception raised.

## 7. Database and Persistence

The application uses:

- MySQL as the production relational database.
- Spring Data JPA for repository operations.
- Hibernate as the ORM implementation.
- Entity relationships to associate tasks with users.

The `User` and `Task` entities are persisted in the database. Data is not limited to in-memory collections.

Integration tests use H2 as a test database.

## 8. Recommended Testing Order

1. Create a user using `POST /api/users`.
2. Copy the returned user ID.
3. Create a task using `POST /api/tasks`.
4. Pass the user ID in the task request.
5. Retrieve all users and tasks.
6. Retrieve individual users and tasks by ID.
7. Retrieve tasks by user ID.
8. Retrieve tasks by status.
9. Update users and tasks.
10. Delete the task.
11. Delete the user.

Also test invalid request bodies, duplicate email addresses, unknown IDs, and business-rule conflicts.

## 9. Postman Collection

Import:

```text
postman/Task_Management_API.postman_collection.json
```

Configure the collection variable `baseUrl`.

Production:

```text
https://task-management-system-rt4l.onrender.com
```

Local:

```text
http://localhost:8080
```

Use the IDs returned by your actual POST requests rather than relying on illustrative IDs in examples.

## 10. Testing Commands

Run tests:

```powershell
.\mvnw.cmd test
```

Run complete verification:

```powershell
.\mvnw.cmd clean verify
```

JaCoCo HTML report:

```text
target/site/jacoco/index.html
```

## 11. Deployment

The backend is deployed on Render.

Production base URL:

```text
https://task-management-system-rt4l.onrender.com
```

All production API endpoints use this base URL followed by their respective paths.

For example:

```text
https://task-management-system-rt4l.onrender.com/api/users
```

```text
https://task-management-system-rt4l.onrender.com/api/tasks
```

