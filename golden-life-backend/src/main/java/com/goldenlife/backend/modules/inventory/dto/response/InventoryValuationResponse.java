package com.goldenlife.backend.modules.inventory.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record InventoryValuationResponse(
        BigDecimal totalValuationAmount,
        List<WarehouseValuationItemResponse> warehouses,
        LocalDateTime generatedAt
) {
}
