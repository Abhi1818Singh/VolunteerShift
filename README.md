# Volunteer Shift Hub

A Spring Boot REST API for community organizations to publish volunteer events, fill shifts, and keep volunteers informed when schedules change.

> **Current status:** Early milestone — only the **Events** resource is implemented using in-memory storage.

## Tech Stack
- Java 17 (built and tested with JDK 24)
- Spring Boot 4.2.1 (`spring-boot-starter-webmvc`)
- Maven (`./mvnw`)

## Project Structure
```text
src/main/java/com/example/VolunteerShift/
├── VolunteerShiftApplication.java
├── controller/EventController.java
├── dto/
│   ├── CreateEventRequest.java
│   └── EventResponse.java
├── model/
│   ├── Event.java
│   └── EventStatus.java
└── service/EventService.java
```

## Current API Endpoints
Base path: `/api/events`

| Method | Endpoint | Description |
| --- | --- | --- |
| `GET` | `/api/events` | List all events (optional `?cause=cleanup` filter) |
| `GET` | `/api/events/{id}` | Get a single event by ID (`404` if not found) |
| `POST` | `/api/events` | Create a new `DRAFT` event (`201 Created`, `400` if `title` or `cause` is blank) |
| `POST` | `/api/events/{id}/publish` | Move an event from `DRAFT` to `PUBLISHED` (`409` if already published) |

Two sample events are pre-loaded in memory on startup:
1. **Riverside Park Cleanup** (`cleanup`, `PUBLISHED`)
2. **Community Food Drive** (`hunger`, `DRAFT`)

## Getting Started

### Run the app
```bash
./mvnw spring-boot:run
```
*(If `JAVA_HOME` is not set in your terminal, point it to your JDK installation first.)*

### Run tests
```bash
./mvnw test
```

### Example Requests
```bash
# List events
curl http://localhost:8080/api/events

# Filter by cause
curl "http://localhost:8080/api/events?cause=cleanup"

# Create a draft event
curl -X POST http://localhost:8080/api/events \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Beach Cleanup",
    "cause": "cleanup",
    "description": "Saturday morning shoreline cleanup",
    "organizerName": "Eco Club"
  }'

# Publish an event
curl -X POST http://localhost:8080/api/events/2/publish
```

## Planned Features
- Persistent storage with Spring Data JPA
- Shifts, capacity rules, and volunteer sign-ups
- Atomic capacity check (one active sign-up per volunteer per shift)
- Shift cancellation and volunteer notifications
- Validation, consistent error responses, and JWT auth with role/ownership checks
- Integration tests, Docker, CI, and OpenAPI/Postman docs
