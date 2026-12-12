# Task Management API

A RESTful backend application developed using **Java 17 and Spring Boot 4.2.0**. This application allows users to manage users and tasks through REST APIs with persistent MySQL database storage.

## Features

- Create, retrieve, update and delete users.
- Create, retrieve, update and delete tasks.
- Search tasks by user ID.
- Filter tasks by task status.
- Persistent data storage using MySQL.
- Object-relational mapping using Spring Data JPA and Hibernate.
- Entity relationships between users and tasks.
- Request and response DTOs.
- Input validation using Jakarta Validation.
- Global exception handling.
- Constructor-based dependency injection.
- Unit and integration testing.
- Code coverage enforcement using JaCoCo.

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 17 | Programming language |
| Spring Boot 4.2.0 | Backend framework |
| Spring Web MVC | REST API development |
| Spring Data JPA | Database operations |
| Hibernate | ORM framework |
| MySQL | Production database |
| H2 Database | Integration testing |
| Jakarta Validation | Request validation |
| JUnit 5 | Unit testing |
| Mockito | Mocking dependencies |
| Maven | Build and dependency management |
| JaCoCo | Code coverage |
| Postman | API testing |
| Git and GitHub | Version control |

## Project Structure

```text
taskmanagement/
├── .github/
│   └── workflows/
│       └── ci.yml
├── postman/
│   └── Task_Management_API.postman_collection.json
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
│   │       └── application.properties
│   └── test/
│       ├── java/com/example/taskmanagement/
│       │   ├── controller/
│       │   ├── dto/
│       │   ├── exception/
│       │   ├── integration/
│       │   ├── repository/
│       │   └── service/
│       └── resources/
│           └── application-test.properties
├── API_DOCUMENTATION.md
├── README.md
├── pom.xml
├── mvnw
└── mvnw.cmd
```

## Database Design

The application uses MySQL for persistent data storage.

### User Entity

| Field | Type | Description |
|---|---|---|
| id | Long | Primary key, auto-generated |
| name | String | User's name |
| email | String | User's unique email address |
| createdAt | LocalDateTime | Record creation timestamp |
| updatedAt | LocalDateTime | Last update timestamp |

### Task Entity

| Field | Type | Description |
|---|---|---|
| id | Long | Primary key, auto-generated |
| title | String | Task title |
| description | String | Task description |
| status | TaskStatus | Current task status |
| user | User | Associated user |
| dueDate | LocalDate | Task due date |
| createdAt | LocalDateTime | Record creation timestamp |
| updatedAt | LocalDateTime | Last update timestamp |

### Entity Relationship

- One user can have multiple tasks.
- Each task belongs to one user.
- The relationship is maintained using a foreign key in the tasks table.

### Task Status

The application supports three predefined task statuses:

- `TODO`
- `IN_PROGRESS`
- `COMPLETED`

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
| GET | `/api/tasks/user/{userId}` | Get tasks by user ID |
| GET | `/api/tasks/status/{status}` | Get tasks by status |

For detailed request formats, response examples, validation rules and error handling, refer to [API_DOCUMENTATION.md](API_DOCUMENTATION.md).

## Database Setup

### 1. Install MySQL

Install and start MySQL on your system.

### 2. Create the database

Execute the following SQL command:

```sql
CREATE DATABASE task_management_db;
```

### 3. Configure database credentials

The application reads the MySQL password from the `DB_PASSWORD` environment variable.

**Windows PowerShell:**

```powershell
$env:DB_PASSWORD="your_mysql_password"
```

Make sure the configured MySQL username and password match your local MySQL account.

The default username in the application configuration is `root`.

### 4. Hibernate Configuration

Hibernate manages the database schema using the JPA entity mappings.

The application currently uses:

```properties
spring.jpa.hibernate.ddl-auto=update
```

This allows Hibernate to update the database schema based on entity changes.

## How to Run

### Prerequisites

- Java 17
- MySQL
- Git

### 1. Clone the repository

```bash
git clone <repository-url>
```

### 2. Open the project

Open the cloned project in IntelliJ IDEA or your preferred Java IDE.

### 3. Configure the database

Follow the Database Setup instructions and configure the `DB_PASSWORD` environment variable.

### 4. Run the application

**Windows PowerShell:**

```powershell
.\mvnw.cmd spring-boot:run
```

**Linux / macOS:**

```bash
./mvnw spring-boot:run
```

The application runs at:

```text
http://localhost:8080
```

## Testing

The project includes unit tests, repository tests, controller tests and integration tests.

H2 is used as an in-memory database during testing, so the test suite does not require a running MySQL server.

### Run all tests

**Windows:**

```powershell
.\mvnw.cmd clean test
```

**Linux / macOS:**

```bash
./mvnw clean test
```

### Run tests with coverage verification

```powershell
.\mvnw.cmd clean verify
```

JaCoCo generates coverage reports and enforces the configured minimum coverage requirements:

- Line coverage: 100%
- Branch coverage: 100%

### View the coverage report

After running the tests, open:

```text
target/site/jacoco/index.html
```

## Continuous Integration

The project uses GitHub Actions for continuous integration.

The CI workflow:

- Runs on pushes to `main` and `feature/**` branches.
- Runs on pull requests targeting `main`.
- Sets up Java 17.
- Builds the application using Maven Wrapper.
- Executes tests and JaCoCo coverage verification.

## Postman Collection

Import the Postman collection from the `postman` folder into Postman to test the REST APIs.

Recommended testing order:

1. Create a user.
2. Retrieve the created user.
3. Create a task using the user's ID.
4. Retrieve all tasks.
5. Search tasks by user ID.
6. Filter tasks by status.
7. Update a task.
8. Delete the task.
9. Delete the user.

A user with assigned tasks cannot be deleted until those tasks are removed.

## Exception Handling

The application provides centralized exception handling using `@RestControllerAdvice`.

Common HTTP status codes include:

| Status Code | Description |
|---|---|
| 200 OK | Request completed successfully |
| 201 Created | Resource created successfully |
| 204 No Content | Resource deleted successfully |
| 400 Bad Request | Invalid request data |
| 404 Not Found | Requested resource does not exist |
| 409 Conflict | Request conflicts with existing resource state |


## Deployment Verification

This project is deployed using Docker on Render with Aiven MySQL.

Automatic deployment is enabled through Render whenever changes are merged into the main branch.
Final CD verification: confirming automatic deployment after merging changes into main.
## License

This project was developed as a backend development project using Java and Spring Boot.
