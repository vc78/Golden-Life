package com.goldenlife.backend.modules.membership.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record MembershipApplicationRequest(
        @NotNull(message = "Membership plan ID is required")
        @Positive(message = "Membership plan ID must be positive")
        Long planId,

        @Size(max = 2000, message = "Applicant notes cannot exceed 2000 characters")
        String applicantNotes
) {
}
