package com.goldenlife.backend.modules.inventory.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record CreateStockTransferRequest(
        @NotNull(message = "Source warehouse ID is required")
        Long sourceWarehouseId,

        @NotNull(message = "Destination warehouse ID is required")
        Long destinationWarehouseId,

        LocalDateTime expectedArrivalDate,

        @Size(max = 100)
        String transportReference,

        String notes,

        Boolean submitForApproval,

        @NotEmpty(message = "At least one transfer item is required")
        @Valid
        List<TransferLineRequest> items
) {
    public record TransferLineRequest(
            @NotNull(message = "Variant ID is required")
            Long variantId,

            Long sourceBatchId,

            @NotNull(message = "Requested quantity is required")
            @DecimalMin(value = "0.001", message = "Requested quantity must be greater than zero")
            BigDecimal requestedQuantity,

            @Size(max = 500)
            String itemNotes
    ) {
    }
}
