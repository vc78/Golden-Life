package com.goldenlife.backend.modules.inventory.dto.response;

import com.goldenlife.backend.modules.inventory.enums.InventoryTransactionType;
import com.goldenlife.backend.modules.inventory.enums.StockDirection;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record InventoryTransactionResponse(
        Long transactionId,
        String transactionReference,
        Long warehouseId,
        String warehouseCode,
        Long locationId,
        String locationCode,
        Long variantId,
        String sku,
        Long batchId,
        String batchNumber,
        InventoryTransactionType transactionType,
        BigDecimal quantity,
        StockDirection stockDirection,
        String referenceType,
        Long referenceId,
        BigDecimal unitCost,
        Long performedByUserId,
        String performedByName,
        String transactionNotes,
        LocalDateTime createdAt
) {
}
