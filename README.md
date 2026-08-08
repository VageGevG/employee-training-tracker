# Employee Training Tracker

A web application for managing employee training assignments. Administrators can manage employees, training courses, assign courses, record completion status, and view employees with their assigned courses.

---

## Technology Stack

| Technology       | Version / Notes                          |
|------------------|------------------------------------------|
| Java             | 17                                       |
| Spring Boot      | 3.3.5                                    |
| Spring MVC       | Bundled with Spring Boot                 |
| Spring Data JPA  | Bundled with Spring Boot                 |
| Hibernate        | 6.5.3.Final                              |
| JSF / Jakarta Faces | JoinFaces 5.3.3 (Jakarta EE namespace) |
| PrimeFaces       | 14.0.7                                   |
| MySQL            | 8.0 (MySQL Connector/J)                  |
| Liquibase        | 4.27.0 (YAML changelogs)                 |
| Maven            | 3.9+                                     |
| Docker           | Multi-stage Dockerfile + Compose         |
| JUnit            | 5 (via spring-boot-starter-test)         |
| Mockito          | Bundled with Boot test starter           |
| AssertJ          | 3.25.3                                   |
| Lombok           | (optional, not used on entities)         |
| H2               | Test scope (in-memory for CI)            |

---

## Architecture

```
JSF UI / PrimeFaces pages
         ↓
Backing Beans (@ViewScoped, Spring-managed)
         ↓
Service Layer (@Transactional, business rules)
         ↓
Repository Layer (Spring Data JPA)
         ↓
JPA / Hibernate
         ↓
MySQL 8.x (production) / H2 (test)
```

### Package structure

```
com.example.trainingtracker
├── config              — Spring / JSF configuration
├── domain
│   ├── entity          — JPA entities
│   └── enums           — TrainingStatus enum
├── repository          — Spring Data repositories
├── service             — Service interfaces
├── service.impl        — Service implementations
├── web
│   ├── bean            — JSF backing beans
│   └── converter       — JSF converters
└── exception           — Business exceptions
```

---

## Main Domain Entities and Relationships

### Employee
- `id` (auto-generated)
- `firstName` (required, not blank)
- `lastName` (required, not blank)
- `email` (required, valid format, **unique**)
- `hireDate` (required, `LocalDate`)
- `active` (boolean flag)

### TrainingCourse
- `id` (auto-generated)
- `name` (required, **unique**)
- `description` (optional, TEXT)
- `dueDays` (required, must be > 0 — number of calendar days to complete after assignment)
- `active` (boolean flag)

### EmployeeTraining (join entity)
- `id` (auto-generated)
- `employee` (`@ManyToOne` → Employee)
- `trainingCourse` (`@ManyToOne` → TrainingCourse)
- `assignedDate` (auto-set on assignment)
- `dueDate` (auto-calculated = assignedDate + dueDays)
- `completedDate` (set on completion)
- `status` (`TrainingStatus` enum, stored as VARCHAR)

### TrainingStatus Enum
- `ASSIGNED` — newly assigned
- `IN_PROGRESS` — explicitly marked in-progress
- `COMPLETED` — marked as completed
- `OVERDUE` — calculated dynamically, not persisted directly

---

## Business Rules

### Unique employee email
Enforced in the service layer with a clear `DuplicateEmailException`. The database also has a `UNIQUE` constraint on `email`.

### Unique course name
Enforced in the service layer with `DuplicateCourseNameException`. The database has a `UNIQUE` constraint on `name`.

### Due date calculation
`dueDate = assignedDate + trainingCourse.dueDays`. The user never enters the due date manually — it is always calculated automatically by [`EmployeeTrainingServiceImpl`](src/main/java/com/example/trainingtracker/service/impl/EmployeeTrainingServiceImpl.java).

### Duplicate assignment prevention
An employee cannot have the same active training assignment more than once. "Active" = not COMPLETED. The check is done in the service layer; if a completed assignment exists for the same employee + course, it is allowed to be re-assigned (creates a new record). The [`EmployeeTrainingRepository`](src/main/java/com/example/trainingtracker/repository/EmployeeTrainingRepository.java) has a method to look up existing assignments by employee and course.

### Completion behavior
- `status = COMPLETED`
- `completedDate = current date`
- Operation is transactional (`@Transactional`)
- The two fields are updated atomically in [`markCompleted()`](src/main/java/com/example/trainingtracker/service/impl/EmployeeTrainingServiceImpl.java)

### Overdue calculation
An assignment is overdue when:

```
completedDate IS NULL
AND
dueDate.isBefore(LocalDate.now())
```

**Important:** `dueDate.isBefore(currentDate)`, NOT `<=`. An assignment due today is NOT overdue. A completed assignment is never overdue.

