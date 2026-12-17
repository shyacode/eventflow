package com.eventflow.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record RegistrationRequest(
        @Schema(example = "1") @NotNull Long eventId,
        @Schema(example = "1") @NotNull Long attendeeId) {
}
