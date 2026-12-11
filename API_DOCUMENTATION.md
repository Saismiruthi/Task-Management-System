# Task Management API Documentation

## 1. Overview

The Task Management API is a RESTful backend application developed using Java 17 and Spring Boot 4.2.0. It allows clients to manage users and tasks through REST endpoints.

**Base URL:** `http://localhost:8080`

**Content Type:** `application/json`

**Database:** MySQL

**Persistence:** Spring Data JPA and Hibernate

The application uses MySQL for persistent data storage. User and Task entities are mapped using JPA, and Hibernate manages database operations.

H2 in-memory database is used separately for integration testing.

## 2. Data Models

### 2.1 User

| Field | Type | Description |
|---|---|---|
| `id` | Long | Server-generated user identifier |
| `name` | String | User's name |
| `email` | String | User's unique email address |
| `createdAt` | LocalDateTime | Record creation timestamp |
| `updatedAt` | LocalDateTime | Last update timestamp |

### 2.2 Task

| Field | Type | Description |
|---|---|---|
| `id` | Long | Server-generated task identifier |
| `title` | String | Task title |
| `description` | String | Task description; optional |
| `status` | TaskStatus | Current task status |
| `userId` | Long | ID of the user assigned to the task |
| `dueDate` | LocalDate | Task due date |
| `createdAt` | LocalDateTime | Record creation timestamp |
| `updatedAt` | LocalDateTime | Last update timestamp |

### 2.3 TaskStatus Values

The application supports the following predefined task statuses:

- `TODO`
- `IN_PROGRESS`
- `COMPLETED`

### 2.4 Entity Relationship

- One user can have multiple tasks.
- Each task belongs to one user.
- The relationship is maintained using a foreign key in the tasks table.
- JPA manages the relationship between the User and Task entities.

## 3. User APIs

### 3.1 Create User

**POST** `/api/users`

Creates a new user.

**Request Body:**

```json
{
  "name": "Anand",
  "email": "anand@example.com"
}
```

**Successful Response: 201 Created**

```json
{
  "id": 1,
  "name": "Anand",
  "email": "anand@example.com",
  "createdAt": "2026-12-11T10:30:00",
  "updatedAt": "2026-12-11T10:30:00"
}
```

**Validation:**

- `name` is required.
- `name` must be between 2 and 50 characters.
- `email` is required.
- `email` must have a valid email format.
- Email addresses must be unique.

### 3.2 Get All Users

**GET** `/api/users`

Returns all registered users.

**Successful Response: 200 OK**

```json
[
  {
    "id": 1,
    "name": "Anand",
    "email": "anand@example.com",
    "createdAt": "2026-12-11T10:30:00",
    "updatedAt": "2026-12-11T10:30:00"
  }
]
```

If there are no users, the response is an empty array:

```json
[]
```

### 3.3 Get User by ID

**GET** `/api/users/{id}`

Example: `GET /api/users/1`

Retrieves a user using the specified ID.

**Successful Response: 200 OK**

```json
{
  "id": 1,
  "name": "Anand",
  "email": "anand@example.com",
  "createdAt": "2026-12-11T10:30:00",
  "updatedAt": "2026-12-11T10:30:00"
}
```

If the user does not exist, the API returns `404 Not Found`.

### 3.4 Update User

**PUT** `/api/users/{id}`

Updates the editable fields of an existing user.

Example: `PUT /api/users/1`

**Request Body:**

```json
{
  "name": "Anand Kumar",
  "email": "anand.kumar@example.com"
}
```

**Successful Response: 200 OK**

```json
{
  "id": 1,
  "name": "Anand Kumar",
  "email": "anand.kumar@example.com",
  "createdAt": "2026-12-11T10:30:00",
  "updatedAt": "2026-12-11T11:00:00"
}
```

The ID is supplied in the URL and is not included in the request DTO.

Validation rules are the same as Create User. The email must also satisfy the application's uniqueness constraint.

### 3.5 Delete User

**DELETE** `/api/users/{id}`

Example: `DELETE /api/users/1`

Deletes the specified user.

**Successful Response: 204 No Content**

The response has an empty body.

**Possible Errors:**

- `404 Not Found` if the user does not exist.
- `409 Conflict` if one or more tasks are assigned to the user.

Example conflict response:

