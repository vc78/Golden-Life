package com.goldenlife.backend.modules.inventory.dto.response;

import java.math.BigDecimal;

public record WarehouseStockSummaryResponse(
        Long warehouseId,
        String warehouseCode,
        String warehouseName,
        long distinctVariantsCount,
        BigDecimal totalQuantity,
        BigDecimal reservedQuantity,
        BigDecimal damagedQuantity,
        BigDecimal availableQuantity
) {
}
