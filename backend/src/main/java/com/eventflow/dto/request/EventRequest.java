package com.eventflow.dto.request;

import com.eventflow.enums.EventStatus;
import com.eventflow.validation.ValidEventSchedule;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

@ValidEventSchedule
public record EventRequest(
        @Schema(example = "AI Summit 2027") @NotBlank @Size(max = 150) String title,
        @Schema(example = "A one-day summit on applied AI.") @Size(max = 2000) String description,
        @Schema(example = "2027-03-15T10:00:00") @NotNull LocalDateTime eventDate,
        @Schema(example = "Technology") @NotBlank @Size(max = 60) String category,
        @Schema(example = "UPCOMING") @NotNull EventStatus status,
        @Schema(example = "150") @NotNull @Positive Integer registrationLimit,
        @Schema(example = "1") @NotNull Long organizerId,
        @Schema(example = "1") @NotNull Long venueId) {
}
