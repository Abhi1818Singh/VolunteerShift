# Volunteer Shift Hub

Volunteer Shift Hub is a Spring Boot REST API that helps community organizations manage organizer profiles and volunteer shift listings.

## Tech Stack

- Java 17+
- Spring Boot
- Spring Data JPA
- H2 Database
- Maven

## Features

- Create, view, and update organizer profiles
- Create, view, and update volunteer shift listings
- Search profiles and shifts by cause tags
- Find shifts belonging to an organizer
- Support full updates using PUT and partial updates using PATCH
- Validate input and prevent duplicate organizer emails
- Persist records across application restarts

## Project Structure

The application uses a layered architecture:

- **Controllers** — Handle HTTP requests and responses
- **Services** — Implement business logic and validation
- **Repositories** — Access the database using Spring Data JPA
- **Entities** — Represent persisted records
- **DTOs** — Define request and response formats

Base package: `edu.sst.volunteershifthub`

## Getting Started

### Prerequisites

- Java 17 or newer
- Git

### Clone the Repository

git clone https://github.com/Abhi1818Singh/VolunteerShift.git
cd VolunteerShift

### Run the Application

./mvnw spring-boot:run

On Windows, use `mvnw.cmd` instead of `./mvnw`.

The application runs at `http://localhost:8080`.

## API Endpoints

| Method | Endpoint | Description |
| --- | --- | --- |
| POST | `/api/profiles` | Create an organizer profile |
| GET | `/api/profiles` | List all organizer profiles |
| GET | `/api/profiles/{id}` | Retrieve an organizer profile |
| PUT | `/api/profiles/{id}` | Replace an organizer profile |
| PATCH | `/api/profiles/{id}` | Partially update an organizer profile |
| GET | `/api/profiles/search?tag=environment` | Search profiles by tag |
| POST | `/api/listings` | Create a volunteer shift |
| GET | `/api/listings` | List all volunteer shifts |
| GET | `/api/listings/{id}` | Retrieve a volunteer shift |
| PUT | `/api/listings/{id}` | Replace a volunteer shift |
| PATCH | `/api/listings/{id}` | Partially update a volunteer shift |
| GET | `/api/listings/search?tag=cleanup` | Search shifts by tag |
| GET | `/api/listings/by-owner/{ownerId}` | Find shifts belonging to an organizer |

## Database

The application uses a file-backed H2 relational database. Records are stored in the local `data/` directory and remain available after restarting the application from the same working directory.

Database configuration is available in:

`src/main/resources/application.properties`

## Update and Validation Rules

- POST and PUT require all editable fields.
- PATCH updates only supplied non-null fields.
- Explicit null values in PATCH leave existing values unchanged.
- Organizer emails must be unique, regardless of case.
- Each shift must reference an existing organizer.
- Tag searches match complete tags without regard to case.

## Response Status Codes

| Status | Meaning |
| --- | --- |
| 200 | Successful read or update |
| 201 | Record created |
| 400 | Invalid input |
| 404 | Record or organizer not found |
| 409 | Organizer email already exists |

## Testing

Run the build and integration tests:

./mvnw clean verify

Verify persistence across a full application restart:

python3 scripts/verify_restart.py

Additional verification steps are available in `docs/lab02-verification.md`.

## Future Scope

- Event publishing
- Volunteer sign-ups
- Shift capacity management
- Cancellations and notifications
- Authentication and role-based access

## Lab 03 updates

Collection endpoints support database pagination with `page` (default `0`) and `size` (default `10`, from 1 to 100). Responses include `content`, `page`, `size`, `totalElements`, `totalPages`, `first`, and `last`; records are ordered by ID. Example: `GET /api/listings/search?tag=cleanup&page=0&size=10`. Request DTOs and query/path parameters are validated. Errors use a consistent JSON shape with `status`, `message`, `path`, and `errors`.
