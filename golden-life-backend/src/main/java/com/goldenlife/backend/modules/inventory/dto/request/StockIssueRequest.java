package com.goldenlife.backend.modules.inventory.dto.request;

import com.goldenlife.backend.modules.inventory.enums.InventoryTransactionType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record StockIssueRequest(
        @NotNull(message = "Warehouse ID is required")
        Long warehouseId,

        Long locationId,

        @NotNull(message = "Variant ID is required")
        Long variantId,

        Long batchId,

        @NotNull(message = "Quantity is required")
        @DecimalMin(value = "0.001", message = "Issue quantity must be greater than zero")
        BigDecimal quantity,

        InventoryTransactionType transactionType,

        @Size(max = 50)
        String referenceType,

        Long referenceId,

        @Size(max = 60)
        String transactionReference,

        @Size(max = 500)
        String notes
) {
}
