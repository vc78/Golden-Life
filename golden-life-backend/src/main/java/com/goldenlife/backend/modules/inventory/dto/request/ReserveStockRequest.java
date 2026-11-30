package com.goldenlife.backend.modules.inventory.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ReserveStockRequest(
        Long warehouseId,

        Long locationId,

        @NotNull(message = "Variant ID is required")
        Long variantId,

        Long batchId,

        @NotNull(message = "Order ID is required")
        Long orderId,

        @NotNull(message = "Reserved quantity is required")
        @DecimalMin(value = "0.001", message = "Reserved quantity must be greater than zero")
        BigDecimal quantity,

        @Min(value = 1, message = "TTL minutes must be at least 1")
        Integer ttlMinutes,

        @Size(max = 500)
        String notes
) {
}
