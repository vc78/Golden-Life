package com.goldenlife.backend.modules.inventory.dto.request;

import com.goldenlife.backend.modules.inventory.enums.AlertStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateAlertStatusRequest(
        @NotNull(message = "Alert status is required")
        AlertStatus alertStatus,

        Long assignedToUserId
) {
}