```json
{
  "error": "Conflict",
  "message": "Cannot delete user with ID: 1 because tasks are assigned to this user"
}
```

## 4. Task APIs

### 4.1 Create Task

**POST** `/api/tasks`

Creates a new task assigned to an existing user.

**Request Body:**

```json
{
  "title": "Prepare API documentation",
  "description": "Write README and endpoint documentation",
  "status": "TODO",
  "userId": 1,
  "dueDate": "2026-12-15"
}
```

**Successful Response: 201 Created**

```json
{
  "id": 1,
  "title": "Prepare API documentation",
  "description": "Write README and endpoint documentation",
  "status": "TODO",
  "userId": 1,
  "dueDate": "2026-12-15",
  "createdAt": "2026-12-11T10:30:00",
  "updatedAt": "2026-12-11T10:30:00"
}
```

**Validation:**

- `title` is required.
- `title` cannot exceed 100 characters.
- `status` is required and must be a valid TaskStatus value.
- `userId` is required and must identify an existing user.
- `description` is optional.
- `dueDate` represents the task's due date and uses the `yyyy-MM-dd` format.

If the specified user does not exist, the API returns `404 Not Found`.

### 4.2 Get All Tasks

**GET** `/api/tasks`

Returns all tasks stored in the database.

**Successful Response: 200 OK**

```json
[
  {
    "id": 1,
    "title": "Prepare API documentation",
    "description": "Write README and endpoint documentation",
    "status": "TODO",
    "userId": 1,
    "dueDate": "2026-12-15",
    "createdAt": "2026-12-11T10:30:00",
    "updatedAt": "2026-12-11T10:30:00"
  }
]
```

If there are no tasks, the response is an empty array:

```json
[]
```

### 4.3 Get Task by ID

**GET** `/api/tasks/{id}`

Example: `GET /api/tasks/1`

Retrieves a task using its ID.

**Successful Response: 200 OK**

```json
{
  "id": 1,
  "title": "Prepare API documentation",
  "description": "Write README and endpoint documentation",
  "status": "TODO",
  "userId": 1,
  "dueDate": "2026-12-15",
  "createdAt": "2026-12-11T10:30:00",
  "updatedAt": "2026-12-11T10:30:00"
}
```

If the task does not exist, the API returns `404 Not Found`.

### 4.4 Update Task

**PUT** `/api/tasks/{id}`

Updates the task fields for the specified task ID.

Example: `PUT /api/tasks/1`

**Request Body:**

```json
{
  "title": "Complete API documentation",
  "description": "Finish and review endpoint documentation",
  "status": "IN_PROGRESS",
  "userId": 1,
  "dueDate": "2026-12-18"
}
```

**Successful Response: 200 OK**

```json
{
  "id": 1,
  "title": "Complete API documentation",
  "description": "Finish and review endpoint documentation",
  "status": "IN_PROGRESS",
  "userId": 1,
  "dueDate": "2026-12-18",
  "createdAt": "2026-12-11T10:30:00",
  "updatedAt": "2026-12-11T11:00:00"
}
```

The task ID is supplied in the URL.

The `userId` must identify an existing user.

### 4.5 Delete Task

**DELETE** `/api/tasks/{id}`

Example: `DELETE /api/tasks/1`

Deletes the specified task.

**Successful Response: 204 No Content**

The response has an empty body.

If the task does not exist, the API returns `404 Not Found`.

### 4.6 Get Tasks by User ID

**GET** `/api/tasks/user/{userId}`

Example: `GET /api/tasks/user/1`

Returns all tasks assigned to the specified user.

**Successful Response: 200 OK**

```json
[
  {
    "id": 1,
    "title": "Complete API documentation",
    "description": "Finish and review endpoint documentation",
    "status": "IN_PROGRESS",
    "userId": 1,
    "dueDate": "2026-12-18",
    "createdAt": "2026-12-11T10:30:00",
    "updatedAt": "2026-12-11T11:00:00"
  }
]
```

If the user does not exist, the API returns `404 Not Found`.

If the user exists but has no tasks, the response is an empty array.

### 4.7 Get Tasks by Status

**GET** `/api/tasks/status/{status}`

Examples:

- `GET /api/tasks/status/TODO`
- `GET /api/tasks/status/IN_PROGRESS`
- `GET /api/tasks/status/COMPLETED`

