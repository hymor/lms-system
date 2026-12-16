# LMS — Learning Management System

A RESTful learning management system built with Java and Spring Boot. The application provides student, teacher, group, course and timetable management.

## Technology Stack

- Java 17
- Spring Boot
- Spring MVC
- Spring Data JPA
- Hibernate
- PostgreSQL 17
- Liquibase
- MapStruct
- Lombok
- Jakarta Bean Validation
- Swagger / OpenAPI
- Maven
- Docker and Docker Compose

## Features

- CRUD operations for students, teachers, groups, courses and timetable entries.
- Many-to-many relationships between students and groups.
- Many-to-many relationships between groups and courses.
- Teacher assignment to courses.
- Timetable management with automatic teacher assignment.
- Dynamic filtering using JPA Specifications.
- Pagination and sorting.
- Request validation and centralized exception handling.
- Scheduled cleanup of timetable entries older than one year.
- Database migrations using Liquibase.
- Docker-based deployment.

## Business Rules

- Every student must belong to at least one group.
- A group cannot be deleted if any student would be left without a group.
- Every course must have an assigned teacher.
- A timetable entry can only be created for a course assigned to the selected group.
- The teacher is automatically determined from the selected course when creating or updating a timetable entry.
- The end date must be later than the start date.
- Timetable entries that ended more than one year ago are automatically deleted.

## Database Structure

The database consists of seven application tables:

| Table | Description |
|---|---|
| students | Student information |
| teachers | Teacher information |
| groups | Student groups |
| courses | Courses and assigned teachers |
| student_groups | Student-to-group relationships |
| group_courses | Group-to-course relationships |
| timetable | Scheduled lessons |

Database schema management is handled by Liquibase.

## Application Architecture

The application follows a layered architecture:

```text
Controller
    ↓
Service
    ↓
Repository
    ↓
PostgreSQL
```

DTOs are used for API requests and responses. MapStruct handles conversions between entities and DTOs.

## Running with Docker

### Prerequisites

- Docker
- Docker Compose

Create a `.env` file in the project root:

```dotenv
DB_PASSWORD=your_database_password
```

For an existing database, use its current password.

Build and start the application:

```bash
docker compose up --build -d
```

Check container status:

```bash
docker compose ps
```

View application logs:

```bash
docker compose logs -f app
```

Stop the application:

```bash
docker compose down
```

Database data is stored in a persistent Docker volume.

## API Documentation

Swagger UI:

http://localhost:8080/swagger-ui/index.html

OpenAPI specification:

http://localhost:8080/v3/api-docs

## REST API

| Method | Endpoint | Description |
|---|---|---|
| GET | /api/v1/students | List students |
| GET | /api/v1/teachers | List teachers |
| GET | /api/v1/groups | List groups |
| GET | /api/v1/courses | List courses |
| GET | /api/v1/timetable | List timetable entries |

Each resource supports standard CRUD operations.

### Group Course Management

| Method | Endpoint | Description |
|---|---|---|
| GET | /api/v1/groups/{groupId}/courses | Get assigned courses |
| PUT | /api/v1/groups/{groupId}/courses/{courseId} | Assign a course |
| DELETE | /api/v1/groups/{groupId}/courses/{courseId} | Remove a course assignment |

### Timetable Filtering

Get timetable entries for a group:

```http
GET /api/v1/timetable?groupId=1
```

Get timetable entries for a teacher:

```http
GET /api/v1/timetable?teacherId=1
```

Filter by course:

```http
GET /api/v1/timetable?courseId=1
```

Pagination:

```http
GET /api/v1/timetable?page=0&size=20
```

### Create a Timetable Entry

```http
POST /api/v1/timetable
Content-Type: application/json
```

```json
{
  "groupId": 1,
  "courseId": 2,
  "startDate": "2026-12-20T10:00:00+03:00",
  "endDate": "2026-12-20T11:30:00+03:00"
}
```

The teacher is assigned automatically based on the selected course.

## Scheduled Tasks

The timetable cleanup task runs daily at 03:00 UTC and removes entries that ended more than one year ago.

## Configuration

The application supports two configuration modes:

- Default — local development.
- Docker — containerized deployment.

The Docker profile is activated through the `SPRING_PROFILES_ACTIVE` environment variable.

## Project Status

Core functionality and Docker deployment are implemented and manually tested.

Integration tests are planned after mentor review.

## Purpose

This project was deve   loped as an educational application to practice Java, Spring Boot, relational database design, REST API development and Docker deployment.

## Testing

The application includes 79 automated tests covering application context initialization, REST API endpoints, business rules, database persistence, and scheduled timetable cleanup.

### Testing stack

- JUnit 5
- Spring Boot Test
- Testcontainers
- PostgreSQL
- RestTemplate
- AssertJ

Integration tests use a real PostgreSQL database running in an isolated Docker container. HTTP requests are executed against a running Spring Boot application using a random port.

Tests do not use mocks. Test data is prepared and cleaned up independently.

### Test coverage

| Test class | Tests |
|---|---:|
| Application context | 1 |
| Teacher integration | 9 |
| Group integration | 13 |
| Student integration | 15 |
| Course integration | 14 |
| Timetable integration | 22 |
| Timetable cleanup scheduler | 5 |
| **Total** | **79** |

### Running tests

Docker must be running before executing the tests.

```bash
./mvnw clean test
```

On Windows:

```powershell
.\mvnw.cmd clean test
```

Testcontainers automatically starts and stops the PostgreSQL test container. A manually configured database is not required.

All 79 tests passed successfully.