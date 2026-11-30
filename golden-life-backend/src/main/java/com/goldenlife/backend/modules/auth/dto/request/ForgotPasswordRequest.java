package com.goldenlife.backend.modules.auth.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ForgotPasswordRequest(

        @NotBlank(message = "Email or mobile number is required")
        @Size(max = 150, message = "Identifier cannot exceed 150 characters")
        String identifier
) {
}
