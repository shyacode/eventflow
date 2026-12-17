# ER diagram
```mermaid
erDiagram
  ORGANIZERS ||--o{ EVENTS : organizes
  VENUES ||--o{ EVENTS : hosts
  EVENTS ||--o{ REGISTRATIONS : has
  ATTENDEES ||--o{ REGISTRATIONS : makes
  ORGANIZERS { bigint id PK
    string name
    string email UK
    string organization
    string phone
    timestamp created_at }
  VENUES { bigint id PK
    string name
    string location
    int capacity
    string description
    timestamp created_at }
  EVENTS { bigint id PK
    string title
    string description
    timestamp event_date
    string category
    string status
    int registration_limit
    bigint organizer_id FK
    bigint venue_id FK
    timestamp created_at
    timestamp updated_at }
  ATTENDEES { bigint id PK
    string name
    string email UK
    string contact
    timestamp created_at }
  REGISTRATIONS { bigint id PK
    bigint event_id FK
    bigint attendee_id FK
    timestamp registered_at
    string status }
```
