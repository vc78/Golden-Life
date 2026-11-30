package com.goldenlife.backend.modules.user.dto.request;

import com.goldenlife.backend.modules.user.entity.UserStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AdminUserStatusUpdateRequest(

        @NotNull(message = "Target account status is required")
        UserStatus targetStatus,

        @NotBlank(message = "Reason for status change is required")
        @Size(max = 500, message = "Reason cannot exceed 500 characters")
        String reason
) {
}
