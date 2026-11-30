package com.goldenlife.backend.modules.inventory.service.impl;

import com.goldenlife.backend.modules.catalog.entity.ProductVariant;
import com.goldenlife.backend.modules.inventory.constants.InventoryConstants;
import com.goldenlife.backend.modules.inventory.domain.FefoBatchAllocationEngine;
import com.goldenlife.backend.modules.inventory.domain.InventoryAlertEngine;
import com.goldenlife.backend.modules.inventory.domain.InventoryLedgerService;
import com.goldenlife.backend.modules.inventory.domain.InventoryStockSupport;
import com.goldenlife.backend.modules.inventory.dto.request.StockIssueRequest;
import com.goldenlife.backend.modules.inventory.dto.request.StockReceiptRequest;
import com.goldenlife.backend.modules.inventory.dto.request.UpdateBatchStatusRequest;
import com.goldenlife.backend.modules.inventory.dto.response.*;
import com.goldenlife.backend.modules.inventory.entity.*;
import com.goldenlife.backend.modules.inventory.enums.*;
import com.goldenlife.backend.modules.inventory.exception.*;
import com.goldenlife.backend.modules.inventory.mapper.InventoryMapper;
import com.goldenlife.backend.modules.inventory.repository.InventoryBatchRepository;
import com.goldenlife.backend.modules.inventory.repository.InventoryStockRepository;
import com.goldenlife.backend.modules.inventory.service.InventoryStockService;
import com.goldenlife.backend.modules.user.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class InventoryStockServiceImpl implements InventoryStockService {

    private final InventoryStockRepository stockRepository;
    private final InventoryBatchRepository batchRepository;
    private final InventoryStockSupport stockSupport;
    private final FefoBatchAllocationEngine fefoEngine;
    private final InventoryLedgerService ledgerService;
    private final InventoryAlertEngine alertEngine;
    private final InventoryMapper mapper;

    public InventoryStockServiceImpl(
            InventoryStockRepository stockRepository,
            InventoryBatchRepository batchRepository,
            InventoryStockSupport stockSupport,
            FefoBatchAllocationEngine fefoEngine,
            InventoryLedgerService ledgerService,
            InventoryAlertEngine alertEngine,
            InventoryMapper mapper
    ) {
        this.stockRepository = stockRepository;
        this.batchRepository = batchRepository;
        this.stockSupport = stockSupport;
        this.fefoEngine = fefoEngine;
        this.ledgerService = ledgerService;
        this.alertEngine = alertEngine;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public InventoryStockResponse recordInboundReceipt(StockReceiptRequest request, User performedBy) {
        BigDecimal qty = fefoEngine.scaleQuantity(request.quantity());
        if (qty.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidStockMovementException("Receipt quantity must be greater than zero");
        }

        InventoryTransactionType txnType = request.transactionType() != null
                ? request.transactionType()
                : InventoryTransactionType.PURCHASE_RECEIPT;
        if (txnType != InventoryTransactionType.PURCHASE_RECEIPT
                && txnType != InventoryTransactionType.CUSTOMER_RETURN) {
            throw new InvalidStockMovementException(
                    "Inbound receipt only supports PURCHASE_RECEIPT or CUSTOMER_RETURN"
            );
        }

        if (request.goodsReceiptItemId() != null
                && batchRepository.existsByGoodsReceiptItemId(request.goodsReceiptItemId())) {
            throw new DuplicateInventoryTransactionException(
                    "Goods receipt item " + request.goodsReceiptItemId() + " has already been posted to inventory"
            );
        }

        validateBatchDates(request.manufacturingDate(), request.expiryDate());
        LocalDate today = LocalDate.now();
        if (txnType == InventoryTransactionType.PURCHASE_RECEIPT
                && request.expiryDate() != null
                && request.expiryDate().isBefore(today)) {
            throw new ExpiredBatchException(
                    "Cannot receive already expired stock (expiryDate=" + request.expiryDate() + ")"
            );
        }

        Warehouse warehouse = stockSupport.requireActiveWarehouse(request.warehouseId());
        WarehouseLocation location = stockSupport.resolveOptionalActiveLocation(warehouse, request.locationId());
        ProductVariant variant = stockSupport.requireActiveVariant(request.variantId());

        InventoryStock stock = stockSupport.findOrCreateLockedStock(warehouse, location, variant);

        InventoryBatch batch = null;
        if (request.batchNumber() != null && !request.batchNumber().isBlank()) {
            batch = upsertInboundBatch(warehouse, location, variant, request, qty, today);
        }

        stock.setTotalQuantity(stockSupport.nonNullScaled(stock.getTotalQuantity()).add(qty));
        stockSupport.validateStockInvariant(stock);
        InventoryStock savedStock = stockRepository.save(stock);

        String refType = request.referenceType() != null && !request.referenceType().isBlank()
                ? request.referenceType().trim()
                : (request.goodsReceiptItemId() != null
                        ? InventoryConstants.REF_TYPE_GOODS_RECEIPT_ITEM
                        : null);
        Long refId = request.referenceId() != null ? request.referenceId() : request.goodsReceiptItemId();
        BigDecimal unitCost = request.purchaseCost() != null ? request.purchaseCost() : variant.getCostPrice();

        ledgerService.recordTransaction(
                request.transactionReference(),
                warehouse,
                location,
                variant,
                batch,
                txnType,
                qty,
                StockDirection.IN,
                refType,
                refId,
                unitCost,
                performedBy,
                request.notes()
        );

        return mapper.toStockResponse(savedStock);
    }

    @Override
    @Transactional
    public List<InventoryTransactionResponse> recordOutboundIssue(StockIssueRequest request, User performedBy) {
        BigDecimal qty = fefoEngine.scaleQuantity(request.quantity());
        if (qty.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidStockMovementException("Issue quantity must be greater than zero");
        }

        InventoryTransactionType txnType = request.transactionType() != null
                ? request.transactionType()
                : InventoryTransactionType.SALE;
        if (txnType != InventoryTransactionType.SALE
                && txnType != InventoryTransactionType.SUPPLIER_RETURN
                && txnType != InventoryTransactionType.DAMAGE) {
            throw new InvalidStockMovementException(
                    "Outbound issue only supports SALE, SUPPLIER_RETURN, or DAMAGE"
            );
        }

        Warehouse warehouse = stockSupport.requireActiveWarehouse(request.warehouseId());
        WarehouseLocation location = stockSupport.resolveOptionalActiveLocation(warehouse, request.locationId());
        ProductVariant variant = stockSupport.requireVariant(request.variantId());

        List<InventoryStock> lockedStocks = stockSupport.lockWarehouseVariantStocks(warehouse, location, variant);
        if (lockedStocks.isEmpty()) {
            throw new InsufficientStockException(
                    "No stock record exists for SKU " + variant.getSku()
                            + " in warehouse " + warehouse.getWarehouseCode()
            );
        }

        BigDecimal totalAvailable = lockedStocks.stream()
                .map(InventoryStock::computeAvailableQuantity)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (totalAvailable.compareTo(qty) < 0) {
            throw new InsufficientStockException(
                    "Insufficient available stock for SKU " + variant.getSku() + " in warehouse "
                            + warehouse.getWarehouseCode() + ": available=" + totalAvailable + ", requested=" + qty
            );
        }

        LocalDate today = LocalDate.now();
        List<FefoBatchAllocationEngine.BatchAllocation> batchAllocations = resolveOutboundBatchAllocations(
                warehouse, variant, request.batchId(), qty, txnType, today
        );

        // Apply stock deductions deterministically across locked stock rows
        InventoryStock lastMutatedStock = deductFromLockedStocks(lockedStocks, qty, txnType);

        List<InventoryTransactionResponse> transactions = new ArrayList<>();
        if (batchAllocations.isEmpty()) {
            InventoryTransaction txn = ledgerService.recordTransaction(
                    request.transactionReference(),
                    warehouse,
                    lastMutatedStock.getLocation(),
                    variant,
                    null,
                    txnType,
                    qty,
                    StockDirection.OUT,
                    request.referenceType(),
                    request.referenceId(),
                    variant.getCostPrice(),
                    performedBy,
                    request.notes()
            );
            transactions.add(mapper.toTransactionResponse(txn));
        } else {
            int idx = 1;
            for (FefoBatchAllocationEngine.BatchAllocation alloc : batchAllocations) {
                InventoryBatch batch = alloc.batch();
                if (txnType == InventoryTransactionType.DAMAGE) {
                    batch.setDamagedQuantity(stockSupport.nonNullScaled(batch.getDamagedQuantity())
                            .add(alloc.allocatedQuantity()));
                }
                batchRepository.save(batch);

                String customRef = buildSplitTransactionRef(
                        request.transactionReference(), batchAllocations.size(), idx++
                );
                BigDecimal unitCost = batch.getPurchaseCost() != null
                        ? batch.getPurchaseCost()
                        : variant.getCostPrice();
                InventoryTransaction txn = ledgerService.recordTransaction(
                        customRef,
                        warehouse,
                        batch.getLocation() != null ? batch.getLocation() : lastMutatedStock.getLocation(),
                        variant,
                        batch,
                        txnType,
                        alloc.allocatedQuantity(),
                        StockDirection.OUT,
                        request.referenceType(),
                        request.referenceId(),
                        unitCost,
                        performedBy,
                        request.notes()
                );
                transactions.add(mapper.toTransactionResponse(txn));
            }
        }

        for (InventoryStock stock : lockedStocks) {
            alertEngine.evaluateStockThresholds(stock, InventoryConstants.DEFAULT_LOW_STOCK_THRESHOLD);
        }

        return transactions;
    }

    @Override
    @Transactional(readOnly = true)
    public InventoryStockResponse getStockById(Long inventoryStockId) {
        InventoryStock stock = stockRepository.findById(inventoryStockId)
                .orElseThrow(() -> new InventoryNotFoundException("Inventory stock record not found: " + inventoryStockId));
        return mapper.toStockResponse(stock);
    }

    @Override
    @Transactional(readOnly = true)
    public InventoryPagedResponse<InventoryStockResponse> searchStock(
            Long warehouseId,
            Long variantId,
            String sku,
            BigDecimal lowStockThreshold,
            Pageable pageable
    ) {
        String cleanSku = (sku != null && !sku.isBlank()) ? sku.trim() : null;
        Page<InventoryStockResponse> page = stockRepository
                .searchStock(warehouseId, variantId, cleanSku, lowStockThreshold, pageable)
                .map(mapper::toStockResponse);
        return InventoryPagedResponse.from(page);
    }

    @Override
    @Transactional(readOnly = true)
    public VariantAvailabilityResponse getVariantAvailability(Long variantId) {
        stockSupport.requireVariant(variantId);
        BigDecimal totalAvailable = stockSupport.nonNullScaled(
                stockRepository.sumAvailableQuantityByVariantId(variantId, WarehouseStatus.ACTIVE)
        );
        return new VariantAvailabilityResponse(
                variantId,
                totalAvailable,
                totalAvailable.compareTo(BigDecimal.ZERO) > 0
        );
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isVariantAvailable(Long variantId, BigDecimal requestedQuantity) {
        if (variantId == null || requestedQuantity == null || requestedQuantity.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }
        BigDecimal totalAvailable = stockRepository.sumAvailableQuantityByVariantId(variantId, WarehouseStatus.ACTIVE);
        return totalAvailable != null && totalAvailable.compareTo(requestedQuantity) >= 0;
    }

    @Override
    @Transactional(readOnly = true)
    public InventoryPagedResponse<InventoryBatchResponse> searchBatches(
            Long warehouseId,
            Long variantId,
            BatchStatus status,
            Pageable pageable
    ) {
        Page<InventoryBatchResponse> page = batchRepository
                .searchBatches(warehouseId, variantId, status, pageable)
                .map(mapper::toBatchResponse);
        return InventoryPagedResponse.from(page);
    }

    @Override
    @Transactional
    public InventoryBatchResponse updateBatchStatus(Long batchId, UpdateBatchStatusRequest request, User performedBy) {
        InventoryBatch batch = batchRepository.findWithLockByBatchId(batchId)
                .orElseThrow(() -> new InventoryBatchNotFoundException("Inventory batch not found: " + batchId));

        if (request.batchStatus() == BatchStatus.DEPLETED
                && batch.getAvailableQuantity().compareTo(BigDecimal.ZERO) > 0) {
            throw new InvalidStockMovementException(
                    "Cannot manually mark a batch DEPLETED while available quantity remains positive"
            );
        }

        batch.setBatchStatus(request.batchStatus());
        InventoryBatch saved = batchRepository.save(batch);
        return mapper.toBatchResponse(saved);
    }

    private InventoryBatch upsertInboundBatch(
            Warehouse warehouse,
            WarehouseLocation location,
            ProductVariant variant,
            StockReceiptRequest request,
            BigDecimal qty,
            LocalDate today
    ) {
        String normalizedBatchNo = request.batchNumber().trim();
        return batchRepository.findWithLockByWarehouseVariantAndBatchNumber(
                        warehouse.getWarehouseId(), variant.getVariantId(), normalizedBatchNo)
                .map(existing -> {
                    if (existing.getBatchStatus() == BatchStatus.RECALLED
                            || existing.getBatchStatus() == BatchStatus.QUARANTINED) {
                        throw new InvalidStockMovementException(
                                "Cannot add stock into batch " + normalizedBatchNo
                                        + " with status " + existing.getBatchStatus()
                        );
                    }
                    if (existing.isExpiredOn(today)) {
                        existing.setBatchStatus(BatchStatus.EXPIRED);
                        throw new ExpiredBatchException("Cannot add stock into expired batch " + normalizedBatchNo);
                    }
                    existing.setReceivedQuantity(stockSupport.nonNullScaled(existing.getReceivedQuantity()).add(qty));
                    stockSupport.restoreBatchAvailableQuantity(existing, qty, today);
                    if (location != null && existing.getLocation() == null) {
                        existing.setLocation(location);
                    }
                    if (request.purchaseCost() != null) {
                        existing.setPurchaseCost(request.purchaseCost().setScale(2, RoundingMode.HALF_UP));
                    }
                    return batchRepository.save(existing);
                })
                .orElseGet(() -> {
                    InventoryBatch created = new InventoryBatch();
                    created.setWarehouse(warehouse);
                    created.setLocation(location);
                    created.setVariant(variant);
                    created.setSupplierId(request.supplierId());
                    created.setGoodsReceiptItemId(request.goodsReceiptItemId());
                    created.setBatchNumber(normalizedBatchNo);
                    created.setManufacturingDate(request.manufacturingDate());
                    created.setExpiryDate(request.expiryDate());
                    created.setReceivedQuantity(qty);
                    created.setAvailableQuantity(qty);
                    created.setDamagedQuantity(InventoryConstants.ZERO_QTY);
                    if (request.purchaseCost() != null) {
                        created.setPurchaseCost(request.purchaseCost().setScale(2, RoundingMode.HALF_UP));
                    }
                    created.setBatchStatus(BatchStatus.ACTIVE);
                    return batchRepository.save(created);
                });
    }

    private List<FefoBatchAllocationEngine.BatchAllocation> resolveOutboundBatchAllocations(
            Warehouse warehouse,
            ProductVariant variant,
            Long explicitBatchId,
            BigDecimal qty,
            InventoryTransactionType txnType,
            LocalDate today
    ) {
        if (explicitBatchId != null) {
            InventoryBatch batch = batchRepository.findWithLockByBatchId(explicitBatchId)
                    .orElseThrow(() -> new InventoryBatchNotFoundException(
                            "Inventory batch not found: " + explicitBatchId
                    ));
            if (!batch.getWarehouse().getWarehouseId().equals(warehouse.getWarehouseId())
                    || !batch.getVariant().getVariantId().equals(variant.getVariantId())) {
                throw new InvalidStockMovementException(
                        "Batch " + explicitBatchId + " does not belong to warehouse "
                                + warehouse.getWarehouseCode() + " and variant " + variant.getSku()
                );
            }
            if (txnType == InventoryTransactionType.SALE) {
                fefoEngine.allocateExplicitBatch(batch, qty, today);
            } else {
                // SUPPLIER_RETURN or DAMAGE: allow deducting active/quarantined/expired batch up to available qty
                BigDecimal avail = stockSupport.nonNullScaled(batch.getAvailableQuantity());
                if (avail.compareTo(qty) < 0) {
                    throw new InsufficientStockException(
                            "Batch " + batch.getBatchNumber() + " has only " + avail + " available; requested " + qty
                    );
                }
                BigDecimal updated = avail.subtract(qty);
                batch.setAvailableQuantity(updated);
                if (updated.compareTo(BigDecimal.ZERO) == 0 && batch.getBatchStatus() == BatchStatus.ACTIVE) {
                    batch.setBatchStatus(BatchStatus.DEPLETED);
                }
            }
            return List.of(new FefoBatchAllocationEngine.BatchAllocation(batch, qty));
        }

        List<InventoryBatch> batches = batchRepository.findWithLockFefoBatchesByWarehouseAndVariant(
                warehouse.getWarehouseId(), variant.getVariantId());
        if (batches.isEmpty()) {
            return List.of();
        }
        return fefoEngine.allocateFefo(batches, qty, today);
    }

    private InventoryStock deductFromLockedStocks(
            List<InventoryStock> lockedStocks,
            BigDecimal qty,
            InventoryTransactionType txnType
    ) {
        BigDecimal remaining = qty;
        InventoryStock lastMutated = lockedStocks.get(0);
        for (InventoryStock stock : lockedStocks) {
            if (remaining.compareTo(BigDecimal.ZERO) <= 0) {
                break;
            }
            BigDecimal available = stock.computeAvailableQuantity();
            if (available.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            BigDecimal take = remaining.min(available);
            if (txnType == InventoryTransactionType.DAMAGE) {
                stock.setDamagedQuantity(stockSupport.nonNullScaled(stock.getDamagedQuantity()).add(take));
            } else {
                stock.setTotalQuantity(stockSupport.nonNullScaled(stock.getTotalQuantity()).subtract(take));
            }
            stockSupport.validateStockInvariant(stock);
            stockRepository.save(stock);
            lastMutated = stock;
            remaining = remaining.subtract(take);
        }
        if (remaining.compareTo(BigDecimal.ZERO) > 0) {
            throw new InsufficientStockException("Unable to deduct requested stock quantity");
        }
        return lastMutated;
    }

    private String buildSplitTransactionRef(String baseRef, int totalParts, int index) {
        if (baseRef == null || baseRef.isBlank()) {
            return null;
        }
        String trimmed = baseRef.trim();
        return totalParts == 1 ? trimmed : trimmed + "-" + index;
    }

    private void validateBatchDates(LocalDate mfg, LocalDate exp) {
        if (mfg != null && exp != null && exp.isBefore(mfg)) {
            throw new InvalidStockMovementException(
                    "Expiry date (" + exp + ") cannot precede manufacturing date (" + mfg + ")"
            );
        }
    }
}
