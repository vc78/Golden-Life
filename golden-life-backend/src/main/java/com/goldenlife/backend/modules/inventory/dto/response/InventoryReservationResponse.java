package com.goldenlife.backend.modules.inventory.dto.response;

import com.goldenlife.backend.modules.inventory.enums.ReservationStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record InventoryReservationResponse(
        Long reservationId,
        String reservationReference,
        Long warehouseId,
        String warehouseCode,
        Long locationId,
        String locationCode,
        Long variantId,
        String sku,
        Long batchId,
        String batchNumber,
        Long orderId,
        BigDecimal reservedQuantity,
        ReservationStatus reservationStatus,
        LocalDateTime reservedAt,
        LocalDateTime expiresAt,
        LocalDateTime releasedAt,
        String notes,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
