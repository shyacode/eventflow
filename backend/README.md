# EventFlow Backend

Spring Boot 3, Java 21, Spring Data JPA, PostgreSQL, and springdoc.

## Setup

Copy the example environment file:

```bash
cp .env.example .env
```

Update `.env` with your local PostgreSQL credentials.

## Run the tests

```bash
mvn verify
```

## Start the backend

```bash
mvn spring-boot:run
```

## API and Documentation

- API base URL: http://localhost:8081/api
- Swagger UI: http://localhost:8081/swagger-ui.html

See the root README for database setup instructions.

## Tests

The project includes service unit tests (Mockito), controller slice tests, validation tests, repository constraint tests, and a full API scenario using H2.