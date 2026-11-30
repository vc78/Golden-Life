package com.goldenlife.backend.modules.procurement.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record CreateGoodsReceiptRequest(
        @NotNull Long purchaseOrderId,
        @NotNull Long warehouseId,
        Long locationId,
        String supplierDeliveryReference,
        String warehouseNotes,
        @NotEmpty @Valid List<GoodsReceiptItemRequest> items
) {
    public record GoodsReceiptItemRequest(
            @NotNull Long poItemId,
            @NotNull @DecimalMin("0.001") BigDecimal deliveredQuantity,
            @NotNull @DecimalMin("0.000") BigDecimal acceptedQuantity,
            String batchNumber,
            LocalDate manufacturingDate,
            LocalDate expiryDate
    ) {}
}
