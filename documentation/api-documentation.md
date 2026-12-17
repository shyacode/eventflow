# API reference
Base URL `http://localhost:8080/api`. Try every call in Swagger UI (`/swagger-ui.html`).

Codes: 200 OK, 201 created, 204 deleted, 400 invalid input or unknown referenced id, 404 not found,
409 duplicate or business rule, 500 unexpected.

Paged calls take `page` (from 0), `size` (1-100), `sortBy`, `sortDirection` and return
`{content, page, size, totalElements, totalPages, first, last}`.

## Events `/events`
| Method and path | Purpose |
|---|---|
| POST `/` , GET `/` , GET/PUT/DELETE `/{id}` | CRUD |
| GET `/page` | paged; optional `keyword`, `status`, `category` |
| GET `/organizer/{organizerId}`, `/venue/{venueId}`, `/attendee/{attendeeId}`, `/location/{location}` | relationship queries (attendee = confirmed) |
| GET `/search?keyword=`, `/status/{status}`, `/category/{category}`, `/categories` | search and filters |

## Organizers `/organizers`, Venues `/venues`, Attendees `/attendees`
| Method and path | Purpose |
|---|---|
| POST `/`, GET `/`, GET/PUT/DELETE `/{id}` | CRUD |
| GET `/page` | paged; optional `keyword` |
| GET `/{id}/events` | related events |
| GET `/organizers/email/{email}`, `/attendees/email/{email}`, `/venues/location/{location}` | lookups |

## Registrations `/registrations`
| Method and path | Purpose |
|---|---|
| POST `/` | register (confirmed or waitlisted) |
| GET `/` | paged; optional `status`, `keyword` |
| GET `/{id}`, `/event/{eventId}`, `/attendee/{attendeeId}` | lookups (lists are paged) |
| PATCH `/{id}/cancel` | cancel and promote from waitlist |
| DELETE `/{id}` | only when cancelled |

## Other
GET `/analytics/dashboard`, GET `/health`.

## Example
```json
POST /api/events
{"title":"AI Summit","description":"Talks","eventDate":"2027-03-15T10:00:00","category":"Technology",
 "status":"UPCOMING","registrationLimit":150,"organizerId":1,"venueId":1}
```
```json
{"timestamp":"2027-01-01T10:00:00Z","status":400,"error":"Bad Request","message":"Validation failed",
 "path":"/api/events","validationErrors":{"title":"must not be blank"}}
```
