# Task Management API Documentation

## 1. Overview

The Task Management API allows clients to manage users and tasks through REST endpoints.

**Base URL:** `http://localhost:8080`

**Content type:** `application/json`

**Current implementation:** In-memory repositories. Data is not persisted after the application stops or restarts.

## 2. Data models

### User

| Field | Type | Description |
|---|---|---|
| `id` | Long | Server-generated user identifier |
| `name` | String | User's name |
| `email` | String | User's email address |

### Task

| Field | Type | Description |
|---|---|---|
| `id` | Long | Server-generated task identifier |
| `title` | String | Task title |
| `description` | String | Task description; optional |
| `status` | TaskStatus | Current task status |
| `userId` | Long | ID of the user assigned to the task |

### TaskStatus values

- `TODO`
- `IN_PROGRESS`
- `COMPLETED`

## 3. User APIs

### 3.1 Create user

**POST** `/api/users`

Creates a user.

Request body:

```json
{
  "name": "Anand",
  "email": "anand@example.com"
}
```

Successful response: **201 Created**

```json
{
  "id": 1,
  "name": "Anand",
  "email": "anand@example.com"
}
```

Validation:
- `name` is required.
- `name` must be between 2 and 50 characters.
- `email` is required.
- `email` must have a valid email format.

### 3.2 Get all users

**GET** `/api/users`

Returns all users.

Successful response: **200 OK**

```json
[
  {
    "id": 1,
    "name": "Anand",
    "email": "anand@example.com"
  }
]
```

If there are no users, the response is an empty array:

```json
[]
```

### 3.3 Get user by ID

**GET** `/api/users/{id}`

Example: `GET /api/users/1`

Successful response: **200 OK**

```json
{
  "id": 1,
  "name": "Anand",
  "email": "anand@example.com"
}
```

If the user does not exist: **404 Not Found**.

### 3.4 Update user

**PUT** `/api/users/{id}`

Replaces the editable user fields for the specified ID.

Request body:

```json
{
  "name": "Anand Kumar",
  "email": "anand.kumar@example.com"
}
```

Successful response: **200 OK**

```json
{
  "id": 1,
  "name": "Anand Kumar",
  "email": "anand.kumar@example.com"
}
```

The ID is supplied in the URL; it is not included in the request DTO.

Validation rules are the same as Create user.

### 3.5 Delete user

**DELETE** `/api/users/{id}`

Example: `DELETE /api/users/1`

Successful response: **204 No Content** (empty response body).

Possible errors:
- **404 Not Found** if the user does not exist.
- **409 Conflict** if one or more tasks are assigned to this user.

Example conflict response:

```json
{
  "error": "Conflict",
  "message": "Cannot delete user with ID: 1 because tasks are assigned to this user"
}
```

## 4. Task APIs

### 4.1 Create task

**POST** `/api/tasks`

Creates a task assigned to an existing user.

Request body:

```json
{
  "title": "Prepare API documentation",
  "description": "Write README and endpoint documentation",
  "status": "TODO",
  "userId": 1
}
```

Successful response: **201 Created**

```json
{
  "id": 1,
  "title": "Prepare API documentation",
  "description": "Write README and endpoint documentation",
  "status": "TODO",
  "userId": 1
}
```

Validation:
- `title` is required.
- `title` cannot exceed 100 characters.
- `status` is required and must be a valid `TaskStatus` value.
- `userId` is required and must identify an existing user.
- `description` is optional.

If `userId` does not identify an existing user, the API returns **404 Not Found**.

### 4.2 Get all tasks

**GET** `/api/tasks`

Returns all tasks.

Successful response: **200 OK**

```json
[
  {
    "id": 1,
    "title": "Prepare API documentation",
    "description": "Write README and endpoint documentation",
    "status": "TODO",
    "userId": 1
  }
]
```

If there are no tasks, the response is an empty array:

```json
[]
```

### 4.3 Get task by ID

**GET** `/api/tasks/{id}`

Example: `GET /api/tasks/1`

Successful response: **200 OK**

