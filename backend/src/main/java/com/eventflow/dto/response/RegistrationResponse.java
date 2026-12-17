package com.eventflow.dto.response;

import com.eventflow.enums.RegistrationStatus;
import java.time.LocalDateTime;

public record RegistrationResponse(Long id, Long eventId, String eventTitle, Long attendeeId, String attendeeName,
                                   String attendeeEmail, LocalDateTime registeredAt, RegistrationStatus status) {
}
