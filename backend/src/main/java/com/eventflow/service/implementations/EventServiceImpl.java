package com.eventflow.service.implementations;

import com.eventflow.dto.request.EventRequest;
import com.eventflow.dto.response.EventResponse;
import com.eventflow.dto.response.PageResponse;
import com.eventflow.entity.Event;
import com.eventflow.entity.Organizer;
import com.eventflow.entity.Venue;
import com.eventflow.enums.EventStatus;
import com.eventflow.enums.RegistrationStatus;
import com.eventflow.exception.BusinessRuleViolationException;
import com.eventflow.exception.InvalidRelationshipException;
import com.eventflow.exception.ResourceNotFoundException;
import com.eventflow.mapper.EventMapper;
import com.eventflow.repository.AttendeeRepository;
import com.eventflow.repository.EventRepository;
import com.eventflow.repository.OrganizerRepository;
import com.eventflow.repository.RegistrationRepository;
import com.eventflow.repository.VenueRepository;
import com.eventflow.service.PageSupport;
import com.eventflow.service.interfaces.EventService;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class EventServiceImpl implements EventService {
    private static final Set<String> SORTABLE =
            Set.of("id", "title", "eventDate", "category", "status", "registrationLimit", "createdAt");

    private final EventRepository events;
    private final OrganizerRepository organizers;
    private final VenueRepository venues;
    private final AttendeeRepository attendees;
    private final RegistrationRepository registrations;
    private final EventMapper mapper;
    private final EventAssembler assembler;
    private final WaitlistPromoter promoter;

    public EventServiceImpl(EventRepository events, OrganizerRepository organizers, VenueRepository venues,
                            AttendeeRepository attendees, RegistrationRepository registrations,
                            EventMapper mapper, EventAssembler assembler, WaitlistPromoter promoter) {
        this.events = events;
        this.organizers = organizers;
        this.venues = venues;
        this.attendees = attendees;
        this.registrations = registrations;
        this.mapper = mapper;
        this.assembler = assembler;
        this.promoter = promoter;
    }

    @Override
    @Transactional
    public EventResponse create(EventRequest request) {
        Event event = new Event();
        Organizer organizer = organizer(request.organizerId());
        Venue venue = venueForUpdate(request.venueId());
        checkCapacity(request.registrationLimit(), venue);
        mapper.apply(request, event, organizer, venue);
        return assembler.toResponse(events.saveAndFlush(event));
    }

    @Override
    @Transactional
    public EventResponse update(Long id, EventRequest request) {
        Event event = events.findByIdForUpdate(id).orElseThrow(() -> notFound(id));
        Organizer organizer = organizer(request.organizerId());
        Venue venue = venueForUpdate(request.venueId());
        checkCapacity(request.registrationLimit(), venue);
        long confirmed = registrations.countByEventIdAndStatus(id, RegistrationStatus.CONFIRMED);
        if (request.registrationLimit() < confirmed) {
            throw new BusinessRuleViolationException(
                    "Registration limit cannot be lower than the " + confirmed + " confirmed registrations");
        }
        mapper.apply(request, event, organizer, venue);
        events.saveAndFlush(event);
        promoter.promote(event);
        return assembler.toResponse(event);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Event event = events.findByIdForUpdate(id).orElseThrow(() -> notFound(id));
        if (registrations.existsByEventIdAndStatusIn(id,
                List.of(RegistrationStatus.CONFIRMED, RegistrationStatus.WAITLISTED))) {
            throw new BusinessRuleViolationException(
                    "This event has active registrations. Cancel them before deleting the event.");
        }
        registrations.deleteByEventId(id);
        events.delete(event);
    }

    @Override
    public EventResponse getById(Long id) {
        return assembler.toResponse(events.findById(id).orElseThrow(() -> notFound(id)));
    }

    @Override
    public List<EventResponse> getAll() {
        return list(filter(null, null, null));
    }

    @Override
    public PageResponse<EventResponse> getPage(int page, int size, String sortBy, String sortDirection,
                                               String keyword, EventStatus status, String category) {
        var pageable = PageSupport.pageable(page, size, sortBy, sortDirection, SORTABLE);
        return PageResponse.of(events.findAll(filter(keyword, status, category), pageable), assembler::toResponses);
    }

    @Override
    public List<EventResponse> getByOrganizer(Long organizerId) {
        if (!organizers.existsById(organizerId)) {
            throw new ResourceNotFoundException("Organizer not found with id " + organizerId);
        }
        return list((root, query, cb) -> cb.equal(root.get("organizer").get("id"), organizerId));
    }

    @Override
    public List<EventResponse> getByVenue(Long venueId) {
        if (!venues.existsById(venueId)) {
            throw new ResourceNotFoundException("Venue not found with id " + venueId);
        }
        return list((root, query, cb) -> cb.equal(root.get("venue").get("id"), venueId));
    }

    @Override
    public List<EventResponse> getByAttendee(Long attendeeId) {
        if (!attendees.existsById(attendeeId)) {
            throw new ResourceNotFoundException("Attendee not found with id " + attendeeId);
        }
        return assembler.toResponses(events.findByAttendee(attendeeId, RegistrationStatus.CONFIRMED));
    }

    @Override
    public List<EventResponse> getByLocation(String location) {
        String pattern = PageSupport.likePattern(location);
        return list((root, query, cb) -> cb.like(cb.lower(root.get("venue").get("location")), pattern, '!'));
    }

    @Override
    public List<EventResponse> search(String keyword) {
        return list(filter(keyword, null, null));
    }

    @Override
    public List<EventResponse> getByStatus(EventStatus status) {
        return list(filter(null, status, null));
    }

    @Override
    public List<EventResponse> getByCategory(String category) {
        return list(filter(null, null, category));
    }

    @Override
    public List<String> getCategories() {
        return events.findCategories();
    }

    private List<EventResponse> list(Specification<Event> spec) {
        return assembler.toResponses(events.findAll(spec, Sort.by("eventDate", "id")));
    }

    private Specification<Event> filter(String keyword, EventStatus status, String category) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (keyword != null && !keyword.isBlank()) {
                String pattern = PageSupport.likePattern(keyword);
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("title")), pattern, '!'),
                        cb.like(cb.lower(root.get("description")), pattern, '!'),
                        cb.like(cb.lower(root.get("category")), pattern, '!')));
            }
            if (status != null) predicates.add(cb.equal(root.get("status"), status));
            if (category != null && !category.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("category")), category.trim().toLowerCase()));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }

    private void checkCapacity(int limit, Venue venue) {
        if (limit > venue.getCapacity()) {
            throw new BusinessRuleViolationException("Registration limit (" + limit
                    + ") cannot exceed the venue capacity (" + venue.getCapacity() + ")");
        }
    }

    private Organizer organizer(Long id) {
        return organizers.findById(id)
                .orElseThrow(() -> new InvalidRelationshipException("Organizer does not exist: " + id));
    }

    private Venue venueForUpdate(Long id) {
        return venues.findByIdForUpdate(id)
                .orElseThrow(() -> new InvalidRelationshipException("Venue does not exist: " + id));
    }

    private ResourceNotFoundException notFound(Long id) {
        return new ResourceNotFoundException("Event not found with id " + id);
    }
}
