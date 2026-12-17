# EventFlow

Event management system: Spring Boot 3 (Java 21) + PostgreSQL backend, React (Vite) frontend.

## Build status (read this first)
| Part | Status when this project was packaged |
|---|---|
| Frontend tests (8) and production build | Passed |
| All pages in a browser, light/dark, desktop/mobile | Checked against a stand-in API with fixed data, not the real backend |
| `schema.sql` and `sample-data.sql` | Loaded into PostgreSQL 16 |
| Backend compile and tests | **Not run** (Maven Central was unreachable). Run `mvn verify` first. |

## Folders
- `backend/` REST API: controller, service (interfaces + implementations), repository, entity, dto, mapper, exception, validation, enums, config
- `frontend/` React app: pages, components, services, context, hooks, styles
- `database/` PostgreSQL schema and sample data
- `documentation/` architecture, database design, API reference, ER diagram
- `.github/workflows/ci.yml` builds and tests both parts on GitHub

## Prerequisites
JDK 21, Maven 3.9+, Node.js 22.12+ (or 24), PostgreSQL 14+.

## 1. Database
```bash
psql -U postgres -c "CREATE ROLE eventflow LOGIN PASSWORD 'eventflow';"
psql -U postgres -c "CREATE DATABASE eventflow OWNER eventflow;"
# run these as the eventflow user so it owns the tables
psql -h localhost -U eventflow -d eventflow -f database/schema.sql
psql -h localhost -U eventflow -d eventflow -f database/sample-data.sql
```
Load the sample data once, into empty tables. It is optional.

## 2. Backend
```bash
cd backend
cp .env.example .env      # set DB_PASSWORD (eventflow if you used the commands above)
mvn verify                # compile and test (tests use in-memory H2, no PostgreSQL needed)
mvn spring-boot:run
```
API: http://localhost:8080/api  
Swagger UI: http://localhost:8080/swagger-ui.html

## 3. Frontend
```bash
cd frontend
cp .env.example .env
npm install
npm run dev               # http://localhost:5173
npm test
npm run build
```

## Configuration
| Variable | Default |
|---|---|
| DB_URL | jdbc:postgresql://localhost:5432/eventflow |
| DB_USERNAME / DB_PASSWORD | eventflow / eventflow |
| DDL_AUTO | update (local development only) |
| SERVER_PORT | 8080 |
| CORS_ALLOWED_ORIGINS | http://localhost:5173,http://localhost:4173 |
| VITE_API_BASE_URL (frontend) | http://localhost:8080/api |

For production run with `SPRING_PROFILES_ACTIVE=prod` (schema is only validated) and leave `DDL_AUTO` unset.
To introduce migrations later: add Flyway (`flyway-core` and `flyway-database-postgresql`), move `schema.sql` to
`src/main/resources/db/migration/V1__init.sql`, and set `ddl-auto=validate`.

## Business rules
- Confirmed registrations never exceed the event limit; further sign-ups are **waitlisted** and promoted in order when a seat frees up.
- The event limit cannot exceed venue capacity, and capacity cannot drop below an event's limit.
- One registration per attendee per event; re-registering after cancelling reuses the row.
- Only UPCOMING and ONGOING events accept registrations. An UPCOMING event needs a future date, so change the status of a past event when editing it.
- Events or attendees with active registrations, and organizers or venues with events, cannot be deleted.
- Only cancelled registrations can be deleted.

## Security
No authentication in this version, so do not expose it to the internet. Spring Security can be added in front of `/api/**`.

## Troubleshooting
| Problem | Fix |
|---|---|
| `password authentication failed` | Check `backend/.env`; it is read from the folder you start the app in |
| `permission denied for table` | Tables were created by another user; recreate the database and run the scripts as `eventflow` |
| `relation already exists` or duplicate key while loading data | Load sample data only into empty tables |
| UI says the API is unreachable | Start the backend; check `VITE_API_BASE_URL` and restart `npm run dev` |
| CORS error in the browser | Add the frontend's address to `CORS_ALLOWED_ORIGINS` |
| Port 8080 busy | Set `SERVER_PORT` and update `VITE_API_BASE_URL` |
| `release version 21 not supported` | Point `JAVA_HOME` at JDK 21 |
