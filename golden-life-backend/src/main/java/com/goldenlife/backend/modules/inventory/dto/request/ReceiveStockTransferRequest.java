package com.goldenlife.backend.modules.inventory.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

public record ReceiveStockTransferRequest(
        String notes,

        @NotEmpty(message = "At least one received transfer item is required")
        @Valid
        List<ReceiveLineRequest> items
) {
    public record ReceiveLineRequest(
            @NotNull(message = "Transfer item ID is required")
            Long transferItemId,

            Long destinationLocationId,

            @NotNull(message = "Received quantity is required")
            @DecimalMin(value = "0.000", message = "Received quantity cannot be negative")
            BigDecimal receivedQuantity,

            @DecimalMin(value = "0.000", message = "Damaged quantity cannot be negative")
            BigDecimal damagedQuantity,

            @Size(max = 500)
            String itemNotes
    ) {
    }
}
