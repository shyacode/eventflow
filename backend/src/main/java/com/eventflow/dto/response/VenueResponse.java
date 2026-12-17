package com.eventflow.dto.response;

import java.time.LocalDateTime;

public record VenueResponse(Long id, String name, String location, Integer capacity, String description,
                            long eventCount, LocalDateTime createdAt) {
}
