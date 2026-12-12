# Task Management System

A RESTful Task Management API built using **Java 17, Spring Boot, Spring Data JPA, and MySQL**. The application provides CRUD operations for users and tasks, task filtering, input validation, centralized exception handling, and persistent database storage.

## Live Deployment

**Production API:** https://task-management-system-rt4l.onrender.com

**Local API:** http://localhost:8080

## Features

- Create, retrieve, update, and delete users.
- Create, retrieve, update, and delete tasks.
- Retrieve tasks assigned to a particular user.
- Filter tasks by status.
- MySQL database integration using Spring Data JPA and Hibernate.
- Entity relationships between users and tasks.
- DTO-based request and response handling.
- Input validation using Jakarta Bean Validation.
- Centralized exception handling.
- Custom business exceptions.
- Constructor-based dependency injection.
- Separation of responsibilities using SOLID principles.
- Unit and integration testing.
- JaCoCo code coverage verification.
- Automated CI using GitHub Actions.
- Deployment using Render.

## Technology Stack

| Category | Technologies |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 4.2.0 |
| Backend | Spring Web MVC |
| ORM | Hibernate |
| Persistence | Spring Data JPA |
| Database | MySQL |
| Validation | Jakarta Bean Validation |
| Testing | JUnit 5, Mockito, Spring Boot Test |
| Test Database | H2 |
| Build Tool | Maven |
| Code Coverage | JaCoCo |
| API Testing | Postman |
| CI/CD | GitHub Actions |
| Deployment | Render |
| Version Control | Git, GitHub |

## Architecture

The application follows a layered architecture:

```text
Client / Postman
       |
       v
   Controller
       |
       v
    Service
       |
       v
   Repository
       |
       v
   MySQL Database
```

Supporting components:

- **DTOs:** Separate API request and response data from entity models.
- **Mappers:** Handle conversion between entities and DTOs.
- **Exception:** Centralized exception handling and custom exceptions.
- **TaskStatusPolicy:** Encapsulates task status transition rules.

## Project Structure

```text
Task-Management-System/
│
├── .github/
│   └── workflows/
│       └── ci.yml
│
├── postman/
│   └── Task_Management_API.postman_collection.json
│
├── src/
│   ├── main/
│   │   ├── java/com/example/taskmanagement/
│   │   │   ├── controller/
│   │   │   ├── dto/
│   │   │   ├── exception/
│   │   │   ├── mapper/
│   │   │   ├── model/
│   │   │   ├── repository/
│   │   │   ├── service/
│   │   │   └── TaskmanagementApplication.java
│   │   │
│   │   └── resources/
│   │       └── application.properties
│   │
│   └── test/
│       └── java/com/example/taskmanagement/
│           ├── controller/
│           ├── dto/
│           ├── exception/
│           ├── mapper/
│           ├── model/
│           ├── repository/
│           └── service/
│
├── API_DOCUMENTATION.md
├── README.md
├── pom.xml
└── mvnw
```

## Database Design

The application uses two main entities:

**User**
- `id`
- `name`
- `email`
- `createdAt`
- `updatedAt`

**Task**
- `id`
- `title`
- `description`
- `status`
- `user`
- `dueDate`
- `createdAt`
- `updatedAt`

### Entity Relationship

A user can have multiple tasks. Each task is associated with one user.

```text
User (1) -------- (*) Task
```

The relationship is implemented using JPA entity mapping.

## API Endpoints

### User APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/users` | Create a user |
| GET | `/api/users` | Retrieve all users |
| GET | `/api/users/{id}` | Retrieve a user |
| PUT | `/api/users/{id}` | Update a user |
| DELETE | `/api/users/{id}` | Delete a user |

### Task APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/tasks` | Create a task |
| GET | `/api/tasks` | Retrieve all tasks |
| GET | `/api/tasks/{id}` | Retrieve a task |
| PUT | `/api/tasks/{id}` | Update a task |
| DELETE | `/api/tasks/{id}` | Delete a task |
| GET | `/api/tasks/user/{userId}` | Retrieve tasks by user |
| GET | `/api/tasks/status/{status}` | Retrieve tasks by status |

See [API_DOCUMENTATION.md](API_DOCUMENTATION.md) for request bodies, response examples, validation rules, and error responses.

## Task Status Values

The application supports three task statuses:

- `TODO`
- `IN_PROGRESS`
- `COMPLETED`

## Validation and Business Rules

- User name is required and must contain 2–50 characters.
- Email is required and must have a valid email format.
- Email addresses must be unique.
- Task title is required and cannot exceed 100 characters.
- Task status is required.
- Every task must be assigned to an existing user.
- A user cannot be deleted while tasks are assigned to that user.
- Task status transitions are validated by the task status policy.

## Run Locally

### Prerequisites

- JDK 17 or later
- Git
- MySQL Server
- Postman (optional)

### 1. Clone the repository

```bash
git clone https://github.com/Saismiruthi/Task-Management-System.git
cd Task-Management-System
```

### 2. Configure MySQL

Create a MySQL database for the application.

Configure the database URL, username, and password in `src/main/resources/application.properties` or through the environment variables configured by your application.

Do not commit real database credentials to GitHub.

### 3. Run the application

**Windows PowerShell:**

```powershell
.\mvnw.cmd spring-boot:run
```

**macOS/Linux:**

```bash
./mvnw spring-boot:run
```

The local API will be available at:

```text
http://localhost:8080
```

## Testing

Run all tests:

```powershell
.\mvnw.cmd test
```

Run the complete Maven verification, including configured JaCoCo checks:

```powershell
.\mvnw.cmd clean verify
```

The JaCoCo HTML report is generated at:

```text
target/site/jacoco/index.html
```

The test suite uses H2 for database-backed tests, so a separate MySQL server is not required to execute those tests.

## CI/CD

GitHub Actions is configured through:

```text
.github/workflows/ci.yml
```

The workflow automates the configured build and test checks when code is pushed or pull requests are created.

The application is deployed on Render.

## Postman

Import the collection:

```text
postman/Task_Management_API.postman_collection.json
```

Set the collection variable `baseUrl` to either:

**Production**
```text
https://task-management-system-rt4l.onrender.com
```

**Local**
```text
http://localhost:8080
```

Create a user before creating a task. Use the returned user ID in the task request.

## Documentation

- `README.md` – Project overview, architecture, setup, and deployment.
- `API_DOCUMENTATION.md` – Detailed API reference.
- `postman/Task_Management_API.postman_collection.json` – Postman collection.

## License

No license has been specified for this project yet.