The OVERDUE status is **calculated dynamically** rather than persisted. The entity method [`isOverdue()`](src/main/java/com/example/trainingtracker/domain/entity/EmployeeTraining.java) does the calculation, and the UI calls [`getDisplayStatus()`](src/main/java/com/example/trainingtracker/domain/entity/EmployeeTraining.java) which returns `OVERDUE` when the calculation applies but persists the actual stored status.

### Deactivation behavior
Deactivation = soft delete (`active = false`). No physical deletion. Historical data is preserved. The UI distinguishes active and inactive records via styling. Deactivated employees and courses cannot be selected for new assignments.

---

## Prerequisites

### Option A — Local (without Docker)
- Java 17+
- Maven 3.9+
- MySQL 8.0 running locally

### Option B — Docker
- Docker
- Docker Compose

---

## Running Locally

### 1. Create the database

```sql
CREATE DATABASE training_tracker CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 2. Configure connection (if defaults differ)

Edit [`application.yml`](src/main/resources/application.yml) or use environment variables:

```
DB_HOST=localhost
DB_PORT=3306
DB_NAME=training_tracker
DB_USERNAME=root
DB_PASSWORD=yourpassword
```

### 3. Build and run

```bash
mvn clean package -DskipTests
mvn spring-boot:run
```

Or as a single command:

```bash
mvn spring-boot:run
```

### 4. Access the application

Open [http://localhost:8080/](http://localhost:8080/)

---

## Running with Docker

```bash
docker compose up --build
```

To stop:

```bash
docker compose down
```

To stop and remove volumes (reset database):

```bash
docker compose down -v
```

The Docker environment:
- Starts MySQL 8.0 with health check
- Initializes the database and user from environment variables
- Builds the Spring Boot application via multi-stage Dockerfile
- Waits for MySQL to be healthy before starting the app

---

## Database

### MySQL
The application connects to MySQL 8.0. In production mode, connection parameters are externalized via:
- [`application.yml`](src/main/resources/application.yml) — local profile
- [`application-docker.yml`](src/main/resources/application-docker.yml) — Docker profile
- Environment variables: `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD`

### Liquibase Migrations

**Location:** [`src/main/resources/db/changelog/`](src/main/resources/db/changelog/)

```
db/changelog/
├── db.changelog-master.yaml
└── changes/
    ├── 001-create-employee.yaml
    ├── 002-create-training-course.yaml
    └── 003-create-employee-training.yaml
