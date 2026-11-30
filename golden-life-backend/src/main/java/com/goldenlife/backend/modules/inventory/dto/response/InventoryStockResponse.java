package com.goldenlife.backend.modules.inventory.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record InventoryStockResponse(
        Long inventoryStockId,
        Long warehouseId,
        String warehouseCode,
        String warehouseName,
        Long locationId,
        String locationCode,
        Long variantId,
        String sku,
        String variantName,
        BigDecimal totalQuantity,
        BigDecimal reservedQuantity,
        BigDecimal damagedQuantity,
        BigDecimal availableQuantity,
        LocalDateTime lastStockUpdatedAt,
        LocalDateTime createdAt
) {
}
