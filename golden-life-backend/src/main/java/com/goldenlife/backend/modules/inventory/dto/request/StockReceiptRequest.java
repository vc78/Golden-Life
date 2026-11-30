package com.goldenlife.backend.modules.inventory.dto.request;

import com.goldenlife.backend.modules.inventory.enums.InventoryTransactionType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record StockReceiptRequest(
        @NotNull(message = "Warehouse ID is required")
        Long warehouseId,

        Long locationId,

        @NotNull(message = "Variant ID is required")
        Long variantId,

        Long supplierId,

        Long goodsReceiptItemId,

        @Size(max = 100)
        String batchNumber,

        LocalDate manufacturingDate,

        LocalDate expiryDate,

        @NotNull(message = "Quantity is required")
        @DecimalMin(value = "0.001", message = "Receipt quantity must be greater than zero")
        BigDecimal quantity,

        @DecimalMin(value = "0.00", message = "Purchase cost cannot be negative")
        BigDecimal purchaseCost,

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
