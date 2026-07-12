# Study Group Finder — Full Stack Project
### Spring Boot + React | Final Year Project

---

## Project Overview

A full-stack web application that allows university students to discover, create, and join study groups. Features real-time chat, session scheduling with email reminders, and a ratings leaderboard.

---

## Architecture

```
study-group-finder-FULL/
├── backend/          ← Spring Boot 3.2 REST API
│   ├── src/
│   │   ├── main/java/com/studygroup/
│   │   │   ├── config/        (CORS, WebSocket, Swagger, DataSeeder)
│   │   │   ├── controller/    (Auth, Groups, Sessions, Ratings, Chat, Users)
│   │   │   ├── dto/           (All request/response DTOs)
│   │   │   ├── entity/        (User, StudyGroup, GroupMember, Session, Rating, ChatMessage)
│   │   │   ├── exception/     (GlobalExceptionHandler + custom exceptions)
│   │   │   ├── repository/    (JPA repositories)
│   │   │   ├── security/      (JWT filter, UserDetailsService, SecurityConfig)
│   │   │   └── service/       (Business logic layer)
│   │   └── test/              (Unit + Integration tests)
│   ├── pom.xml
│   └── Dockerfile
│
└── frontend/         ← React 18 SPA
    ├── src/
    │   ├── pages/     (Login, Register, Groups, GroupDetail, Profile, Leaderboard)
    │   ├── components/(Sidebar layout)
    │   ├── context/   (AuthContext, ToastContext)
    │   └── services/  (Axios API client)
    └── package.json
```

---

## Quick Start

### 1. Start the Backend

```bash
cd backend
mvn spring-boot:run
```

- Runs on **http://localhost:8080**
- Uses H2 in-memory DB (no setup needed)
- Demo data seeded automatically on first start

### 2. Start the Frontend

```bash
cd frontend
npm install
npm start
```

- Opens at **http://localhost:3000**
- Proxies `/api` and `/ws` calls to the backend automatically

---

## Demo Login Credentials

| Name | Email | Password |
|---|---|---|
| Alice Johnson | alice@example.com | password123 |
| Bob Smith | bob@example.com | password123 |
| Carol White | carol@example.com | password123 |

---

## Key URLs (after starting backend)

| URL | Purpose |
|---|---|
| http://localhost:3000 | React frontend |
| http://localhost:8080/swagger-ui.html | Interactive API docs |
| http://localhost:8080/h2-console | Database browser |

**H2 settings:** URL `jdbc:h2:mem:studygroupdb` · User `sa` · Password *(blank)*

---

## Features

### Backend
- JWT stateless authentication (register, login)
- Study group CRUD with auto status management (OPEN → FULL)
- Subject, location, online/offline filtering
- Session scheduling with meet link support
- Automated email reminders via `@Scheduled` (every 15 min check)
- 5-star rating system with duplicate prevention
- Rating-based leaderboard
- Real-time group chat via WebSocket/STOMP
- Chat history persistence with pagination
- User profile update with password change
- Global `@ControllerAdvice` exception handling
- Swagger/OpenAPI documentation
- CORS configured for local dev

### Frontend
- Login / Register with JWT stored in localStorage
- Discover groups with search + filter
- Group detail with 4 tabs: Members · Sessions · Chat · Ratings
- Real-time chat (WebSocket connection, join/leave events)
- Session scheduling form for creators
- Interactive star rating form
- My groups dashboard
- Create group form with online/in-person toggle
- Leaderboard with medals
- Profile page with stats + edit form
- Toast notifications for all actions
- Responsive sidebar (collapses on small screens)

---

## Tech Stack

| Layer | Technology |
|---|---|
| Backend framework | Spring Boot 3.2, Java 21 |
| Security | Spring Security + JWT (jjwt 0.11.5) |
| Database | H2 (dev) / MySQL (prod) |
| ORM | Spring Data JPA / Hibernate |
| Real-time | Spring WebSocket + STOMP |
| Email | Spring Mail (JavaMailSender) |
| Scheduling | Spring `@Scheduled` |
| API Docs | Springdoc OpenAPI / Swagger UI |
| Build tool | Maven 3.8 |
| Frontend | React 18, React Router v6 |
| HTTP client | Axios |
| WebSocket client | @stomp/stompjs + sockjs-client |
| Styling | Custom CSS design system |
| Fonts | Syne + DM Sans (Google Fonts) |

---

## Running Tests

```bash
cd backend
mvn test
```

**Test coverage includes:**
- `StudyGroupServiceTest` — unit tests (join rules, authorization, not-found)
- `AuthServiceTest` — unit tests (register, duplicate email)
- `RatingServiceTest` — unit tests (member check, duplicate rating)
- `AuthIntegrationTest` — full HTTP flow (register → login → protected route)
- `GroupIntegrationTest` — full HTTP flow (create → get → join → delete)

---

## Switch to MySQL (Production)

In `backend/src/main/resources/application.properties`:

1. Comment out H2 section
2. Uncomment MySQL section and fill in your credentials:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/studygroupdb?createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=yourpassword
spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect
spring.jpa.hibernate.ddl-auto=update
```

---

## Docker (Full Stack)

```bash
# From the project root
cd backend
docker-compose up --build
```

This starts MySQL + Spring Boot together. Frontend still runs separately with `npm start`.

---

## Email Configuration

1. Enable 2FA on Gmail → generate an App Password
2. Update `application.properties`:
```properties
spring.mail.username=your-gmail@gmail.com
spring.mail.password=your-16-char-app-password
```

If skipped, the app still works — email failures are caught and logged as warnings only.
