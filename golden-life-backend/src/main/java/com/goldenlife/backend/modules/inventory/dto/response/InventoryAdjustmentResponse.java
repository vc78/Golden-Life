package com.goldenlife.backend.modules.inventory.dto.response;

import com.goldenlife.backend.modules.inventory.enums.AdjustmentStatus;
import com.goldenlife.backend.modules.inventory.enums.AdjustmentType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record InventoryAdjustmentResponse(
        Long adjustmentId,
        String adjustmentReference,
        Long warehouseId,
        String warehouseCode,
        Long variantId,
        String sku,
        Long batchId,
        String batchNumber,
        AdjustmentType adjustmentType,
        BigDecimal systemQuantity,
        BigDecimal physicalQuantity,
        BigDecimal adjustmentQuantity,
        String adjustmentReason,
        Long requestedByUserId,
        String requestedByName,
        Long approvedByUserId,
        String approvedByName,
        AdjustmentStatus adjustmentStatus,
        LocalDateTime approvedAt,
        LocalDateTime completedAt,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
