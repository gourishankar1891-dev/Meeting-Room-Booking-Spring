# Meeting Room Booking Platform

A full-stack meeting room booking system built with Spring Boot microservices, Spring Data JPA, Hibernate, PostgreSQL, Spring OAuth resource server security, REST APIs, JavaScript, and React.

## Architecture

```text
meeting-room-booking-spring
├── backend
│   ├── api-gateway
│   ├── booking-service
│   ├── common
│   ├── employee-service
│   ├── room-service
│   ├── docker-compose.yml
│   └── init-db.sql
└── frontend
    ├── src
    ├── index.html
    └── package.json
```

## Backend Services

| Service | Port | Responsibility |
| --- | ---: | --- |
| API Gateway | 8084 | Routes frontend requests to backend services |
| Employee Service | 8081 | Manages employee records |
| Room Service | 8082 | Manages meeting rooms and room metadata |
| Booking Service | 8083 | Creates, lists, and cancels bookings |
| Keycloak | 8080 | OAuth/OIDC identity provider for access tokens |
| PostgreSQL | 5432 | Persistent database storage |

## Features

- Microservice-based Spring Boot backend
- REST APIs for employees, rooms, and bookings
- PostgreSQL persistence using Hibernate and Spring Data JPA
- OAuth2 resource server configuration for JWT access tokens
- API gateway routing and CORS configuration
- React dashboard for room, employee, and booking management
- Booking conflict validation for overlapping room reservations
- Docker Compose setup for PostgreSQL and Keycloak

## Prerequisites

- Java 21
- Maven
- Node.js 18 or later
- Docker Desktop

## Start Infrastructure

From the backend directory:

```bash
cd backend
docker compose up -d
```

This starts PostgreSQL and Keycloak. The PostgreSQL container creates these databases:

- `meeting_room_employee`
- `meeting_room_room`
- `meeting_room_booking`

## Configure OAuth

Open Keycloak at:

```text
http://localhost:8080
```

Default admin credentials:

```text
username: admin
password: admin
```

Create a realm named:

```text
meeting-room
```

Then create a client for the frontend and generate an access token. The frontend includes a token field where you can paste the OAuth access token, and it sends that token as a Bearer token to the API gateway.

## Run Backend

Open separate terminals from the `backend` directory.

Run Employee Service:

```bash
mvn -pl employee-service spring-boot:run
```

Run Room Service:

```bash
mvn -pl room-service spring-boot:run
```

Run Booking Service:

```bash
mvn -pl booking-service spring-boot:run
```

Run API Gateway:

```bash
mvn -pl api-gateway spring-boot:run
```

## Run Frontend

From the frontend directory:

```bash
cd frontend
npm install
npm run dev
```

The React app runs at:

```text
http://localhost:5173
```

## REST API Overview

All frontend calls go through the API gateway:

```text
http://localhost:8084
```

### Employees

```http
GET /api/employees
POST /api/employees
GET /api/employees/{employeeCode}
DELETE /api/employees/{id}
```

### Rooms

```http
GET /api/rooms
POST /api/rooms
GET /api/rooms/{roomCode}
DELETE /api/rooms/{id}
```

### Bookings

```http
GET /api/bookings
GET /api/bookings/employee/{employeeCode}
POST /api/bookings
PATCH /api/bookings/{id}/cancel
```

## Example Booking Request

```json
{
  "roomCode": "ROOM-101",
  "employeeCode": "EMP-001",
  "meetingDate": "2026-07-01",
  "startTime": "09:00",
  "endTime": "10:00",
  "purpose": "Sprint planning"
}
```

## Notes

- The backend is configured as OAuth2 resource servers using the Keycloak issuer URI `http://localhost:8080/realms/meeting-room`.
- Services use `spring.jpa.hibernate.ddl-auto=update` for easy local development.
- For production, use database migrations, stronger Keycloak configuration, secrets management, and service discovery.
