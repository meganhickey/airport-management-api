# Airport Management System — Backend API

## Overview

A Spring Boot REST API developed for the Semester 4 Final Sprint at Keyin College.

The system manages cities, airports, airlines, aircraft, gates and flight schedules. It connects to a React frontend and uses MySQL for persistent data storage.

## Contributors

- Megan Hickey
- Victoria Leigh Smith

## Technologies

- Java 21
- Spring Boot 3.5.6
- Spring Data JPA
- Hibernate
- MySQL
- Maven
- Docker
- JUnit and Mockito
- GitHub Actions
- AWS EC2 and RDS
- Nginx

## Database Entities

| Entity | Relationships |
|--------|---------------|
| City | Associated with airports |
| Airport | Belongs to a city |
| Airline | Associated with aircraft and flights |
| Aircraft | Belongs to an airline |
| Gate | Belongs to an airport |
| Flight | Associated with an airline, aircraft, origin airport, destination airport and gates |

## API Endpoints

All six entities support CRUD operations.

| Entity | Base Endpoint |
|--------|---------------|
| City | /api/cities |
| Airport | /api/airports |
| Airline | /api/airlines |
| Aircraft | /api/aircraft |
| Gate | /api/gates |
| Flight | /api/flights |

### Supported HTTP Methods

| Method | Operation |
|--------|-----------|
| GET | Retrieve all records |
| GET /{id} | Retrieve a specific record |
| POST | Create a record |
| PUT /{id} | Update a record |
| DELETE /{id} | Delete a record |

### Additional Endpoints

- GET /api/flights/arrivals/{airportId}
- GET /api/flights/departures/{airportId}
- GET /api/cities/paged
- GET /api/airports/paged

### Flight Validation

- Arrival time must be after departure time.
- Origin and destination airports must be different.
- Aircraft must belong to the selected airline.
- Assigned gates must belong to the corresponding airports.
- Required flight information must be provided.

## Local Setup

### Requirements

- Java 21
- Docker
- Git

### Clone the Repository

```bash
git clone https://github.com/meganhickey/airport-management-api.git
cd airport-management-api
```

### Configure the Database

Create a MySQL database named airport_management and a dedicated database user with access to that database.

The application uses the following environment variables:

| Variable | Default Value |
|----------|---------------|
| DB_URL | jdbc:mysql://127.0.0.1:3309/airport_management |
| DB_USER | airport_app |
| DB_PASSWORD | Required — no default |

Set the database password in your environment before starting the application.

### Run Locally

```bash
./mvnw spring-boot:run
```

The API will be available at:

http://localhost:8080/api/cities

### Run with Docker

Build the Docker image:

```bash
docker build -t airport-management-api .
```

Create a local environment file named .env containing your database connection details:

```env
DB_URL=jdbc:mysql://airport-db:3306/airport_management
DB_USER=airport_app
DB_PASSWORD=your_database_password
```

The database container and API container must be connected to the same Docker network.

```bash
docker run -d \
  --name airport-api \
  --network airport-network \
  --env-file .env \
  -p 127.0.0.1:8080:8080 \
  airport-management-api
```

Do not commit database credentials or environment files to GitHub.

## Testing

Unit tests were developed using JUnit and Mockito to verify service functionality, CRUD operations and business validation.

Run the tests using:

```bash
./mvnw test
```

An H2 in-memory database is used for application context testing.

GitHub Actions provides automated testing.

API endpoints were also manually tested using Postman.

## AWS Deployment

The backend was deployed using AWS Academy Learner Lab.

### Architecture

```text
React Frontend (S3)
        |
      HTTPS
        |
   Elastic IP
        |
   Nginx (EC2)
        |
Spring Boot (Docker)
        |
      MySQL
    (AWS RDS)
```

The backend infrastructure includes:

- Amazon EC2 running Amazon Linux 2023
- Dockerized Spring Boot API
- Private Amazon RDS MySQL database
- Elastic IP for a consistent public address
- Nginx reverse proxy
- HTTPS using Let's Encrypt
- Automatic certificate renewal
- Restricted security group access
- Encrypted database connection
- Persistent database storage

The deployed database contains fictional demonstration data across all six entities, including 20 flight records.

The AWS Learner Lab must be active for the deployed API to be accessible.

Frontend deployment and cross-origin integration are completed separately.

## Frontend Repository

https://github.com/VictoriaLeighSmith/airport-management-ui

## Version Control

GitHub feature branches, pull requests and a shared project board were used to organize development, track individual contributions and manage collaboration.