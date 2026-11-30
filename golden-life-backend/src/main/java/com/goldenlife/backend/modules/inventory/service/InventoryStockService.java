package com.goldenlife.backend.modules.inventory.service;

import com.goldenlife.backend.modules.inventory.dto.request.StockIssueRequest;
import com.goldenlife.backend.modules.inventory.dto.request.StockReceiptRequest;
import com.goldenlife.backend.modules.inventory.dto.request.UpdateBatchStatusRequest;
import com.goldenlife.backend.modules.inventory.dto.response.*;
import com.goldenlife.backend.modules.inventory.enums.BatchStatus;
import com.goldenlife.backend.modules.user.entity.User;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;

public interface InventoryStockService {

    InventoryStockResponse recordInboundReceipt(StockReceiptRequest request, User performedBy);

    List<InventoryTransactionResponse> recordOutboundIssue(StockIssueRequest request, User performedBy);

    InventoryStockResponse getStockById(Long inventoryStockId);

    InventoryPagedResponse<InventoryStockResponse> searchStock(
            Long warehouseId,
            Long variantId,
            String sku,
            BigDecimal lowStockThreshold,
            Pageable pageable
    );

    VariantAvailabilityResponse getVariantAvailability(Long variantId);

    boolean isVariantAvailable(Long variantId, BigDecimal requestedQuantity);

    InventoryPagedResponse<InventoryBatchResponse> searchBatches(
            Long warehouseId,
            Long variantId,
            BatchStatus status,
            Pageable pageable
    );

    InventoryBatchResponse updateBatchStatus(Long batchId, UpdateBatchStatusRequest request, User performedBy);
}
