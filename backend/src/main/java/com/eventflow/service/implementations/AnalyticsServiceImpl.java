package com.eventflow.service.implementations;

import com.eventflow.dto.response.ChartPoint;
import com.eventflow.dto.response.DashboardResponse;
import com.eventflow.enums.EventStatus;
import com.eventflow.enums.RegistrationStatus;
import com.eventflow.mapper.RegistrationMapper;
import com.eventflow.repository.AttendeeRepository;
import com.eventflow.repository.EventRepository;
import com.eventflow.repository.NameCount;
import com.eventflow.repository.OrganizerRepository;
import com.eventflow.repository.RegistrationRepository;
import com.eventflow.repository.VenueRepository;
import com.eventflow.service.interfaces.AnalyticsService;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AnalyticsServiceImpl implements AnalyticsService {
    private static final DateTimeFormatter LABEL = DateTimeFormatter.ofPattern("MMM yy", Locale.ENGLISH);

    private final EventRepository events;
    private final OrganizerRepository organizers;
    private final VenueRepository venues;
    private final AttendeeRepository attendees;
    private final RegistrationRepository registrations;
    private final EventAssembler assembler;
    private final RegistrationMapper registrationMapper;

    public AnalyticsServiceImpl(EventRepository events, OrganizerRepository organizers, VenueRepository venues,
                                AttendeeRepository attendees, RegistrationRepository registrations,
                                EventAssembler assembler, RegistrationMapper registrationMapper) {
        this.events = events;
        this.organizers = organizers;
        this.venues = venues;
        this.attendees = attendees;
        this.registrations = registrations;
        this.assembler = assembler;
        this.registrationMapper = registrationMapper;
    }

    @Override
    public DashboardResponse getDashboard() {
        YearMonth now = YearMonth.now();
        // Events: 6 months back to 5 months ahead. Registrations: the last 12 months.
        YearMonth eventStart = now.minusMonths(5);
        YearMonth registrationStart = now.minusMonths(11);
        var eventDates = events.findEventDatesBetween(start(eventStart), start(eventStart.plusMonths(11)));
        var registrationDates = registrations.findRegistrationDatesSince(start(registrationStart));

        return new DashboardResponse(
                events.count(), organizers.count(), venues.count(), attendees.count(),
                Arrays.stream(EventStatus.values())
                        .map(s -> new ChartPoint(s.name(), events.countByStatus(s))).toList(),
                byMonth(eventDates, eventStart, 11),
                Arrays.stream(RegistrationStatus.values())
                        .map(s -> new ChartPoint(s.name(), registrations.countByStatus(s))).toList(),
                byMonth(registrationDates, registrationStart, 12),
                points(registrations.topEvents(RegistrationStatus.CONFIRMED, PageRequest.of(0, 8))),
                points(registrations.popularVenues(RegistrationStatus.CONFIRMED, PageRequest.of(0, 5))),
                assembler.toResponses(events.findTop5ByStatusInAndEventDateAfterOrderByEventDateAsc(
                        List.of(EventStatus.UPCOMING, EventStatus.ONGOING), LocalDateTime.now())),
                assembler.toResponses(events.findTop5ByOrderByCreatedAtDescIdDesc()),
                registrations.findTop5ByOrderByRegisteredAtDescIdDesc().stream()
                        .map(registrationMapper::toResponse).toList());
    }

    private static LocalDateTime start(YearMonth month) {
        return month.atDay(1).atStartOfDay();
    }

    private static List<ChartPoint> byMonth(List<LocalDateTime> dates, YearMonth first, int months) {
        List<ChartPoint> result = new ArrayList<>();
        for (int i = 0; i < months; i++) {
            YearMonth month = first.plusMonths(i);
            long total = dates.stream().filter(d -> YearMonth.from(d).equals(month)).count();
            result.add(new ChartPoint(month.format(LABEL), total));
        }
        return result;
    }

    private static List<ChartPoint> points(List<NameCount> counts) {
        return counts.stream().map(c -> new ChartPoint(c.getName(), c.getTotal())).toList();
    }
}
