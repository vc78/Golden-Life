package com.goldenlife.backend.modules.inventory.dto.request;

import com.goldenlife.backend.modules.inventory.enums.BatchStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateBatchStatusRequest(
        @NotNull(message = "Batch status is required")
        BatchStatus batchStatus,

        @Size(max = 500)
        String reason
) {
}
