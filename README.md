# DJRoom – Collaborative DJ Music Queue REST API

DJRoom is a backend REST API application that allows users to create and participate in shared DJ lounges, manage music tracks, maintain a collaborative playback queue, vote on queued tracks, and communicate through lounge-based chat.

The application is built using Java and Spring Boot. It follows a layered architecture and uses Spring Security with JWT-based authentication to secure API endpoints. MySQL is used for persistent data storage, and Docker Compose provides a containerized environment for running the application and database.

---

## Table of Contents

1. [Project Overview](#project-overview)
2. [Features](#features)
3. [Technology Stack](#technology-stack)
4. [Project Architecture](#project-architecture)
5. [Database Design](#database-design)
6. [Prerequisites](#prerequisites)
7. [Getting Started](#getting-started)
8. [Database Configuration](#database-configuration)
9. [Environment Variables](#environment-variables)
10. [API Documentation](#api-documentation)
11. [Authentication and Security](#authentication-and-security)
12. [Exception Handling](#exception-handling)
13. [Testing](#testing)
14. [Docker Setup and Execution](#docker-setup-and-execution)
15. [Useful Commands](#useful-commands)
16. [Troubleshooting](#troubleshooting)
---

## Project Overview

DJRoom provides REST APIs for managing collaborative music sessions.

Users can register and authenticate, create DJ lounges, add music tracks to a lounge queue, and interact with the queue through voting. Lounge participants can also exchange messages through the chat functionality.

The backend is responsible for:

- User registration and authentication.
- Managing DJ lounges.
- Managing music tracks.
- Maintaining queue entries and their playback status.
- Handling votes on queue entries.
- Managing chat messages.
- Securing protected endpoints using JWT authentication.

The project uses a layered architecture to separate controllers, business logic, database operations, and security-related functionality.

## Features

### 1. User Management
- User registration.
- User authentication.
- Password encryption using a password encoder.
- Support for HOST and LISTENER user roles.

### 2. DJ Lounge Management
- Create and manage DJ lounges.
- Associate a lounge with its host.
- Use an invite code to identify or share a lounge.
- Maintain lounge status.

### 3. Track Management
- Store music track information.
- Maintain track details such as title, artist, duration, BPM, Camelot key, and energy.

### 4. Collaborative Queue
- Add tracks to a lounge queue.
- Associate queue entries with the user who added them.
- Maintain queue position.
- Track the playback status of queue entries.
- Allow listeners to vote on queue entries.

### 5. Lounge Chat
- Send messages within a lounge.
- Retrieve lounge messages.
- Associate messages with their sender and lounge.
- Maintain message creation timestamps.

### 6. Security
- JWT-based authentication.
- Spring Security integration.
- Role-based authorization where configured.
- Password hashing rather than storing raw passwords.

### 7. API Documentation
- Swagger UI integration.
- OpenAPI documentation for available REST endpoints.

### 8. Containerization
- Dockerfile for building the application image.
- Docker Compose for running the application and MySQL database.
- Persistent MySQL storage using a Docker volume.

---

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Programming language |
| Spring Boot 4.1.1 | Backend application framework |
| Spring Web MVC | REST API development |
| Spring Data JPA | Database operations |
| Hibernate | ORM |
| Spring Security | Authentication and authorization |
| JWT | Token-based authentication |
| MySQL 8.4 | Relational database |
| Maven | Dependency and build management |
| Swagger / OpenAPI | API documentation |
| JUnit | Unit and integration testing |
| Mockito | Mocking dependencies in tests |
| Docker | Application containerization |
| Docker Compose | Multi-container application execution |
| IntelliJ IDEA | Development environment |
| Postman | API testing |

---

## Project Architecture

The project follows a layered architecture.

```text
DJRoom
│
├── src
│   ├── main
│   │   ├── java
│   │   │   └── com.bharath.DJRoom
│   │   │       │
│   │   │       ├── DTO
│   │   │       │
│   │   │       ├── Entities
│   │   │       │
│   │   │       ├── RepositoryPackage
│   │   │       │
│   │   │       ├── ServicePackage
│   │   │       │
│   │   │       ├── SecurityPackage
│   │   │       │
│   │   │       ├── ExceptionsAndErrors
│   │   │       │
│   │   │       └── DJRoomApplication.java
│   │   │
│   │   └── resources
│   │       └── application.properties
│   │
│   └── test
│       └── java
│
├── Dockerfile
├── docker-compose.yml
├── .env
├── .gitignore
├── pom.xml
└── README.md
```

### Responsibilities of Each Layer

| Layer | Responsibility |
|---|---|
| Controller | Receives HTTP requests and returns responses |
| DTO | Transfers request and response data |
| Service | Contains business logic |
| Repository | Performs database operations |
| Entity | Represents database tables |
| Security | Handles authentication and authorization |
| ExceptionsAndErrors | Handles application exceptions and error responses |

### Request Flow

```text
Client (Postman / Frontend)
          |
          v
     REST Controller
          |
          v
      Service Layer
          |
          v
    Repository Layer
          |
          v
      MySQL Database
          |
          v
      API Response
```

For protected endpoints, the security filter chain processes the incoming request and validates its authentication before the request reaches the controller.

---

## Database Design

The application is organized around five main entities.

### 1. Users

Stores user account information.

| Field | Description |
|---|---|
| userId | Primary key |
| username | User's username |
| email | User's email address |
| password | Encoded password |
| role | User role (HOST or LISTENER) |

### 2. DJLounge

Stores information about DJ lounges.

| Field | Description |
|---|---|
| loungeId | Primary key |
| loungeName | Name of the lounge |
| inviteCode | Lounge invitation code |
| host | User who owns the lounge |
| status | Current lounge status |

### 3. Tracks

Stores music track information.

| Field | Description |
|---|---|
| trackId | Primary key |
| title | Track title |
| artist | Artist name |
| duration | Track duration |
| bpm | Beats per minute |
| camelotKey | Musical key in Camelot notation |
| energy | Track energy value |

### 4. QueueEntry

Represents a track added to a lounge queue.

| Field | Description |
|---|---|
| queueEntryId | Primary key |
| lounge | Associated DJ lounge |
| track | Associated track |
| addedBy | User who added the track |
| votes | Vote information/count |
| position | Queue position |
| status | Current queue entry status |

Queue status represents the playback state of a track. The proposed status values are PENDING, NOW_PLAYING, PLAYED, and REMOVED; check the current enum in the source code for the exact implemented values.

### 5. ChatMessage

Stores messages exchanged within a lounge.

| Field | Description |
|---|---|
| messageId | Primary key |
| lounge | Associated DJ lounge |
| sender | User who sent the message |
| message | Message content |
| createdAt | Message creation timestamp |

### Entity Relationships

- One user can host multiple DJ lounges.
- One DJ lounge can contain multiple queue entries.
- One track can be referenced by multiple queue entries.
- One user can add multiple queue entries.
- One DJ lounge can contain multiple chat messages.
- One user can send multiple chat messages.

The actual relationship mappings are defined using JPA annotations in the entity classes.

---

## Prerequisites

Install the following before running the application locally:

1. Java Development Kit (JDK) 21.
2. IntelliJ IDEA or another Java IDE.
3. Git.
4. Docker Desktop (for Docker execution).
5. Postman (for API testing).

Maven is included through the Maven Wrapper, so a separate Maven installation is not required.

Verify Java:

```bash
java -version
```

Verify Docker:

```bash
docker --version
docker compose version
```

---

## Getting Started

### 1. Clone the Repository

```bash
git clone https://github.com/Bharathraghumuramalla/DJRoom.git
```

Move into the project directory:

```bash
cd DJRoom
```

Replace the repository URL above if your actual GitHub repository URL is different.

### 2. Configure the Database

Create a MySQL database:

```sql
CREATE DATABASE djroom;
```

Make sure the MySQL server is running and that the username and password match your application configuration.

### 3. Configure Application Properties

Open:

`src/main/resources/application.properties`

Example configuration:

```properties
spring.application.name=DJRoom

spring.datasource.url=${SPRING_DATASOURCE_URL:jdbc:mysql://localhost:3307/djroom}
spring.datasource.username=${SPRING_DATASOURCE_USERNAME:root}
spring.datasource.password=${SPRING_DATASOURCE_PASSWORD:0000}

spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

spring.jpa.hibernate.ddl-auto=${SPRING_JPA_HIBERNATE_DDL_AUTO:update}
spring.jpa.show-sql=true

server.port=8080
```

For local execution, make sure the database is reachable at the configured URL and use the correct database credentials.

### 4. Build the Project

On Windows PowerShell:

```powershell
.\mvnw.cmd clean install
```

On Linux or macOS:

```bash
./mvnw clean install
```

### 5. Run the Application

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Linux or macOS:

```bash
./mvnw spring-boot:run
```

The application runs on:

```text
http://localhost:8080
```

---

## Database Configuration

DJRoom uses MySQL 8.4 as its primary relational database.

### Database Details

| Configuration | Value |
|---|---|
| Database | djroom |
| Database type | MySQL |
| MySQL version | 8.4 |
| Host port | 3307 |
| Container port | 3306 |
| JDBC driver | com.mysql.cj.jdbc.Driver |

### Database Connection

For local execution:

```text
jdbc:mysql://localhost:3307/djroom
```

For Docker Compose execution:

```text
jdbc:mysql://mysql:3306/djroom
```

Important: Inside Docker, the application must connect to the MySQL Compose service name (`mysql`) and container port (`3306`). It should not use `localhost:3307`, because `localhost` inside the application container refers to that application container itself.

### Hibernate Configuration

```properties
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

`ddl-auto=update` allows Hibernate to update the database schema based on entity changes.

For production deployments, use a controlled database migration strategy instead of relying on automatic schema updates.

---

## Environment Variables

Sensitive configuration should be stored in a `.env` file rather than committed to Git.

Example `.env` file:

```env
MYSQL_DATABASE=djroom
MYSQL_USER=djroom_user
MYSQL_PASSWORD=CHANGE_THIS_TO_A_NEW_STRONG_PASSWORD
MYSQL_ROOT_PASSWORD=CHANGE_THIS_TO_A_DIFFERENT_STRONG_PASSWORD

JWT_SECRET=REPLACE_WITH_A_LONG_RANDOM_SECRET
JWT_EXPIRATION=3600000
```

### Environment Variable Description

| Variable | Description |
|---|---|
| MYSQL_DATABASE | MySQL database name |
| MYSQL_USER | Application database username |
| MYSQL_PASSWORD | Application database password |
| MYSQL_ROOT_PASSWORD | MySQL root password |
| JWT_SECRET | Secret used for JWT signing |
| JWT_EXPIRATION | JWT expiration duration in milliseconds |

Generate a strong, unique JWT secret and use a secret of sufficient length for the signing algorithm configured by the application.

Do not use the example values as production credentials.

Add the following entries to `.gitignore`:

```gitignore
.env
.env.*
!.env.example
target/
.idea/
*.iml
```

Commit `.env.example` with placeholder values, never the real `.env` file.

---

## API Documentation

DJRoom exposes REST endpoints for authentication, lounge management, track management, queue management, voting, and chat.

### Swagger UI

After starting the application, open:

```text
http://localhost:8080/swagger-ui/index.html
```

OpenAPI JSON:

```text
http://localhost:8080/v3/api-docs
```

Swagger UI provides the live API documentation generated from the application's controller mappings and OpenAPI configuration.

### Authentication APIs

The authentication functionality supports user registration and login.

Typical workflow:

1. Register a user.
2. Authenticate using the configured login endpoint.
3. Receive the JWT token in the authentication response.
4. Use the token when calling protected endpoints.

Use the exact authentication paths and request DTO fields shown in Swagger UI.

### DJ Lounge APIs

Lounge operations cover creating and managing DJ lounges.

Typical workflow:

1. Authenticate as a HOST.
2. Create a lounge.
3. Obtain its invite code.
4. Share the invite code with other users.
5. Manage the lounge through its available endpoints.

Use the exact controller mappings shown in Swagger UI.

### Track APIs

Track operations manage the music track information used by lounge queues.

Track data includes:

- Track title.
- Artist.
- Duration.
- BPM.
- Camelot key.
- Energy.

Refer to the track controller in Swagger for the exact available HTTP methods and request formats.

### Queue APIs

Queue operations manage tracks associated with a lounge.

The following mappings were identified in the project API documentation:

| HTTP Method | Endpoint | Purpose |
|---|---|---|
| POST | `/host/lounges/{loungeId}/queue/{trackId}` | Add a track to a lounge queue |
| PUT | `/listener/queue/{queueEntryId}/vote` | Vote on a queue entry |

The exact request parameters, response structures, authorization rules, and additional queue operations are available in Swagger UI.

### Chat APIs

The chat functionality supports sending and retrieving messages for a lounge.

The documented chat operations are organized around the lounge resource:

- Send a message to a lounge.
- Retrieve messages for a lounge.

Check the ChatMessage controller and Swagger UI for the exact endpoint mappings and DTO fields.

### Testing APIs with Postman

For protected endpoints, include the JWT token in the request:

```http
Authorization: Bearer YOUR_JWT_TOKEN
```

Example workflow:

1. Register a HOST user.
2. Log in and obtain a JWT.
3. Create a lounge.
4. Register or log in as a LISTENER.
5. Add tracks to the lounge queue using the permitted endpoint.
6. Vote on a queue entry.
7. Send and retrieve lounge chat messages.

Use the actual request bodies and response examples from Swagger rather than assuming field names.

---

## Authentication and Security

DJRoom uses Spring Security and JWT for securing REST APIs.

### Authentication Flow

```text
          Client
            |
            v
       Login Request
            |
            v
    AuthenticationManager
            |
            v
    UserDetailsService
            |
            v
    Validate Credentials
            |
            v
       Generate JWT
            |
            v
      Return JWT Token
            |
            v
  Client Sends Bearer Token
            |
            v
       JWT Filter
            |
            v
   Validate Token and Set
   Security Authentication
            |
            v
      Protected API
```

### Security Components

| Component | Responsibility |
|---|---|
| Spring Security | Security configuration |
| UserDetailsService | Loads user information |
| AuthenticationManager | Authenticates login credentials |
| PasswordEncoder | Encodes and verifies passwords |
| JWT utility | Handles token generation and validation |
| JWT filter | Processes JWTs on incoming requests |

### User Roles

| Role | Description |
|---|---|
| HOST | User responsible for hosting a DJ lounge |
| LISTENER | User who participates in the music session |

Authorization must be enforced by the application's configured security rules and controller/service logic. Do not assume every operation is role-restricted merely because the user has a role.

---

## Exception Handling

The project contains a dedicated `ExceptionsAndErrors` package for application error handling.

The purpose of centralized exception handling is to provide consistent error responses instead of exposing raw stack traces to API clients.

Examples of errors that an API may need to handle include:

- Resource not found.
- Invalid request data.
- Authentication failure.
- Access denied.
- Database-related errors.
- Invalid or expired JWT.

The actual HTTP status codes and response body fields depend on the exception handlers implemented in the project.

---

## Testing

The project uses the Spring Boot testing ecosystem, including JUnit and Mockito dependencies.

### Run All Tests

Windows:

```powershell
.\mvnw.cmd test
```

Linux or macOS:

```bash
./mvnw test
```

### Run Tests and Build the Application

Windows:

```powershell
.\mvnw.cmd clean verify
```

Linux or macOS:

```bash
./mvnw clean verify
```

### Skip Tests During Packaging

```powershell
.\mvnw.cmd clean package -DskipTests
```

Use this only when you intentionally want to package without executing tests. It does not prove that the application passes its test suite.

### Testing Areas

Tests should cover the following areas where test cases have been implemented:

- User registration and authentication.
- Service-layer business logic.
- Repository/database interactions.
- Lounge operations.
- Queue operations and voting.
- Chat operations.
- Exception handling.
- Security behavior.

A dependency being present in `pom.xml` does not mean every one of these areas already has test coverage. Report only the tests that actually exist and pass.

---

## Docker Setup and Execution

DJRoom supports containerized execution using Docker and Docker Compose.

The Compose setup runs two services:

1. `djroom-app` – Spring Boot application.
2. `mysql` – MySQL database.

### Docker Architecture

```text
             Client / Postman
                    |
                    |
              localhost:8080
                    |
                    v
          +-------------------+
          |    djroom-app     |
          |  Spring Boot API  |
          |    Port 8080      |
          +-------------------+
                    |
                    |
             mysql:3306
                    |
                    v
          +-------------------+
          |       mysql       |
          |     MySQL 8.4     |
          |    Port 3306      |
          +-------------------+
                    |
                    v
           Persistent Volume
          djroom-mysql-data
```

### 1. Start Docker Desktop

Ensure Docker Desktop is running.

Verify:

```powershell
docker --version
docker compose version
```

### 2. Configure the `.env` File

Create `.env` in the project root and configure the database credentials and JWT secret.

Make sure the credentials match the MySQL user's actual credentials. Changing `.env` alone does not change an already-initialized MySQL user's password in a persistent volume.

### 3. Build and Start Containers

From the directory containing `docker-compose.yml`, execute:

```powershell
docker compose up --build -d
```

This command:

- Builds the Spring Boot application image.
- Creates the application container.
- Creates the MySQL container.
- Starts the services.
- Runs the services in detached mode.

### 4. Check Running Containers

```powershell
docker compose ps
```

Check that:

- `djroom-app` is running.
- `mysql` is running and healthy.

A container showing `Started` does not by itself prove that Spring Boot completed startup. Check the application logs too.

### 5. View Application Logs

```powershell
docker compose logs djroom-app
```

To display the latest logs:

```powershell
docker compose logs djroom-app --tail=100
```

Look for a successful Spring Boot startup message, such as:

```text
Started DJRoomApplication
```

### 6. View MySQL Logs

```powershell
docker compose logs mysql
```

### 7. Access the Application

Application:

```text
http://localhost:8080
```

Swagger UI:

```text
http://localhost:8080/swagger-ui/index.html
```

OpenAPI JSON:

```text
http://localhost:8080/v3/api-docs
```

### 8. Access MySQL Inside Docker

Open a MySQL shell:

```powershell
docker compose exec mysql mysql -u root -p
```

Enter the root password configured in `.env`.

Select the database:

```sql
USE djroom;
```

List tables:

```sql
SHOW TABLES;
```

Exit:

```sql
exit;
```

### 9. Stop Containers

```powershell
docker compose down
```

This stops and removes the containers while preserving the named database volume.

### 10. Rebuild the Application After Code Changes

```powershell
.\mvnw.cmd clean package -DskipTests
docker compose build --no-cache djroom-app
docker compose up -d --force-recreate djroom-app
```

The `--no-cache` option forces Docker to rebuild the application image without reusing cached build layers.

### 11. Persistent Database Storage

The Compose configuration uses the named volume:

```text
djroom-mysql-data
```

This volume preserves MySQL data when containers are stopped or removed.

**Warning:** The following command also removes named volumes and can permanently delete your local database data:

```powershell
docker compose down -v
```

Do not use it unless you intentionally want to reset the database.

---

## Useful Commands

| Task | Command |
|---|---|
| Build project | `.\mvnw.cmd clean package` |
| Run application | `.\mvnw.cmd spring-boot:run` |
| Run tests | `.\mvnw.cmd test` |
| Build without tests | `.\mvnw.cmd clean package -DskipTests` |
| Start Docker | `docker compose up --build -d` |
| Stop Docker | `docker compose down` |
| View containers | `docker compose ps` |
| View application logs | `docker compose logs djroom-app` |
| View MySQL logs | `docker compose logs mysql` |
| Access MySQL | `docker compose exec mysql mysql -u root -p` |
| Rebuild app image | `docker compose build --no-cache djroom-app` |

---

## Troubleshooting

### 1. MySQL Connection Refused

Possible causes:

- MySQL container is not running.
- Incorrect database credentials.
- Incorrect JDBC URL.
- MySQL has not completed initialization.

Check:

```powershell
docker compose ps
docker compose logs mysql --tail=100
```

For Docker execution, the JDBC URL should use the MySQL service name and internal port:

```text
jdbc:mysql://mysql:3306/djroom
```

### 2. Access Denied for MySQL User

Check the username and password in `.env`.

Remember that changing `.env` does not automatically update credentials already stored in the MySQL data volume.

Verify the database user credentials and update the MySQL account if necessary.

### 3. Application Container Exits

Inspect:

```powershell
docker compose logs djroom-app --tail=100
```

Look for:

- Database connection errors.
- Invalid environment variables.
- JWT configuration errors.
- Hibernate/JPA startup errors.
- Application bean initialization failures.

### 4. Swagger UI Does Not Open

Verify that the application has started successfully.

Open:

```text
http://localhost:8080/v3/api-docs
```

If the OpenAPI JSON is available but Swagger UI displays old information, rebuild the application and refresh the browser.

### 5. Port Already in Use

If port 8080 or 3307 is already occupied, stop the conflicting service or change the host port mapping in `docker-compose.yml`.

---

## Author

**Bharath Raghu**

- GitHub: [Bharathraghumuramalla](https://github.com/Bharathraghumuramalla)
- Project: DJRoom


