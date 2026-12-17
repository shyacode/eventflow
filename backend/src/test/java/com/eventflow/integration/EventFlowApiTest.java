package com.eventflow.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.eventflow.repository.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDateTime;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/** Full stack (controller to database) coverage of the core scenarios, on in-memory H2. */
@SpringBootTest
@AutoConfigureMockMvc
class EventFlowApiTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired RegistrationRepository registrations;
    @Autowired EventRepository events;
    @Autowired AttendeeRepository attendees;
    @Autowired VenueRepository venues;
    @Autowired OrganizerRepository organizers;

    @BeforeEach
    void clean() {
        registrations.deleteAllInBatch();
        events.deleteAllInBatch();
        attendees.deleteAllInBatch();
        venues.deleteAllInBatch();
        organizers.deleteAllInBatch();
    }

    private MockHttpServletRequestBuilder body(MockHttpServletRequestBuilder builder, Object value) throws Exception {
        return builder.contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(value));
    }

    private long create(String url, Map<String, Object> value) throws Exception {
        String response = mvc.perform(body(post(url), value)).andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(response).get("id").asLong();
    }

    private Map<String, Object> event(String title, int limit, long organizer, long venue) {
        return Map.of("title", title, "eventDate", LocalDateTime.now().plusDays(30).withNano(0).toString(),
                "category", "Tech", "status", "UPCOMING", "registrationLimit", limit,
                "organizerId", organizer, "venueId", venue);
    }

    @Test
    void coreLifecycle() throws Exception {
        long organizer = create("/api/organizers",
                Map.of("name", "Priya", "email", "priya@example.com", "organization", "Circle"));
        long venue = create("/api/venues", Map.of("name", "Hall", "location", "Chennai", "capacity", 10));
        long first = create("/api/attendees",
                Map.of("name", "A", "email", "a@example.com", "contact", "9876543210"));
        long second = create("/api/attendees",
                Map.of("name", "B", "email", "b@example.com", "contact", "9876543211"));
        long event = create("/api/events", event("Summit", 1, organizer, venue));

        mvc.perform(body(post("/api/events"), event("Too big", 11, organizer, venue))).andExpect(status().isConflict());
        mvc.perform(body(put("/api/events/" + event), event("Summit 2", 1, organizer, venue)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.title").value("Summit 2"));

        long r1 = create("/api/registrations", Map.of("eventId", event, "attendeeId", first));
        mvc.perform(body(post("/api/registrations"), Map.of("eventId", event, "attendeeId", first)))
                .andExpect(status().isConflict());
        long r2 = create("/api/registrations", Map.of("eventId", event, "attendeeId", second));
        mvc.perform(get("/api/registrations/" + r2)).andExpect(jsonPath("$.status").value("WAITLISTED"));

        mvc.perform(get("/api/events/organizer/" + organizer)).andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/api/events/venue/" + venue)).andExpect(jsonPath("$[0].registrationCount").value(1));
        mvc.perform(get("/api/events/attendee/" + first)).andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/api/events/location/chen")).andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/api/events/search").param("keyword", "summit")).andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/api/events/page").param("size", "1").param("sortBy", "title"))
                .andExpect(jsonPath("$.totalElements").value(1));
        mvc.perform(get("/api/events/page").param("sortBy", "password")).andExpect(status().isBadRequest());

        mvc.perform(delete("/api/events/" + event)).andExpect(status().isConflict());
        mvc.perform(delete("/api/organizers/" + organizer)).andExpect(status().isConflict());
        mvc.perform(delete("/api/venues/" + venue)).andExpect(status().isConflict());

        mvc.perform(patch("/api/registrations/" + r1 + "/cancel")).andExpect(status().isOk());
        mvc.perform(get("/api/registrations/" + r2)).andExpect(jsonPath("$.status").value("CONFIRMED"));
        mvc.perform(patch("/api/registrations/" + r2 + "/cancel")).andExpect(status().isOk());
        mvc.perform(delete("/api/events/" + event)).andExpect(status().isNoContent());
        mvc.perform(get("/api/attendees/" + first)).andExpect(status().isOk());
        mvc.perform(get("/api/analytics/dashboard")).andExpect(jsonPath("$.totalAttendees").value(2));
    }
}
