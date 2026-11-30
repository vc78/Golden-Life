package com.goldenlife.backend.modules.inventory.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

public record DispatchStockTransferRequest(
        @Size(max = 100)
        String transportReference,

        String notes,

        @Valid
        List<DispatchLineRequest> items
) {
    public record DispatchLineRequest(
            @NotNull(message = "Transfer item ID is required")
            Long transferItemId,

            Long sourceBatchId,

            @NotNull(message = "Dispatched quantity is required")
            @DecimalMin(value = "0.001", message = "Dispatched quantity must be greater than zero")
            BigDecimal dispatchedQuantity,

            @Size(max = 500)
            String itemNotes
    ) {
    }
}