```

**JPA setting:** `spring.jpa.hibernate.ddl-auto=validate` — Hibernate validates entity mappings against the database schema, but Liquibase is solely responsible for schema creation and evolution.

Migrations are executed automatically on application startup by the Liquibase Spring Boot integration.

### Schema Summary

| Table               | Key Constraints                                        |
|---------------------|--------------------------------------------------------|
| `employee`          | PK `id`, UNIQUE `email`, NOT NULL on required columns  |
| `training_course`   | PK `id`, UNIQUE `name`, CHECK `due_days > 0`           |
| `employee_training` | PK `id`, FK `employee_id` → employee, FK `training_course_id` → training_course |

---

## Testing

### Run all tests

```bash
mvn clean test
```

### Test structure

| Test file                         | Type   | What it tests                                    |
|-----------------------------------|--------|--------------------------------------------------|
| `ApplicationTests`                | Spring | Context loads with H2 in-memory database         |
| `EmployeeServiceImplTest`         | Unit   | Create, duplicate email, update, not found, deactivate |
| `TrainingCourseServiceImplTest`   | Unit   | Create, duplicate name, min dueDays, update, not found, deactivate |
| `EmployeeTrainingServiceImplTest` | Unit   | Assign one/multiple, inactive employee/course, duplicate, re-assign completed, mark completed, mark in-progress, overdue calculation |

**Total: 25 tests** (24 business logic + 1 context load).

Unit tests use **Mockito** to mock repositories and **AssertJ** for fluent assertions. The Spring context test uses **H2** in-memory database with `@ActiveProfiles("test")`.

### Testcontainers
Testcontainers is declared in [`pom.xml`](pom.xml) as a dependency and is available for writing integration tests against a real MySQL database. The current test suite uses H2 for lightweight CI-friendly context loading.

---

## Application URL

```
http://localhost:8080/
```

JSF pages:

| Page                      | URL                        |
|---------------------------|----------------------------|
| Employees                 | `/employees.xhtml`         |
| Training Courses          | `/courses.xhtml`           |
| Assign Training           | `/assign.xhtml`            |
| Employee Training (view)  | `/training.xhtml`          |

The root path `/` redirects to `/employees.xhtml`.

---

## Project Structure

```
employee-training-tracker/
│
├── src/
│   ├── main/
│   │   ├── java/com/example/trainingtracker/
│   │   │   ├── TrainingTrackerApplication.java
│   │   │   ├── config/
│   │   │   ├── domain/
│   │   │   │   ├── entity/
│   │   │   │   │   ├── Employee.java
│   │   │   │   │   ├── TrainingCourse.java
│   │   │   │   │   └── EmployeeTraining.java
│   │   │   │   └── enums/
│   │   │   │       └── TrainingStatus.java
│   │   │   ├── exception/
│   │   │   │   ├── BusinessException.java
│   │   │   │   ├── DuplicateEmailException.java
│   │   │   │   ├── DuplicateCourseNameException.java
│   │   │   │   ├── DuplicateTrainingAssignmentException.java
│   │   │   │   ├── EmployeeNotFoundException.java
│   │   │   │   ├── TrainingCourseNotFoundException.java
│   │   │   │   ├── InactiveEmployeeException.java
│   │   │   │   └── InactiveTrainingCourseException.java
│   │   │   ├── repository/
│   │   │   │   ├── EmployeeRepository.java
│   │   │   │   ├── TrainingCourseRepository.java
│   │   │   │   └── EmployeeTrainingRepository.java
│   │   │   ├── service/
│   │   │   │   ├── EmployeeService.java
│   │   │   │   ├── TrainingCourseService.java
│   │   │   │   └── EmployeeTrainingService.java
│   │   │   ├── service/impl/
│   │   │   │   ├── EmployeeServiceImpl.java
│   │   │   │   ├── TrainingCourseServiceImpl.java
│   │   │   │   └── EmployeeTrainingServiceImpl.java
│   │   │   └── web/
│   │   │       ├── bean/
│   │   │       │   ├── EmployeeBean.java
│   │   │       │   ├── CourseBean.java
│   │   │       │   ├── AssignTrainingBean.java
│   │   │       │   └── EmployeeTrainingBean.java
│   │   │       └── converter/
│   │   │           ├── EmployeeConverter.java
│   │   │           └── TrainingCourseConverter.java
│   │   └── resources/
│   │       ├── application.yml
│   │       ├── application-docker.yml
│   │       ├── META-INF/resources/
│   │       │   ├── layout.xhtml
│   │       │   ├── employees.xhtml
│   │       │   ├── courses.xhtml
│   │       │   ├── assign.xhtml
│   │       │   └── training.xhtml
│   │       └── db/changelog/
│   │           ├── db.changelog-master.yaml
│   │           └── changes/
│   │               ├── 001-create-employee.yaml
│   │               ├── 002-create-training-course.yaml
│   │               └── 003-create-employee-training.yaml
│   │
│   └── test/
│       ├── java/com/example/trainingtracker/
│       │   ├── TrainingTrackerApplicationTests.java
│       │   └── service/impl/
│       │       ├── EmployeeServiceImplTest.java
│       │       ├── TrainingCourseServiceImplTest.java
│       │       └── EmployeeTrainingServiceImplTest.java
│       └── resources/
│           └── application-test.yml
│
├── Dockerfile
├── docker-compose.yml
├── .env.example
├── .gitignore
├── pom.xml
└── README.md
```

---

## Assumptions

1. **Only active employees can receive new assignments.** Deactivated employees are not listed in the assignment dropdown.

2. **Only active courses are selectable for assignment.** Deactivated courses are filtered out.

3. **Deactivation is soft deactivation.** Setting `active = false` preserves all historical training records. Deactivated records remain visible in lists but are styled differently.

4. **OVERDUE status is calculated dynamically.** The `OVERDUE` value is not persisted in the database. The entity method `getDisplayStatus()` returns `OVERDUE` when `completedDate == null && dueDate.isBefore(LocalDate.now())`, but the stored `status` field remains `ASSIGNED` or `IN_PROGRESS`. This avoids needing scheduled jobs.

5. **Re-assignment of a previously completed course is allowed.** If an employee has COMPLETED a course, they can be re-assigned the same course — this creates a new `EmployeeTraining` record. Only non-COMPLETED duplicates are blocked.

6. **IN_PROGRESS is an explicit user action.** Users can mark an `ASSIGNED` assignment as `IN_PROGRESS` via a button on the training page. There is no automated transition to `IN_PROGRESS`.

7. **No authentication/authorization.** The application is treated as an internal administrator tool. Security is assumed to be handled externally if needed.

8. **Time zone.** The application uses `LocalDate` for all dates (hireDate, assignedDate, dueDate, completedDate). The server's JVM time zone determines "today" for business rule calculations.

9. **Page navigation.** The root URL `/` uses PrimeFaces to show the employees page. Navigation links are available on all pages via the layout template.

---

## Known Issues

No known incomplete features at the time of submission.
