package com.eventflow.mapper;

import com.eventflow.dto.request.EventRequest;
import com.eventflow.dto.response.EventResponse;
import com.eventflow.dto.response.OrganizerSummary;
import com.eventflow.dto.response.VenueSummary;
import com.eventflow.entity.Event;
import com.eventflow.entity.Organizer;
import com.eventflow.entity.Venue;
import org.springframework.stereotype.Component;

@Component
public class EventMapper {
    public void apply(EventRequest request, Event event, Organizer organizer, Venue venue) {
        event.setTitle(request.title().trim());
        event.setDescription(request.description() == null ? null : request.description().trim());
        event.setEventDate(request.eventDate());
        event.setCategory(request.category().trim());
        event.setStatus(request.status());
        event.setRegistrationLimit(request.registrationLimit());
        event.setOrganizer(organizer);
        event.setVenue(venue);
    }

    public EventResponse toResponse(Event e, long confirmed, long waitlisted) {
        Organizer o = e.getOrganizer();
        Venue v = e.getVenue();
        return new EventResponse(e.getId(), e.getTitle(), e.getDescription(), e.getEventDate(), e.getCategory(),
                e.getStatus(), e.getRegistrationLimit(), confirmed, waitlisted,
                new OrganizerSummary(o.getId(), o.getName(), o.getEmail(), o.getOrganization(), o.getPhone()),
                new VenueSummary(v.getId(), v.getName(), v.getLocation(), v.getCapacity(), v.getDescription()),
                e.getCreatedAt(), e.getUpdatedAt());
    }
}
