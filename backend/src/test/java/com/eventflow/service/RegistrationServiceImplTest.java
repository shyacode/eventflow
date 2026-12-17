package com.eventflow.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.eventflow.dto.request.RegistrationRequest;
import com.eventflow.entity.Attendee;
import com.eventflow.entity.Event;
import com.eventflow.entity.Registration;
import com.eventflow.enums.EventStatus;
import com.eventflow.enums.RegistrationStatus;
import com.eventflow.exception.BusinessRuleViolationException;
import com.eventflow.exception.DuplicateResourceException;
import com.eventflow.mapper.RegistrationMapper;
import com.eventflow.repository.AttendeeRepository;
import com.eventflow.repository.EventRepository;
import com.eventflow.repository.RegistrationRepository;
import com.eventflow.service.implementations.RegistrationServiceImpl;
import com.eventflow.service.implementations.WaitlistPromoter;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RegistrationServiceImplTest {
    @Mock RegistrationRepository registrations;
    @Mock EventRepository events;
    @Mock AttendeeRepository attendees;
    @Mock WaitlistPromoter promoter;

    private RegistrationServiceImpl service;
    private final Event event = new Event();
    private final Attendee attendee = new Attendee();

    @BeforeEach
    void setUp() {
        service = new RegistrationServiceImpl(registrations, events, attendees, new RegistrationMapper(), promoter);
        event.setId(1L);
        event.setTitle("Summit");
        event.setStatus(EventStatus.UPCOMING);
        event.setRegistrationLimit(2);
        attendee.setId(2L);
        attendee.setName("Asha");
        attendee.setEmail("asha@example.com");
    }

    private void found() {
        when(events.findByIdForUpdate(1L)).thenReturn(Optional.of(event));
        when(attendees.findById(2L)).thenReturn(Optional.of(attendee));
    }

    private Registration existing(RegistrationStatus status) {
        Registration r = new Registration();
        r.setId(9L);
        r.setEvent(event);
        r.setAttendee(attendee);
        r.setStatus(status);
        return r;
    }

    @Test
    void confirmsWhenSeatsRemain() {
        found();
        when(registrations.countByEventIdAndStatus(1L, RegistrationStatus.CONFIRMED)).thenReturn(1L);
        when(registrations.saveAndFlush(any())).thenAnswer(i -> i.getArgument(0));
        assertThat(service.register(new RegistrationRequest(1L, 2L)).status()).isEqualTo(RegistrationStatus.CONFIRMED);
    }

    @Test
    void waitlistsInsteadOfOverflowing() {
        found();
        when(registrations.countByEventIdAndStatus(1L, RegistrationStatus.CONFIRMED)).thenReturn(2L);
        when(registrations.saveAndFlush(any())).thenAnswer(i -> i.getArgument(0));
        assertThat(service.register(new RegistrationRequest(1L, 2L)).status()).isEqualTo(RegistrationStatus.WAITLISTED);
    }

    @Test
    void rejectsDuplicate() {
        found();
        when(registrations.findByEventIdAndAttendeeId(1L, 2L))
                .thenReturn(Optional.of(existing(RegistrationStatus.CONFIRMED)));
        assertThatThrownBy(() -> service.register(new RegistrationRequest(1L, 2L)))
                .isInstanceOf(DuplicateResourceException.class);
        verify(registrations, never()).saveAndFlush(any());
    }

    @Test
    void rejectsClosedEvent() {
        found();
        event.setStatus(EventStatus.COMPLETED);
        assertThatThrownBy(() -> service.register(new RegistrationRequest(1L, 2L)))
                .isInstanceOf(BusinessRuleViolationException.class);
    }

    @Test
    void cancelPromotesAndKeepsAttendee() {
        when(registrations.findById(9L)).thenReturn(Optional.of(existing(RegistrationStatus.CONFIRMED)));
        when(events.findByIdForUpdate(1L)).thenReturn(Optional.of(event));
        assertThat(service.cancel(9L).status()).isEqualTo(RegistrationStatus.CANCELLED);
        verify(promoter).promote(event);
        verify(attendees, never()).delete(any());
    }

    @Test
    void onlyCancelledRegistrationsCanBeDeleted() {
        when(registrations.findById(9L)).thenReturn(Optional.of(existing(RegistrationStatus.CONFIRMED)));
        assertThatThrownBy(() -> service.delete(9L)).isInstanceOf(BusinessRuleViolationException.class);
    }
}