Returns all tasks matching the specified status.

**Successful Response: 200 OK**

```json
[
  {
    "id": 1,
    "title": "Complete API documentation",
    "description": "Finish and review endpoint documentation",
    "status": "IN_PROGRESS",
    "userId": 1,
    "dueDate": "2026-12-18",
    "createdAt": "2026-12-11T10:30:00",
    "updatedAt": "2026-12-11T11:00:00"
  }
]
```

Use the exact enum value. Invalid status values may be rejected during request conversion or validation.

## 5. HTTP Status Codes

| Status | Meaning | Typical Use |
|---|---|---|
| `200 OK` | Request succeeded | GET and successful PUT |
| `201 Created` | Resource created | Successful POST |
| `204 No Content` | Request succeeded without a response body | Successful DELETE |
| `400 Bad Request` | Invalid request data | DTO validation failure |
| `404 Not Found` | Resource does not exist | Unknown user or task ID |
| `409 Conflict` | Request conflicts with existing resource state | Duplicate email or deleting a user with assigned tasks |

## 6. Error Response Examples

### 6.1 Resource Not Found — 404

Example response:

```json
{
  "error": "Not found",
  "message": "Task not found with ID: 999"
}
```

### 6.2 Validation Failure — 400

The global exception handler returns validation errors associated with invalid request fields.

Example response:

```json
{
  "name": "Name is required",
  "email": "Enter a valid email address"
}
```

The exact fields included depend on which validations fail.

### 6.3 User Has Assigned Tasks — 409

Example response:

```json
{
  "error": "Conflict",
  "message": "Cannot delete user with ID: 1 because tasks are assigned to this user"
}
```

## 7. Database Configuration

The application uses MySQL as its primary database.

### Database Name

`task_management_db`

Create the database using:

```sql
CREATE DATABASE task_management_db;
```

### Application Configuration

The database connection is configured in `src/main/resources/application.properties`.

The application reads the MySQL password from the `DB_PASSWORD` environment variable.

Windows PowerShell:

```powershell
$env:DB_PASSWORD="your_mysql_password"
```

The default database username is `root`.

Hibernate manages the database schema using the JPA entity mappings.

### Testing Database

H2 is used as an in-memory database for integration testing.

The test database is configured separately in:

`src/test/resources/application-test.properties`

Tests use the H2 database and do not require a running MySQL server.

## 8. Recommended Testing Order

Because tasks must reference an existing user, follow this order when testing the APIs:

1. Create a user using `POST /api/users`.
2. Copy the returned user ID.
3. Create a task using `POST /api/tasks` and provide the user ID.
4. Test `GET /api/users` and `GET /api/tasks`.
5. Test retrieval by ID.
6. Test task search by user ID and status.
7. Test PUT updates for users and tasks.
8. Delete the task.
9. Delete the user.

Also test:

- Invalid request bodies.
- Unknown user and task IDs.
- Duplicate email addresses.
- Invalid task status values.
- Attempting to delete a user who still has assigned tasks.

## 9. Postman

Import the Postman collection from the `postman` folder into Postman.

Set the collection variable `baseUrl` to:

`http://localhost:8080`

The example IDs in requests are illustrative. Use the IDs returned by your current POST requests.

Unlike the previous in-memory implementation, application data is persisted in MySQL and is not cleared when the application restarts.

## 10. Automated Testing and Code Coverage

The project includes:

- Controller unit tests.
- Service unit tests.
- DTO validation tests.
- Repository tests.
- Integration tests.

JUnit 5 and Mockito are used for testing.

JaCoCo is configured to generate code coverage reports and enforce minimum coverage requirements.

Run all tests:

```powershell
.\mvnw.cmd clean test
```

Run tests with coverage verification:

```powershell
.\mvnw.cmd clean verify
```

The configured minimum coverage requirements are:

- Line coverage: 100%
- Branch coverage: 100%

The HTML coverage report is generated at:

`target/site/jacoco/index.html`

## 11. Continuous Integration

The project uses GitHub Actions for continuous integration.

The CI workflow:

- Runs on pushes to `main` and `feature/**` branches.
- Runs on pull requests targeting `main`.
- Sets up Java 17.
- Builds the application using Maven Wrapper.
- Executes unit and integration tests.
- Enforces JaCoCo coverage verification.