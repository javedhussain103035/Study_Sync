# Study Group Finder — Spring Boot Final Year Project

A full-stack REST API built with Spring Boot 3.2 for students to discover, create, and join study groups. Features JWT authentication, WebSocket chat, email reminders, and a ratings leaderboard.

---

## Tech Stack

| Layer | Technology |
|---|---|
| Framework | Spring Boot 3.2 |
| Security | Spring Security + JWT (jjwt 0.11.5) |
| Database | H2 (dev) / MySQL (prod) |
| ORM | Spring Data JPA / Hibernate |
| Real-time | WebSocket + STOMP |
| Email | Spring Mail (Gmail SMTP) |
| Docs | Springdoc OpenAPI / Swagger UI |
| Build | Maven |
| Java | Java 21 |

---

## Project Structure

```
src/main/java/com/studygroup/
├── StudyGroupFinderApplication.java   ← Main class
├── config/
│   ├── DataSeeder.java                ← Demo data on startup
│   ├── SwaggerConfig.java             ← OpenAPI / Swagger setup
│   └── WebSocketConfig.java           ← STOMP WebSocket config
├── controller/
│   ├── AuthController.java            ← POST /api/auth/register, /login
│   ├── StudyGroupController.java      ← /api/groups/**
│   ├── SessionController.java         ← /api/sessions/**
│   ├── RatingController.java          ← /api/ratings/**
│   ├── ChatController.java            ← /api/chat/** + WebSocket
│   └── UserController.java            ← /api/users/**
├── dto/
│   └── Dto.java                       ← All request/response DTOs
├── entity/
│   ├── User.java
│   ├── StudyGroup.java
│   ├── GroupMember.java
│   ├── Session.java
│   ├── Rating.java
│   └── ChatMessage.java
├── exception/
│   ├── GlobalExceptionHandler.java
│   ├── ResourceNotFoundException.java
│   ├── BadRequestException.java
│   └── UnauthorizedException.java
├── repository/
│   ├── UserRepository.java
│   ├── StudyGroupRepository.java
│   ├── GroupMemberRepository.java
│   ├── SessionRepository.java
│   ├── RatingRepository.java
│   └── ChatMessageRepository.java
├── security/
│   ├── JwtUtil.java                   ← Token generation & validation
│   └── SecurityConfig.java            ← Filter chain, UserDetailsService
└── service/
    ├── AuthService.java
    ├── StudyGroupService.java
    ├── SessionService.java             ← Includes @Scheduled reminders
    ├── RatingService.java
    └── ChatService.java
```

---

## Quick Start (H2 in-memory — works out of the box)

### Prerequisites
- Java 21+
- Maven 3.8+

### Run

```bash
# Clone / unzip the project
cd study-group-finder

# Run directly
mvn spring-boot:run

# Or build and run the JAR
mvn clean package -DskipTests
java -jar target/study-group-finder-1.0.0.jar
```

App starts on **http://localhost:8080**

### What loads automatically

Demo users are seeded on first startup:

| Name | Email | Password |
|---|---|---|
| Alice Johnson | alice@example.com | password123 |
| Bob Smith | bob@example.com | password123 |
| Carol White | carol@example.com | password123 |

3 study groups, sessions, and ratings are also pre-loaded.

---

## Key URLs

| URL | Description |
|---|---|
| http://localhost:8080/swagger-ui.html | Interactive API docs |
| http://localhost:8080/h2-console | H2 database browser |
| http://localhost:8080/api/auth/register | Register endpoint |
| http://localhost:8080/api/auth/login | Login endpoint |

**H2 Console settings:**
- JDBC URL: `jdbc:h2:mem:studygroupdb`
- Username: `sa`
- Password: *(leave blank)*

---

## API Reference

### Authentication

```http
POST /api/auth/register
Content-Type: application/json

{
  "name": "John Doe",
  "email": "john@example.com",
  "password": "secret123",
  "department": "Computer Science",
  "bio": "Love coding!"
}
```

```http
POST /api/auth/login
Content-Type: application/json

{
  "email": "alice@example.com",
  "password": "password123"
}
```

Response:
```json
{
  "token": "eyJhbGci...",
  "email": "alice@example.com",
  "name": "Alice Johnson",
  "userId": 1
}
```

Use the token in subsequent requests:
```
Authorization: Bearer eyJhbGci...
```

---

### Study Groups

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| GET | /api/groups | No | List/search all groups |
| GET | /api/groups/{id} | No | Get group details |
| POST | /api/groups | Yes | Create a group |
| PUT | /api/groups/{id} | Yes (creator) | Update a group |
| DELETE | /api/groups/{id} | Yes (creator) | Delete a group |
| POST | /api/groups/{id}/join | Yes | Join a group |
| POST | /api/groups/{id}/leave | Yes | Leave a group |
| GET | /api/groups/{id}/members | No | Get group members |
| GET | /api/groups/my | Yes | My joined groups |
| GET | /api/groups/leaderboard | No | Top-rated groups |

