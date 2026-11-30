package com.goldenlife.backend.modules.inventory.dto.response;

import java.math.BigDecimal;

public record WarehouseValuationItemResponse(
        Long warehouseId,
        String warehouseCode,
        String warehouseName,
        long activeBatchCount,
        BigDecimal totalBatchAvailableQuantity,
        BigDecimal valuationAmount
) {
}
