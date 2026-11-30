package com.goldenlife.backend.modules.inventory.dto.request;

import com.goldenlife.backend.modules.inventory.enums.AdjustmentType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CreateAdjustmentRequest(
        @NotNull(message = "Warehouse ID is required")
        Long warehouseId,

        @NotNull(message = "Variant ID is required")
        Long variantId,

        Long batchId,

        @NotNull(message = "Adjustment type is required")
        AdjustmentType adjustmentType,

        @NotNull(message = "Physical quantity is required")
        @DecimalMin(value = "0.000", message = "Physical quantity cannot be negative")
        BigDecimal physicalQuantity,

        @NotBlank(message = "Adjustment reason is required")
        @Size(max = 500)
        String adjustmentReason
) {
}
