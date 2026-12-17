# Architecture
A monolithic REST API with a separate single-page frontend.

```mermaid
flowchart LR
  UI[React pages] --> S[Axios services] -->|JSON| C[Controllers]
  C --> SV[Service interfaces and implementations] --> R[Repositories] --> DB[(PostgreSQL)]
  SV --> M[Mappers and DTOs]
```

- Controllers handle HTTP and validation only. Business rules live in services, which are transactional.
- Entities never leave the service layer; responses are DTO records, so there is no JSON recursion.
- Associations are lazy, `open-in-view` is off, list queries use entity graphs and grouped count queries to avoid N+1.
- Registration, cancellation and event updates lock the event row, so concurrent sign-ups cannot exceed the limit. Venue rows are locked when capacity is checked.
- `GlobalExceptionHandler` returns one error shape: timestamp, status, error, message, path, validationErrors.
- No cascade on any association, so deletions are always explicit.
