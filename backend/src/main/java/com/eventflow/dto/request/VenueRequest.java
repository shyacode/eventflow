package com.eventflow.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

public record VenueRequest(
        @Schema(example = "Lakeside Convention Hall") @NotBlank @Size(max = 150) String name,
        @Schema(example = "Chennai") @NotBlank @Size(max = 200) String location,
        @Schema(example = "300") @NotNull @Positive Integer capacity,
        @Schema(example = "Hall with projector and stage.") @Size(max = 1000) String description) {
}
