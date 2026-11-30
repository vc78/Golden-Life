package com.goldenlife.backend.modules.inventory.dto.response;

import java.math.BigDecimal;

public record StockTransferItemResponse(
        Long transferItemId,
        Long variantId,
        String sku,
        String variantName,
        Long sourceBatchId,
        String sourceBatchNumber,
        Long destinationBatchId,
        String destinationBatchNumber,
        BigDecimal requestedQuantity,
        BigDecimal dispatchedQuantity,
        BigDecimal receivedQuantity,
        BigDecimal damagedQuantity,
        String itemNotes
) {
}
