package com.goldenlife.backend.modules.inventory.dto.response;

import com.goldenlife.backend.modules.inventory.enums.AlertSeverity;
import com.goldenlife.backend.modules.inventory.enums.AlertStatus;
import com.goldenlife.backend.modules.inventory.enums.AlertType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record InventoryAlertResponse(
        Long alertId,
        String alertReference,
        Long warehouseId,
        String warehouseCode,
        Long locationId,
        Long variantId,
        String sku,
        Long batchId,
        String batchNumber,
        AlertType alertType,
        AlertSeverity alertSeverity,
        String alertMessage,
        BigDecimal thresholdQuantity,
        BigDecimal currentQuantity,
        AlertStatus alertStatus,
        Long assignedToUserId,
        String assignedToName,
        LocalDateTime acknowledgedAt,
        LocalDateTime resolvedAt,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
