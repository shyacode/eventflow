package com.eventflow.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.eventflow.entity.Organizer;
import com.eventflow.entity.Venue;
import com.eventflow.exception.BusinessRuleViolationException;
import com.eventflow.mapper.OrganizerMapper;
import com.eventflow.mapper.VenueMapper;
import com.eventflow.repository.EventRepository;
import com.eventflow.repository.OrganizerRepository;
import com.eventflow.repository.VenueRepository;
import com.eventflow.service.implementations.OrganizerServiceImpl;
import com.eventflow.service.implementations.VenueServiceImpl;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DeletionRulesTest {
    @Mock OrganizerRepository organizers;
    @Mock VenueRepository venues;
    @Mock EventRepository events;

    @Test
    void referencedOrganizerIsNotDeleted() {
        when(organizers.findById(1L)).thenReturn(Optional.of(new Organizer()));
        when(events.existsByOrganizerId(1L)).thenReturn(true);
        var service = new OrganizerServiceImpl(organizers, events, new OrganizerMapper());
        assertThatThrownBy(() -> service.delete(1L)).isInstanceOf(BusinessRuleViolationException.class);
        verify(organizers, never()).delete(any());
    }

    @Test
    void referencedVenueIsNotDeleted() {
        when(venues.findById(1L)).thenReturn(Optional.of(new Venue()));
        when(events.existsByVenueId(1L)).thenReturn(true);
        var service = new VenueServiceImpl(venues, events, new VenueMapper());
        assertThatThrownBy(() -> service.delete(1L)).isInstanceOf(BusinessRuleViolationException.class);
        verify(venues, never()).delete(any());
    }
}
