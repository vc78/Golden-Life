package com.goldenlife.backend.modules.auth.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PasswordChangeRequest(

        @NotBlank(message = "Current password is required")
        @Size(max = 72, message = "Password cannot exceed 72 characters")
        String currentPassword,

        @NotBlank(message = "New password is required")
        @Size(min = 8, max = 72, message = "New password must contain between 8 and 72 characters")
        String newPassword
) {
}
