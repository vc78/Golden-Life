package com.goldenlife.backend.modules.inventory.dto.response;

import com.goldenlife.backend.modules.inventory.enums.BatchStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record InventoryBatchResponse(
        Long batchId,
        Long warehouseId,
        String warehouseCode,
        Long locationId,
        String locationCode,
        Long variantId,
        String sku,
        String variantName,
        Long supplierId,
        Long goodsReceiptItemId,
        String batchNumber,
        LocalDate manufacturingDate,
        LocalDate expiryDate,
        BigDecimal receivedQuantity,
        BigDecimal availableQuantity,
        BigDecimal damagedQuantity,
        BigDecimal purchaseCost,
        BatchStatus batchStatus,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
