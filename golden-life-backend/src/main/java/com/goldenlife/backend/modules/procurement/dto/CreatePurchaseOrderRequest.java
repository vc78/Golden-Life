package com.goldenlife.backend.modules.procurement.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record CreatePurchaseOrderRequest(
        @NotNull Long supplierId,
        LocalDate expectedDeliveryDate,
        String notes,
        @NotEmpty @Valid List<PurchaseOrderItemRequest> items
) {
    public record PurchaseOrderItemRequest(
            @NotNull Long variantId,
            @NotNull @DecimalMin("0.001") BigDecimal orderedQuantity,
            @NotNull @DecimalMin("0.00") BigDecimal unitPrice,
            BigDecimal taxRate
    ) {}
}
