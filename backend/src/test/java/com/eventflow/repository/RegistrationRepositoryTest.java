package com.eventflow.repository;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.eventflow.entity.*;
import com.eventflow.enums.EventStatus;
import com.eventflow.enums.RegistrationStatus;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

@DataJpaTest
class RegistrationRepositoryTest {
    @Autowired OrganizerRepository organizers;
    @Autowired VenueRepository venues;
    @Autowired AttendeeRepository attendees;
    @Autowired EventRepository events;
    @Autowired RegistrationRepository registrations;

    @Test
    void databaseRejectsDuplicatePair() {
        Organizer o = new Organizer();
        o.setName("O"); o.setEmail("o@example.com"); o.setOrganization("Org");
        Venue v = new Venue();
        v.setName("V"); v.setLocation("City"); v.setCapacity(5);
        Attendee a = new Attendee();
        a.setName("A"); a.setEmail("a@example.com"); a.setContact("9876543210");
        Event e = new Event();
        e.setTitle("E"); e.setCategory("Tech"); e.setStatus(EventStatus.UPCOMING);
        e.setEventDate(LocalDateTime.now().plusDays(1)); e.setRegistrationLimit(5);
        e.setOrganizer(organizers.save(o)); e.setVenue(venues.save(v));
        events.save(e);
        attendees.save(a);
        registrations.saveAndFlush(registration(e, a));
        assertThatThrownBy(() -> registrations.saveAndFlush(registration(e, a)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    private Registration registration(Event e, Attendee a) {
        Registration r = new Registration();
        r.setEvent(e);
        r.setAttendee(a);
        r.setStatus(RegistrationStatus.CONFIRMED);
        return r;
    }
}
