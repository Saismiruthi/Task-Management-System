# Task Management API

A RESTful backend application developed using Java 17 and Spring Boot. This application allows users to manage tasks through REST APIs.

## Features

- Create, retrieve, update and delete users.
- Create, retrieve, update and delete tasks.
- Search tasks by user ID.
- Filter tasks by task status.
- Request and response DTOs.
- Input validation using Jakarta Validation.
- Global exception handling.
- Constructor-based dependency injection.
- In-memory data storage using ConcurrentHashMap.

## Technology Stack

- Java 17
- Spring Boot 4.2.0
- Spring Web
- Jakarta Validation
- Maven
- Postman

## Project Structure

```text
taskmanagement/
├── src/
│   ├── main/
│   │   ├── java/com/example/taskmanagement/
│   │   │   ├── controller/
│   │   │   ├── dto/
│   │   │   ├── exception/
│   │   │   ├── model/
│   │   │   ├── repository/
│   │   │   └── service/
│   │   └── resources/
│   └── test/
├── postman/
├── API_DOCUMENTATION.md
├── README.md
├── pom.xml
└── mvnw
```

## API Endpoints

### User APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/users` | Create user |
| GET | `/api/users` | Get all users |
| GET | `/api/users/{id}` | Get user by ID |
| PUT | `/api/users/{id}` | Update user |
| DELETE | `/api/users/{id}` | Delete user |

### Task APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/tasks` | Create task |
| GET | `/api/tasks` | Get all tasks |
| GET | `/api/tasks/{id}` | Get task by ID |
| PUT | `/api/tasks/{id}` | Update task |
| DELETE | `/api/tasks/{id}` | Delete task |
| GET | `/api/tasks/user/{userId}` | Search tasks by user |
| GET | `/api/tasks/status/{status}` | Search tasks by status |

## Task Status

- TODO
- IN_PROGRESS
- COMPLETED

## How to Run

1. Clone the repository.
2. Open the project in IntelliJ IDEA.
3. Make sure Java 17 is configured.
4. Run the application using:

```bash
./mvnw spring-boot:run
```

On Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

The application runs at:

`http://localhost:8080`

## API Documentation

Refer to [API_DOCUMENTATION.md](API_DOCUMENTATION.md) for detailed endpoint descriptions, request examples, response examples and error handling.

## Postman Collection

Import the Postman collection from the `postman` folder to test the APIs.

## Storage

The current implementation uses in-memory storage. Data is cleared when the application restarts. Database integration is planned for a later development phase.