package com.goldenlife.backend.modules.user.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AdminPasswordResetRequest(
        @NotBlank(message = "New password is required")
        @Size(min = 8, max = 100)
        String newPassword,
        String reason
) {
}
