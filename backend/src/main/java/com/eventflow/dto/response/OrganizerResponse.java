package com.eventflow.dto.response;

import java.time.LocalDateTime;

public record OrganizerResponse(Long id, String name, String email, String organization, String phone,
                                long eventCount, LocalDateTime createdAt) {
}
