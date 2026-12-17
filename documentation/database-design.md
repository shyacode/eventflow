# Database design
See [er-diagram.md](er-diagram.md) and [schema.sql](../database/schema.sql).

| JPA relationship | Type |
|---|---|
| Event to Organizer | Unidirectional ManyToOne |
| Venue and Event | Bidirectional OneToMany / ManyToOne |
| Event and Attendee | Bidirectional many-to-many through Registration |

- Unique: organizer email, attendee email, (event_id, attendee_id).
- Indexes: venue location; event date, status, category, organizer, venue; registration attendee and (event, status).
- Foreign keys restrict deletion. The service removes cancelled registrations before deleting an event or attendee.
- Emails are stored in lower case.