**Search groups:**
```
GET /api/groups?subject=algorithms&isOnline=false&status=OPEN
```

**Create group:**
```http
POST /api/groups
Authorization: Bearer <token>

{
  "name": "DSA Warriors",
  "subject": "Data Structures & Algorithms",
  "description": "Daily LeetCode practice",
  "location": "Library Room 3",
  "isOnline": false,
  "maxMembers": 8
}
```

---

### Sessions

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| POST | /api/sessions | Yes (creator) | Schedule a session |
| GET | /api/sessions/group/{groupId} | No | Get group sessions |
| PATCH | /api/sessions/{id}/cancel | Yes (creator) | Cancel a session |

**Schedule a session:**
```http
POST /api/sessions
Authorization: Bearer <token>

{
  "groupId": 1,
  "scheduledAt": "2026-03-15T18:00:00",
  "durationMinutes": 90,
  "topic": "Trees and Graphs",
  "meetLink": "https://meet.google.com/abc-def-ghi"
}
```

Email reminders are sent automatically **1 hour before** each session via Spring Scheduler.

---

### Ratings

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| POST | /api/ratings | Yes (member) | Rate a group (1-5 stars) |
| GET | /api/ratings/group/{groupId} | No | Get all ratings |
| GET | /api/ratings/group/{groupId}/average | No | Average rating |

```http
POST /api/ratings
Authorization: Bearer <token>

{
  "groupId": 1,
  "score": 5,
  "comment": "Amazing study sessions!"
}
```

---

### Chat (REST)

```http
GET /api/chat/group/{groupId}?limit=50
Authorization: Bearer <token>
```

---

### WebSocket Chat

Connect with STOMP/SockJS at `ws://localhost:8080/ws`

**Subscribe to group messages:**
```javascript
stompClient.subscribe('/topic/group/1', (message) => {
    const msg = JSON.parse(message.body);
    console.log(msg.senderName + ': ' + msg.content);
});
```

**Send a message:**
```javascript
stompClient.send('/app/chat.send', {}, JSON.stringify({
    groupId: 1,
    content: 'Hello everyone!',
    senderEmail: 'alice@example.com',
    type: 'CHAT'
}));
```

**Join notification:**
```javascript
stompClient.send('/app/chat.join', {}, JSON.stringify({
    groupId: 1,
    senderEmail: 'alice@example.com'
}));
```

---

## Switch to MySQL (Production)

1. Create the database:
```sql
CREATE DATABASE studygroupdb;
```

2. In `application.properties`, comment out H2 and uncomment MySQL:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/studygroupdb?createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=yourpassword
spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect
spring.jpa.hibernate.ddl-auto=update
```

3. Comment out H2 config:
```properties
# spring.datasource.url=jdbc:h2:mem:studygroupdb...
# spring.h2.console.enabled=true
```

---

## Email Configuration (Gmail)

1. Enable 2FA on your Gmail account
2. Generate an App Password: Google Account → Security → App Passwords
3. Update `application.properties`:
```properties
spring.mail.username=your-gmail@gmail.com
spring.mail.password=your-16-char-app-password
```

> If you skip email config, the app still works — email failures are caught and logged as warnings.

---

## Docker

```bash
# Build image
docker build -t study-group-finder .

# Run with H2
docker run -p 8080:8080 study-group-finder

# Run with MySQL
docker run -p 8080:8080 \
  -e SPRING_DATASOURCE_URL=jdbc:mysql://host.docker.internal:3306/studygroupdb \
  -e SPRING_DATASOURCE_USERNAME=root \
  -e SPRING_DATASOURCE_PASSWORD=yourpassword \
  study-group-finder
```

---

## Running Tests

```bash
mvn test
```

Tests cover:
- Group creation validation
- Join group business rules (already member, group full)
- Delete authorization (only creator)
- Not found exception handling

---

## Features Summary

- JWT-based stateless authentication
- Role-based access (STUDENT / ADMIN)
- Study group CRUD with capacity management
- Subject, location, and online/offline filtering
- Automatic status updates (OPEN → FULL)
- Session scheduling with meet link support
- Automated email reminders via Spring Scheduler (every 15 min check)
- 5-star rating system with duplicate prevention
- Rating-based leaderboard
- Real-time group chat via WebSocket/STOMP
- Chat history persistence with pagination
- Join/leave event notifications in chat
- Global exception handling with clean error responses
- Swagger UI for interactive API testing
- H2 console for database inspection
- Demo data auto-seeded on startup
