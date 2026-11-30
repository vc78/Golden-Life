package com.goldenlife.backend.modules.support.dto.request;

import jakarta.validation.constraints.*;

public record AssignmentRequest(@NotNull @Positive Long agentUserId, @Size(max = 1000) String notes) {
}
