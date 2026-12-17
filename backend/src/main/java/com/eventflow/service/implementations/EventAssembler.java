package com.eventflow.service.implementations;

import com.eventflow.dto.response.EventResponse;
import com.eventflow.entity.Event;
import com.eventflow.enums.RegistrationStatus;
import com.eventflow.mapper.EventMapper;
import com.eventflow.repository.RegistrationRepository;
import com.eventflow.service.PageSupport;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

/** Builds event responses with registration counts using two grouped queries instead of one per event. */
@Component
public class EventAssembler {
    private final EventMapper mapper;
    private final RegistrationRepository registrations;

    public EventAssembler(EventMapper mapper, RegistrationRepository registrations) {
        this.mapper = mapper;
        this.registrations = registrations;
    }

    public List<EventResponse> toResponses(List<Event> events) {
        if (events.isEmpty()) return List.of();
        List<Long> ids = events.stream().map(Event::getId).toList();
        Map<Long, Long> confirmed = PageSupport.toMap(registrations.countByEventIds(ids, RegistrationStatus.CONFIRMED));
        Map<Long, Long> waiting = PageSupport.toMap(registrations.countByEventIds(ids, RegistrationStatus.WAITLISTED));
        return events.stream()
                .map(e -> mapper.toResponse(e, confirmed.getOrDefault(e.getId(), 0L), waiting.getOrDefault(e.getId(), 0L)))
                .toList();
    }

    public EventResponse toResponse(Event event) {
        return toResponses(List.of(event)).get(0);
    }
}
