package com.goldenlife.backend.modules.auth.dto.request;

import jakarta.validation.constraints.NotBlank;

public record VerifyEmailRequest(
        @NotBlank(message = "Email verification token is required")
        String verificationToken
) {
}
