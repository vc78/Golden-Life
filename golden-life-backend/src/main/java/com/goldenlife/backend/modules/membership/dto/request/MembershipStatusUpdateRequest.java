package com.goldenlife.backend.modules.membership.dto.request;

import com.goldenlife.backend.modules.membership.enums.MembershipStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record MembershipStatusUpdateRequest(
        @NotNull(message = "Target membership status is required")
        MembershipStatus status,

        @Size(max = 1000, message = "Reason cannot exceed 1000 characters")
        String reason
) {
}
