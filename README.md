# Stadium Visualizer

A booking platform where customers can see what a seat looks like before they buy it. Instead of a flat seat map with numbers, the goal is a 3D first-person view from the chosen seat in a cinema, theatre or stadium.

Venues are described by a configuration file, and the backend generates every seat from it, so adding a new venue means writing config, not modelling by hand.

> This repository currently contains the **backend**. The 3D viewer and the booking frontend are being built as separate modules by other members of the team.

## Status

| Area | State |
| --- | --- |
| Venues, events, seats | Done |
| Seat generation from venue config | Done |
| Booking with double-booking protection | Done |
| Signup, login, JWT authentication | Done |
| Role-based access (admin-only writes) | Done |
| Interactive API docs (Swagger) | Done |
| Automated tests for the booking rules | Done |
| Frontend and 3D viewer | In progress (other team modules) |

## Tech stack

- Java 21, Spring Boot 4
- Spring Data JPA (Hibernate) with PostgreSQL
- Spring Security with JWT (jjwt) and BCrypt password hashing
- springdoc-openapi (Swagger UI)
- JUnit 5 with an in-memory H2 database for tests
- Maven wrapper included, so no separate Maven install is needed

## Architecture

```
Browser (frontend, 3D viewer)
        |
        |  REST + JSON, Authorization: Bearer <token>
        v
Spring Boot backend
  controller   ->  HTTP endpoints
  service      ->  seat generation from venue config
  security     ->  JWT filter, role checks
  repository   ->  Spring Data JPA
        |
        v
PostgreSQL
```

## Getting started

### Prerequisites

- JDK 21 or newer
- PostgreSQL (tested with 18)
- Git

### 1. Clone

```
git clone https://github.com/Sankyy-14/stadium-visualizer.git
cd stadium-visualizer/backend
```

### 2. Create the database

In `psql`:

```
CREATE DATABASE stadium;
```

### 3. Create your local config

The real database password and the JWT secret live in a file that Git ignores. Copy the template and fill it in (Windows PowerShell):

```
copy src\main\resources\application-local.properties.example src\main\resources\application-local.properties
```

Then edit `application-local.properties`:

```
spring.datasource.username=postgres
spring.datasource.password=YOUR_PASSWORD
app.jwt.secret=YOUR_RANDOM_SECRET
```

Generate a random secret with:

```
$b = New-Object byte[] 48; (New-Object System.Security.Cryptography.RNGCryptoServiceProvider).GetBytes($b); [Convert]::ToBase64String($b)
```

Never commit `application-local.properties`. It is listed in `.gitignore`.

### 4. Run

```
.\mvnw spring-boot:run
```

On macOS or Linux use `./mvnw spring-boot:run`. The app starts on http://localhost:8080 and creates its tables automatically on first start.

- Interactive docs: http://localhost:8080/swagger-ui.html
- Raw OpenAPI definition: http://localhost:8080/v3/api-docs

### 5. Run the tests

```
.\mvnw test
```

Tests run on an in-memory H2 database with their own config, so they need no PostgreSQL and no local secrets.

### Making an admin

Signup always creates a `CUSTOMER`. To create venues, events and seats you need an admin. Promote a user in `psql`, then log in again to get a new token, because the role is stored inside the token:

```
UPDATE users SET role = 'ADMIN' WHERE email = 'you@example.com';
```

## API overview

| Method | Path | Access | Purpose |
| --- | --- | --- | --- |
| POST | `/auth/signup` | Public | Create a customer account |
| POST | `/auth/login` | Public | Log in, returns a JWT |
| GET | `/venues` | Public | List venues |
| GET | `/venues/{id}` | Public | Get one venue |
| POST | `/venues` | Admin | Create a venue |
| GET | `/venues/{venueId}/seats` | Public | List a venue's seats |
| POST | `/venues/{venueId}/seats` | Admin | Create one seat |
| POST | `/venues/{venueId}/seats/generate` | Admin | Generate all seats from the venue config |
| GET | `/venues/{venueId}/events` | Public | List a venue's events |
| POST | `/venues/{venueId}/events` | Admin | Create an event |
| GET | `/events/{eventId}/taken-seats` | Public | Seat IDs already booked for an event |
| POST | `/bookings` | Logged in | Book a seat for an event |

Typical status codes: `400` invalid input, `401` missing or invalid token, `403` not an admin, `404` not found, `409` conflict (for example a seat that is already booked).

## Venue config format

A venue stores a JSON config. The backend reads one entry per tier and ignores any other fields, so the 3D engine can add its own settings to the same file.

```json
{
  "tiers": [
    { "name": "Gold", "priceCategory": "premium", "rows": 2, "seatsPerRow": 5 },
    { "name": "Silver", "priceCategory": "standard", "rows": 3, "seatsPerRow": 6 }
  ]
}
```

`POST /venues/{venueId}/seats/generate` turns this into 28 seats. Rows are labelled `A`, `B`, `C`... from the front and seats are numbered from 1.

Limits: 20 tiers, 26 rows per tier, 200 seats per row, 50,000 seats per venue. Generating a second time for the same venue returns `409`.

## Authentication

1. `POST /auth/login` with `{"email": "...", "password": "..."}` returns `{"token": "..."}`.
2. Send the token on protected requests as `Authorization: Bearer <token>`.
3. Tokens are signed, carry the user id, email and role, and expire after 60 minutes.

Passwords are hashed with BCrypt and never returned by the API.

## Data model

| Table | Key fields |
| --- | --- |
| `users` | name, email (unique), password hash, role |
| `venue` | name, type, city, config JSON |
| `event` | venue, title, start time, base price |
| `seat` | venue, tier, row label, seat number, price category |
| `booking` | user, event, seat, status, created at |

## Design decisions

- **Double bookings are prevented by the database.** `booking` has a unique constraint on (event, seat), so even two simultaneous requests cannot both succeed. The API turns the violation into a `409`.
- **The server decides who is booking.** `POST /bookings` takes the user from the token and ignores any user id in the request body.
- **The role is never accepted from the client.** Signup always creates a customer.
- **Seats are real rows.** Bookings point at a seat id, which keeps the unique rule enforceable and the 2D seat map and 3D view in sync.
- **Secrets stay out of Git.** The database password and JWT secret live in a git-ignored profile file; only a placeholder template is committed.

## Project structure

```
backend/src/main/java/com/stadiumvisualizer/backend/
  config/        security, CORS and OpenAPI configuration
  controller/    REST endpoints
  dto/           request and response shapes
  entity/        JPA entities
  repository/    Spring Data repositories
  security/      JWT creation and request filter
  service/       seat generation
```

## Roadmap

- Seat holds with expiry while a customer checks out
- Live seat availability over WebSocket
- Per-seat view quality score
- 3D first-person seat view and venue generator (frontend modules)
