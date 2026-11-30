package com.goldenlife.backend.modules.security.dto.request;

import com.goldenlife.backend.modules.security.enums.PolicyStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PolicyStatusUpdateRequest(

        @NotNull(message = "Target policy status is required")
        PolicyStatus targetStatus,

        @NotBlank(message = "Reason for policy status change is required")
        @Size(max = 500, message = "Reason cannot exceed 500 characters")
        String reason
) {
}
