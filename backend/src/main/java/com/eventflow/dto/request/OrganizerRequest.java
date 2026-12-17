package com.eventflow.dto.request;

import com.eventflow.validation.PhoneNumber;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

public record OrganizerRequest(
        @Schema(example = "Priya Raman") @NotBlank @Size(max = 100) String name,
        @Schema(example = "priya@techcircle.org") @NotBlank @Email @Size(max = 150) String email,
        @Schema(example = "Tech Circle") @NotBlank @Size(max = 150) String organization,
        @Schema(example = "+91 98765 43210") @PhoneNumber String phone) {
}
