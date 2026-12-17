package com.eventflow.dto.request;

import com.eventflow.validation.PhoneNumber;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

public record AttendeeRequest(
        @Schema(example = "Arjun Kumar") @NotBlank @Size(max = 100) String name,
        @Schema(example = "arjun.kumar@example.com") @NotBlank @Email @Size(max = 150) String email,
        @Schema(example = "9876543210") @NotBlank @PhoneNumber String contact) {
}
