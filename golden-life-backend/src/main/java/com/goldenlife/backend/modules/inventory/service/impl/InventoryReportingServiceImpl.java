package com.goldenlife.backend.modules.inventory.service.impl;

import com.goldenlife.backend.modules.inventory.constants.InventoryConstants;
import com.goldenlife.backend.modules.inventory.domain.InventoryStockSupport;
import com.goldenlife.backend.modules.inventory.dto.response.*;
import com.goldenlife.backend.modules.inventory.entity.InventoryBatch;
import com.goldenlife.backend.modules.inventory.entity.InventoryStock;
import com.goldenlife.backend.modules.inventory.entity.Warehouse;
import com.goldenlife.backend.modules.inventory.enums.InventoryTransactionType;
import com.goldenlife.backend.modules.inventory.enums.StockDirection;
import com.goldenlife.backend.modules.inventory.mapper.InventoryMapper;
import com.goldenlife.backend.modules.inventory.repository.InventoryBatchRepository;
import com.goldenlife.backend.modules.inventory.repository.InventoryStockRepository;
import com.goldenlife.backend.modules.inventory.repository.InventoryTransactionRepository;
import com.goldenlife.backend.modules.inventory.service.InventoryReportingService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class InventoryReportingServiceImpl implements InventoryReportingService {

    private final InventoryStockRepository stockRepository;
    private final InventoryBatchRepository batchRepository;
    private final InventoryTransactionRepository transactionRepository;
    private final InventoryStockSupport stockSupport;
    private final InventoryMapper mapper;

    public InventoryReportingServiceImpl(
            InventoryStockRepository stockRepository,
            InventoryBatchRepository batchRepository,
            InventoryTransactionRepository transactionRepository,
            InventoryStockSupport stockSupport,
            InventoryMapper mapper
    ) {
        this.stockRepository = stockRepository;
        this.batchRepository = batchRepository;
        this.transactionRepository = transactionRepository;
        this.stockSupport = stockSupport;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public WarehouseStockSummaryResponse getWarehouseStockSummary(Long warehouseId) {
        Warehouse warehouse = stockSupport.requireWarehouse(warehouseId);
        List<InventoryStock> rows = stockRepository.findAllByWarehouseWithDetails(warehouseId);

        BigDecimal totalQty = BigDecimal.ZERO.setScale(3, RoundingMode.HALF_UP);
        BigDecimal reservedQty = BigDecimal.ZERO.setScale(3, RoundingMode.HALF_UP);
        BigDecimal damagedQty = BigDecimal.ZERO.setScale(3, RoundingMode.HALF_UP);
        Set<Long> distinctVariants = new HashSet<>();

        for (InventoryStock row : rows) {
            distinctVariants.add(row.getVariant().getVariantId());
            totalQty = totalQty.add(stockSupport.nonNullScaled(row.getTotalQuantity()));
            reservedQty = reservedQty.add(stockSupport.nonNullScaled(row.getReservedQuantity()));
            damagedQty = damagedQty.add(stockSupport.nonNullScaled(row.getDamagedQuantity()));
        }
        BigDecimal availableQty = totalQty.subtract(reservedQty).subtract(damagedQty);

        return new WarehouseStockSummaryResponse(
                warehouse.getWarehouseId(),
                warehouse.getWarehouseCode(),
                warehouse.getWarehouseName(),
                distinctVariants.size(),
                totalQty,
                reservedQty,
                damagedQty,
                availableQty
        );
    }

    @Override
    @Transactional(readOnly = true)
    public InventoryValuationResponse getInventoryValuation(Long warehouseId) {
        if (warehouseId != null) {
            stockSupport.requireWarehouse(warehouseId);
        }
        List<InventoryBatch> batches = batchRepository.findValuationEligibleBatches(warehouseId);

        Map<Long, ValuationAccumulator> byWarehouse = new LinkedHashMap<>();
        BigDecimal grandTotal = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        for (InventoryBatch batch : batches) {
            Warehouse w = batch.getWarehouse();
            ValuationAccumulator acc = byWarehouse.computeIfAbsent(
                    w.getWarehouseId(),
                    id -> new ValuationAccumulator(w.getWarehouseId(), w.getWarehouseCode(), w.getWarehouseName())
            );

            BigDecimal qty = stockSupport.nonNullScaled(batch.getAvailableQuantity());
            BigDecimal unitCost = batch.getPurchaseCost() != null
                    ? batch.getPurchaseCost()
                    : (batch.getVariant().getCostPrice() != null ? batch.getVariant().getCostPrice() : BigDecimal.ZERO);
            BigDecimal value = qty.multiply(unitCost).setScale(2, RoundingMode.HALF_UP);

            acc.batchCount++;
            acc.totalQuantity = acc.totalQuantity.add(qty);
            acc.valuation = acc.valuation.add(value);
            grandTotal = grandTotal.add(value);
        }

        List<WarehouseValuationItemResponse> items = byWarehouse.values().stream()
                .map(a -> new WarehouseValuationItemResponse(
                        a.warehouseId,
                        a.warehouseCode,
                        a.warehouseName,
                        a.batchCount,
                        a.totalQuantity,
                        a.valuation
                ))
                .toList();

        return new InventoryValuationResponse(grandTotal, items, LocalDateTime.now());
    }

    @Override
    @Transactional(readOnly = true)
    public List<InventoryStockResponse> getLowStockReport(Long warehouseId, BigDecimal threshold) {
        BigDecimal effectiveThreshold = threshold != null
                ? threshold
                : InventoryConstants.DEFAULT_LOW_STOCK_THRESHOLD;
        return stockRepository.findLowStockRows(warehouseId, effectiveThreshold).stream()
                .map(mapper::toStockResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<InventoryBatchResponse> getExpiringBatchesReport(Long warehouseId, int warningDays) {
        int days = warningDays > 0 ? warningDays : InventoryConstants.DEFAULT_EXPIRY_WARNING_DAYS;
        LocalDate cutoff = LocalDate.now().plusDays(days);
        return batchRepository.findActiveBatchesExpiringOnOrBefore(cutoff).stream()
                .filter(b -> warehouseId == null || b.getWarehouse().getWarehouseId().equals(warehouseId))
                .map(mapper::toBatchResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public InventoryPagedResponse<InventoryTransactionResponse> getMovementReport(
            Long warehouseId,
            Long variantId,
            InventoryTransactionType transactionType,
            StockDirection direction,
            LocalDateTime fromDate,
            LocalDateTime toDate,
            Pageable pageable
    ) {
        Page<InventoryTransactionResponse> page = transactionRepository
                .searchTransactions(warehouseId, variantId, transactionType, direction, fromDate, toDate, pageable)
                .map(mapper::toTransactionResponse);
        return InventoryPagedResponse.from(page);
    }

    private static final class ValuationAccumulator {
        final Long warehouseId;
        final String warehouseCode;
        final String warehouseName;
        long batchCount = 0;
        BigDecimal totalQuantity = BigDecimal.ZERO.setScale(3, RoundingMode.HALF_UP);
        BigDecimal valuation = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        ValuationAccumulator(Long warehouseId, String warehouseCode, String warehouseName) {
            this.warehouseId = warehouseId;
            this.warehouseCode = warehouseCode;
            this.warehouseName = warehouseName;
        }
    }
}
