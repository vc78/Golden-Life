package com.goldenlife.backend.modules.security.dto.request;

import jakarta.validation.constraints.Size;

public record RoleAssignmentRequest(
        @Size(max = 500, message = "Assignment reason cannot exceed 500 characters")
        String reason
) {
}
