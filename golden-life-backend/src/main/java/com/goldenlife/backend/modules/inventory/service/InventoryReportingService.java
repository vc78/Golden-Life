package com.goldenlife.backend.modules.inventory.service;

import com.goldenlife.backend.modules.inventory.dto.response.*;
import com.goldenlife.backend.modules.inventory.enums.InventoryTransactionType;
import com.goldenlife.backend.modules.inventory.enums.StockDirection;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface InventoryReportingService {

    WarehouseStockSummaryResponse getWarehouseStockSummary(Long warehouseId);

    InventoryValuationResponse getInventoryValuation(Long warehouseId);

    List<InventoryStockResponse> getLowStockReport(Long warehouseId, BigDecimal threshold);

    List<InventoryBatchResponse> getExpiringBatchesReport(Long warehouseId, int warningDays);

    InventoryPagedResponse<InventoryTransactionResponse> getMovementReport(
            Long warehouseId,
            Long variantId,
            InventoryTransactionType transactionType,
            StockDirection direction,
            LocalDateTime fromDate,
            LocalDateTime toDate,
            Pageable pageable
    );
}