```json
{
  "id": 1,
  "title": "Prepare API documentation",
  "description": "Write README and endpoint documentation",
  "status": "TODO",
  "userId": 1
}
```

If the task does not exist: **404 Not Found**.

### 4.4 Update task

**PUT** `/api/tasks/{id}`

Updates the task fields for the specified task ID.

Request body:

```json
{
  "title": "Complete API documentation",
  "description": "Finish and review endpoint documentation",
  "status": "IN_PROGRESS",
  "userId": 1
}
```

Successful response: **200 OK**

```json
{
  "id": 1,
  "title": "Complete API documentation",
  "description": "Finish and review endpoint documentation",
  "status": "IN_PROGRESS",
  "userId": 1
}
```

The task ID is supplied in the URL. The `userId` must identify an existing user.

### 4.5 Delete task

**DELETE** `/api/tasks/{id}`

Example: `DELETE /api/tasks/1`

Successful response: **204 No Content** (empty response body).

If the task does not exist: **404 Not Found**.

### 4.6 Get tasks by user ID

**GET** `/api/tasks/user/{userId}`

Example: `GET /api/tasks/user/1`

Returns tasks assigned to the specified user.

Successful response: **200 OK**

```json
[
  {
    "id": 1,
    "title": "Complete API documentation",
    "description": "Finish and review endpoint documentation",
    "status": "IN_PROGRESS",
    "userId": 1
  }
]
```

If the user does not exist, the API returns **404 Not Found**. If the user exists but has no tasks, the response is an empty array.

### 4.7 Get tasks by status

**GET** `/api/tasks/status/{status}`

Examples:
- `GET /api/tasks/status/TODO`
- `GET /api/tasks/status/IN_PROGRESS`
- `GET /api/tasks/status/COMPLETED`

Returns tasks matching the requested status.

Successful response: **200 OK**

```json
[
  {
    "id": 1,
    "title": "Complete API documentation",
    "description": "Finish and review endpoint documentation",
    "status": "IN_PROGRESS",
    "userId": 1
  }
]
```

Use the exact enum value. An invalid enum value may be rejected by Spring during path-variable conversion.

## 5. HTTP status codes

| Status | Meaning | Typical use |
|---|---|---|
| `200 OK` | Request succeeded | GET and successful PUT |
| `201 Created` | Resource created | Successful POST |
| `204 No Content` | Request succeeded with no response body | Successful DELETE |
| `400 Bad Request` | Invalid request data | DTO validation failure |
| `404 Not Found` | Resource does not exist | Unknown user or task ID |
| `409 Conflict` | Request conflicts with current resource state | Deleting a user who still has tasks |

## 6. Error response examples

### 6.1 Resource not found — 404

Example response:

```json
{
  "error": "Not found",
  "message": "Task not found with ID: 999"
}
```

### 6.2 Validation failure — 400

The global exception handler returns a map of field names to validation messages. Example:

```json
{
  "name": "Name is required",
  "email": "Enter a valid email address"
}
```

The exact fields included depend on which validations fail.

### 6.3 User has assigned tasks — 409

Example response:

```json
{
  "error": "Conflict",
  "message": "Cannot delete user with ID: 1 because tasks are assigned to this user"
}
```

## 7. Recommended testing order

Because tasks must reference an existing user, test in this order:

1. Create a user using `POST /api/users`.
2. Copy the returned user `id`.
3. Create a task using `POST /api/tasks` and set `userId` to that ID.
4. Test `GET /api/users` and `GET /api/tasks`.
5. Test retrieval by ID.
6. Test task search by user and status.
7. Test PUT updates.
8. Delete the task.
9. Delete the user.

Also test invalid request bodies, unknown IDs, and attempting to delete a user who still has assigned tasks.

## 8. Postman

Import `postman/Task_Management_API.postman_collection.json` into Postman. Set the collection variable `baseUrl` to `http://localhost:8080` if your application uses a different local port.

**Note:** The example IDs in requests are illustrative. In-memory IDs can change after restarting the application, so use IDs returned by your current POST requests.
