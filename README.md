# Secure Employee Management System

A RESTful API built with Spring Boot that provides secure employee record management using JWT-based authentication and authorization.

---

## Tech Stack

- **Java 17**
- **Spring Boot 3.5.4**
- **Spring Security** — JWT Authentication
- **Spring Data JPA / Hibernate** — ORM
- **MySQL** — Database
- **jjwt 0.12.6** — JWT Token Generation
- **Lombok** — Boilerplate Reduction
- **Maven** — Dependency Management
- **JUnit 5 + Mockito** — Unit Testing

---

## Features

- User Registration and Login with JWT token response
- BCrypt password hashing
- Stateless JWT-based authentication
- Full CRUD operations for Employee records
- Pagination and Sorting for employee listing
- Global Exception Handling with proper HTTP status codes
- Input validation using Bean Validation (`@Valid`)

---

## Project Structure

```
src/main/java/com/app
├── config/          # SecurityConfig, ApplicationConfig
├── controller/      # AuthController, EmployeeController
├── dto/
│   ├── request/     # LoginRequest, RegisterRequest, EmployeeRequest
│   └── response/    # AuthResponse, EmployeeResponse, ApiResponse
├── entity/          # User, Employee, Role
├── exception/       # GlobalExceptionHandler, custom exceptions
├── repository/      # UserRepository, EmployeeRepository
├── security/        # JwtService, JwtAuthenticationFilter, CustomUserDetailsService
├── service/         # Service interfaces and implementations
└── util/            # Constants
```

---

## Getting Started

### Prerequisites

- Java 17+
- MySQL 8+
- Maven

### Setup

**1. Clone the repository**
```bash
git clone https://github.com/YOUR_USERNAME/secure-employee-management-system.git
cd secure-employee-management-system
```

**2. Configure the database**

Update `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/secure_employee_db?createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=your_password_here
```

**3. Run the application**
```bash
./mvnw spring-boot:run
```

App starts at `http://localhost:8080`

---

## API Endpoints

### Auth Endpoints (Public)

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/register` | Register a new user |
| POST | `/api/auth/login` | Login and get JWT token |

### Employee Endpoints (Protected — JWT Required)

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/employees` | Create a new employee |
| GET | `/api/employees` | Get all employees (paginated) |
| GET | `/api/employees/{id}` | Get employee by ID |
| PUT | `/api/employees/{id}` | Update employee |
| DELETE | `/api/employees/{id}` | Delete employee |

### Pagination & Sorting Parameters

```
GET /api/employees?page=0&size=5&sortBy=name&direction=asc
```

| Parameter | Default | Description |
|-----------|---------|-------------|
| page | 0 | Page number |
| size | 5 | Records per page |
| sortBy | id | Field to sort by |
| direction | asc | asc or desc |

---

## How to Use

### 1. Register
```json
POST /api/auth/register
{
    "username": "john_doe",
    "email": "john@example.com",
    "password": "password123"
}
```

### 2. Login
```json
POST /api/auth/login
{
    "email": "john@example.com",
    "password": "password123"
}
```

### 3. Use the token
Add this header to all employee requests:
```
Authorization: Bearer <your_token_here>
```

### 4. Create Employee
```json
POST /api/employees
{
    "name": "Alice Smith",
    "email": "alice@example.com",
    "department": "Engineering",
    "position": "Software Engineer",
    "salary": 75000.00,
    "dateOfJoining": "2023-01-15"
}
```

---

## Error Responses

| Status | Scenario |
|--------|----------|
| 400 | Validation failed (empty fields, invalid email) |
| 401 | Missing or invalid JWT token |
| 404 | Employee or User not found |
| 409 | Duplicate email (user or employee) |
| 500 | Internal server error |

---

## Running Tests

```bash
./mvnw test
```

**30 unit tests** covering:
- `AuthServiceImplTest` — 6 tests
- `EmployeeServiceImplTest` — 12 tests
- `EmployeeRepositoryTest` — 6 tests
- `UserRepositoryTest` — 5 tests
- `ApplicationContextTest` — 1 test

---

## Postman Collection

Import `postman_collection.json` into Postman to test all endpoints.

The collection includes:
- All CRUD requests with sample data
- Auth requests that auto-save the JWT token
- Error case requests (401, 404, 409, 400)

---

## Security

- Passwords are hashed using **BCrypt**
- JWT tokens expire after **24 hours**
- All employee endpoints are protected
- Stateless session — no server-side session storage
