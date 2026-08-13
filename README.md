# User Service

A robust, production-ready microservice for managing users, built with Spring Boot 4.1.0, Java 21, and PostgreSQL. It acts as the core identity provider for the microservices-based backend assignment, handling user registration, JWT-based authentication, profile management, and domain event publishing via NATS.

## Architecture

The service follows a clean, layered architectural pattern, enforcing separation of concerns.

```mermaid
graph TD
    Client((Client))
    
    subgraph User Service
        API[Controllers / REST API]
        Security[Spring Security + JWT Filter]
        Service[Service Layer]
        EventPublisher[NATS Event Publisher]
        Repository[JPA Repository]
    end
    
    DB[(PostgreSQL)]
    NATS{NATS Message Broker}
    
    Client -->|HTTP/REST| Security
    Security --> API
    API -->|DTOs| Service
    Service -->|Entities| Repository
    Repository --> DB
    Service -->|UserCreatedEvent| EventPublisher
    EventPublisher -->|Publish| NATS
```

## Tech Stack

*   **Java 21**
*   **Spring Boot 4.1.0** (Web, Data JPA, Validation)
*   **Spring Security 6** + **JJWT** for JWT authentication
*   **PostgreSQL** (Database)
*   **NATS** (Event Messaging)
*   **Springdoc OpenAPI** (Swagger Documentation)
*   **Docker & Docker Compose**
*   **Testcontainers** (Integration Testing)
*   **Mockito & JUnit 5** (Unit Testing)

## API Documentation

This service uses `springdoc-openapi` to automatically generate API documentation.

When the service is running, you can access the documentation at:
*   **Swagger UI:** [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
*   **OpenAPI JSON:** [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)

### Core Endpoints
| HTTP Method | Endpoint | Description | Auth Required |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/auth/register` | Register a new user | No |
| `POST` | `/api/v1/auth/login` | Authenticate and receive JWT | No |
| `GET` | `/api/v1/users` | Get all users | Yes |
| `GET` | `/api/v1/users/{id}` | Get a user by ID | Yes |
| `PUT` | `/api/v1/users/{id}` | Update a user | Yes |
| `DELETE` | `/api/v1/users/{id}` | Delete a user | Yes |

## Running the Service Locally

You can run the service locally using either Docker Compose (recommended) or Maven.

### Prerequisites
*   Docker & Docker Compose (for running PostgreSQL and NATS easily)
*   Java 21 (if running via Maven)
*   Maven 3.9+ (or use the provided `./mvnw` wrapper)

### Method 1: Docker Compose (Recommended)

This approach spins up the User Service, PostgreSQL, and NATS in containers automatically.

1.  Navigate to the root directory containing `docker-compose.yml`.
2.  Run the following command:
    ```bash
    docker-compose up -d --build
    ```
3.  The service will be available at `http://localhost:8080`.

### Method 2: Maven (Local Development)

This approach is best if you want to run the Spring Boot application locally on your host machine while only running the infrastructure (Postgres/NATS) in Docker.

1.  **Start Infrastructure (Postgres & NATS):**
    ```bash
    docker-compose up -d postgres nats
    ```
2.  **Run the Application:**
    Ensure you are in the project root (where `pom.xml` is located).
    ```bash
    # Windows
    .\mvnw.cmd spring-boot:run
    
    # Linux/Mac
    ./mvnw spring-boot:run
    ```
3.  The service will be available at `http://localhost:8080`.

## Testing

The project includes an extensive suite of unit tests (testing business logic in isolation with Mockito) and integration tests (testing the web/security layer via MockMvc and the database layer via Testcontainers).

To execute the tests:

```bash
# Windows
.\mvnw.cmd test

# Linux/Mac
./mvnw test
```

> **Note:** The `UserRepositoryTest` requires a running Docker daemon to spin up a temporary PostgreSQL container via Testcontainers. If Docker is not available on your system, you can skip integration tests using `.\mvnw.cmd test -Dtest="!UserRepositoryTest"`.
