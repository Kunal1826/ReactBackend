# R.E.A.C.T. — Backend

**R**equests, **E**scalations, **A**nd **C**omplaint **T**racker.

An internal office issue tracking system built with Spring Boot. Employees raise
complaints (broken AC, VPN issues, no milk in pantry...) and admin users track and
resolve them. Emails go out automatically at each step.

## Important concepts

### Auto-allocation (no manual assignment)
Each Category belongs to a Department. When a user picks a category for their issue,
the responsible department is known automatically — no admin action required to
route the issue. Admins can change status (IN_PROGRESS, RESOLVED, CLOSED) but do not
assign issues to individual people.

### Single Location table
Instead of four separate tables for Building/Floor/Wing/ODC, we use ONE `locations`
table where each row has these four as string columns. Simpler and flatter.

## Tech stack

- Java 21, Spring Boot 3.3
- Spring Web, Spring Data JPA, Spring Security (JWT), Spring Mail, Thymeleaf
- MySQL 8
- Lombok, JJWT 0.12

## Concepts used (for your interview)

- REST controllers with `@RestController`, `@GetMapping` / `@PostMapping` etc.
- Service layer with `@Service` and constructor injection
- JPA entities with relationships — `@ManyToOne`, `@Entity`, `@Id`
- JPA repositories — `extends JpaRepository` + derived query methods
- DTOs for requests/responses (entities never leave the service layer)
- Bean validation with `@Valid`, `@NotBlank`, `@Email`, `@NotNull`, `@Size`
- Global exception handling with `@RestControllerAdvice`
- Spring Security with JWT filter (stateless sessions)
- `@PreAuthorize("hasRole('ADMIN')")` for role-based endpoints
- `@Transactional` on write operations
- Thymeleaf templates for HTML emails
- `@PrePersist` / `@PreUpdate` for timestamps

## Project structure

```
src/main/java/com/react/app/
├── ReactApp.java              main Spring Boot class
├── config/
│   └── SecurityConfig.java    Spring Security + JWT filter wiring
├── controller/                REST endpoints
│   ├── AuthController         /api/auth/*
│   ├── IssueController        /api/issues/*
│   ├── LookupController       /api/lookup/*
│   └── DashboardController    /api/dashboard/*
├── service/                   business logic
├── repository/                JpaRepository interfaces
├── entity/                    User, Issue, Location, Category, Department
├── dto/                       request + response objects
├── security/                  JwtService, JwtFilter, CustomUserDetailsService
└── exception/                 ResourceNotFoundException + GlobalExceptionHandler

src/main/resources/
├── application.properties
├── db/data.sql                seed data for lookups
└── templates/emails/          Thymeleaf HTML templates
```

## Setup

### 1. Install prerequisites
- JDK 21
- Maven 3.9+
- MySQL 8 running locally (user `root`, password `root`, port `3306`).
  Change these in `application.properties` if different.

### 2. Create the database
The app auto-creates `react_db` on first run.

### 3. If you had the old project running, drop the old tables

Because the schema changed significantly, old tables won't match. In MySQL Workbench
or CLI:

```sql
USE react_db;
DROP TABLE IF EXISTS issue_comments;
DROP TABLE IF EXISTS issues;
DROP TABLE IF EXISTS users;
DROP TABLE IF EXISTS categories;
DROP TABLE IF EXISTS departments;
DROP TABLE IF EXISTS buildings, floors, wings, odcs;
DROP TABLE IF EXISTS locations;
```

Hibernate will recreate them with the new shape on startup.

### 4. Run the app
```bash
mvn spring-boot:run
```
App starts on **port 8081**: `http://localhost:8081`

On startup:
1. Hibernate creates all tables from entity classes (`ddl-auto=update`)
2. `data.sql` seeds locations / departments / categories

### 5. Create your first user (signup from Postman)

```
POST http://localhost:8081/api/auth/signup
Content-Type: application/json

{
  "name": "Test User",
  "email": "test@example.com",
  "password": "Test@123",
  "employeeId": "EMP-T001",
  "locationId": 2
}
```

That gives you back a token. You're in.

### 6. Create an admin (promote your user via MySQL)

The easiest way for demo purposes:
```sql
USE react_db;
UPDATE users SET role = 'ADMIN' WHERE email = 'test@example.com';
```
Log in again to get a new token with the ADMIN role.

## API endpoints

| Method | Path                          | Access        | Purpose                       |
|--------|-------------------------------|---------------|-------------------------------|
| POST   | /api/auth/signup              | Public        | Register a new user           |
| POST   | /api/auth/login               | Public        | Get a JWT token               |
| GET    | /api/lookup/locations         | Authenticated | List all locations            |
| GET    | /api/lookup/categories        | Authenticated | List all categories           |
| GET    | /api/lookup/departments       | Authenticated | List all departments          |
| POST   | /api/issues                   | Authenticated | Raise a new issue             |
| GET    | /api/issues/my                | Authenticated | List my issues                |
| GET    | /api/issues/{id}              | Owner / Admin | Get one issue                 |
| GET    | /api/issues                   | Admin         | List all issues               |
| PATCH  | /api/issues/{id}/status       | Admin         | Update status + add note      |
| POST   | /api/issues/{id}/reopen       | Reporter      | Reopen a resolved issue       |
| GET    | /api/dashboard/user           | Authenticated | My issue counts by status     |
| GET    | /api/dashboard/admin          | Admin         | Overall counts                |

Issue statuses: `OPEN` → `IN_PROGRESS` → `RESOLVED` → `CLOSED`. Also `REOPENED`.

## Auto-allocation explained

When a user raises an issue, here's what happens:

1. User picks a category (e.g. "Infrastructure") and a location.
2. Issue is saved with `status=OPEN`.
3. The `Category` entity already has a `department` field set via `data.sql`:
   - Infrastructure → Facilities
   - Hardware / Software → IT Support
   - Network → Network Ops
   - Pantry → Housekeeping
   - Security → Security
   - Stationery / Other → Admin
   - HR → HR
4. Admin can see all issues and their department. No manual assignment step.

## Email flow

By default `app.mail.enabled=false` in `application.properties` — emails are logged
but not sent (you can develop without SMTP).

To enable real email (Gmail):
1. Enable 2FA on Google and create an App Password.
2. Set `spring.mail.username` + `spring.mail.password` in `application.properties`.
3. Set `app.mail.enabled=true`.

Emails are sent on: issue created, status changed, issue resolved.
