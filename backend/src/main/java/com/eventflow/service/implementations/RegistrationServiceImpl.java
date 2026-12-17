package com.eventflow.service.implementations;

import com.eventflow.dto.request.RegistrationRequest;
import com.eventflow.dto.response.PageResponse;
import com.eventflow.dto.response.RegistrationResponse;
import com.eventflow.entity.Attendee;
import com.eventflow.entity.Event;
import com.eventflow.entity.Registration;
import com.eventflow.enums.RegistrationStatus;
import com.eventflow.exception.BusinessRuleViolationException;
import com.eventflow.exception.DuplicateResourceException;
import com.eventflow.exception.InvalidRelationshipException;
import com.eventflow.exception.ResourceNotFoundException;
import com.eventflow.mapper.RegistrationMapper;
import com.eventflow.repository.AttendeeRepository;
import com.eventflow.repository.EventRepository;
import com.eventflow.repository.RegistrationRepository;
import com.eventflow.service.PageSupport;
import com.eventflow.service.interfaces.RegistrationService;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class RegistrationServiceImpl implements RegistrationService {
    private static final Set<String> SORTABLE = Set.of("id", "registeredAt", "status");

    private final RegistrationRepository registrations;
    private final EventRepository events;
    private final AttendeeRepository attendees;
    private final RegistrationMapper mapper;
    private final WaitlistPromoter promoter;

    public RegistrationServiceImpl(RegistrationRepository registrations, EventRepository events,
                                   AttendeeRepository attendees, RegistrationMapper mapper,
                                   WaitlistPromoter promoter) {
        this.registrations = registrations;
        this.events = events;
        this.attendees = attendees;
        this.mapper = mapper;
        this.promoter = promoter;
    }

    @Override
    @Transactional
    public RegistrationResponse register(RegistrationRequest request) {
        // The row lock serialises concurrent sign-ups so the limit cannot be overshot.
        Event event = events.findByIdForUpdate(request.eventId()).orElseThrow(
                () -> new InvalidRelationshipException("Event does not exist: " + request.eventId()));
        Attendee attendee = attendees.findById(request.attendeeId()).orElseThrow(
                () -> new InvalidRelationshipException("Attendee does not exist: " + request.attendeeId()));
        if (!event.getStatus().acceptsRegistrations()) {
            throw new BusinessRuleViolationException(
                    "Registrations are closed for " + event.getStatus() + " events");
        }
        Registration registration = registrations
                .findByEventIdAndAttendeeId(event.getId(), attendee.getId())
                .orElse(null);
        if (registration != null && registration.getStatus() != RegistrationStatus.CANCELLED) {
            throw new DuplicateResourceException("This attendee is already registered for this event");
        }
        if (registration == null) {
            registration = new Registration();
            registration.setEvent(event);
            registration.setAttendee(attendee);
        }
        long confirmed = registrations.countByEventIdAndStatus(event.getId(), RegistrationStatus.CONFIRMED);
        registration.setStatus(confirmed < event.getRegistrationLimit()
                ? RegistrationStatus.CONFIRMED : RegistrationStatus.WAITLISTED);
        registration.setRegisteredAt(LocalDateTime.now());
        return mapper.toResponse(registrations.saveAndFlush(registration));
    }

    @Override
    public RegistrationResponse getById(Long id) {
        return mapper.toResponse(find(id));
    }

    @Override
    public PageResponse<RegistrationResponse> getPage(Long eventId, Long attendeeId, RegistrationStatus status,
                                                      String keyword, int page, int size, String sortBy,
                                                      String sortDirection) {
        if (eventId != null && !events.existsById(eventId)) {
            throw new ResourceNotFoundException("Event not found with id " + eventId);
        }
        if (attendeeId != null && !attendees.existsById(attendeeId)) {
            throw new ResourceNotFoundException("Attendee not found with id " + attendeeId);
        }
        var statuses = status == null ? List.of(RegistrationStatus.values()) : List.of(status);
        var pageable = PageSupport.pageable(page, size, sortBy, sortDirection, SORTABLE);
        var result = registrations.search(eventId, attendeeId, statuses, PageSupport.likePattern(keyword), pageable);
        return PageResponse.of(result, items -> items.stream().map(mapper::toResponse).toList());
    }

    @Override
    @Transactional
    public RegistrationResponse cancel(Long id) {
        Registration registration = find(id);
        Event event = events.findByIdForUpdate(registration.getEvent().getId()).orElseThrow();
        if (registration.getStatus() == RegistrationStatus.CANCELLED) {
            throw new BusinessRuleViolationException("This registration is already cancelled");
        }
        registration.setStatus(RegistrationStatus.CANCELLED);
        registrations.saveAndFlush(registration);
        promoter.promote(event);
        return mapper.toResponse(registration);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Registration registration = find(id);
        if (registration.getStatus() != RegistrationStatus.CANCELLED) {
            throw new BusinessRuleViolationException("Only cancelled registrations can be deleted");
        }
        registrations.delete(registration);
    }

    private Registration find(Long id) {
        return registrations.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Registration not found with id " + id));
    }
}
