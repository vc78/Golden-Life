package com.goldenlife.backend.modules.support.dto.request;

import jakarta.validation.constraints.*;

public record EscalationRequest(@NotNull @Positive Long escalatedToUserId, @NotNull @Min(1) @Max(5) Short level,
        @NotBlank @Size(max = 1000) String reason) {
}
