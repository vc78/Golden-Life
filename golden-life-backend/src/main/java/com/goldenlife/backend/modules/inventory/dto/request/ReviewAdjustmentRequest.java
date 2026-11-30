package com.goldenlife.backend.modules.inventory.dto.request;

import jakarta.validation.constraints.Size;

public record ReviewAdjustmentRequest(
        @Size(max = 500)
        String notes
) {
}
