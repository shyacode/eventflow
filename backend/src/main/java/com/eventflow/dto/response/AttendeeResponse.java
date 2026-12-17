package com.eventflow.dto.response;

import java.time.LocalDateTime;

public record AttendeeResponse(Long id, String name, String email, String contact,
                               long registeredEventCount, LocalDateTime createdAt) {
}
