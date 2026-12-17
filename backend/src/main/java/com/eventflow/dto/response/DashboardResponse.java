package com.eventflow.dto.response;

import java.util.List;

public record DashboardResponse(long totalEvents, long totalOrganizers, long totalVenues, long totalAttendees,
                                List<ChartPoint> eventsByStatus, List<ChartPoint> eventsByMonth,
                                List<ChartPoint> registrationsByStatus, List<ChartPoint> registrationsByMonth,
                                List<ChartPoint> registrationsByEvent, List<ChartPoint> popularVenues,
                                List<EventResponse> upcomingEvents, List<EventResponse> recentEvents,
                                List<RegistrationResponse> recentRegistrations) {
}
