package com.eventflow.dto.response;

import com.eventflow.enums.EventStatus;
import java.time.LocalDateTime;

public record EventResponse(Long id, String title, String description, LocalDateTime eventDate, String category,
                            EventStatus status, Integer registrationLimit, long registrationCount, long waitlistCount,
                            OrganizerSummary organizer, VenueSummary venue,
                            LocalDateTime createdAt, LocalDateTime updatedAt) {
}
