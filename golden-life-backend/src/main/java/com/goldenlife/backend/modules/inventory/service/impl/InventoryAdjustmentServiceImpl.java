package com.goldenlife.backend.modules.inventory.service.impl;

import com.goldenlife.backend.modules.catalog.entity.ProductVariant;
import com.goldenlife.backend.modules.inventory.constants.InventoryConstants;
import com.goldenlife.backend.modules.inventory.domain.*;
import com.goldenlife.backend.modules.inventory.dto.request.CreateAdjustmentRequest;
import com.goldenlife.backend.modules.inventory.dto.request.ReviewAdjustmentRequest;
import com.goldenlife.backend.modules.inventory.dto.response.InventoryAdjustmentResponse;
import com.goldenlife.backend.modules.inventory.dto.response.InventoryPagedResponse;
import com.goldenlife.backend.modules.inventory.entity.InventoryAdjustment;
import com.goldenlife.backend.modules.inventory.entity.InventoryBatch;
import com.goldenlife.backend.modules.inventory.entity.InventoryStock;
import com.goldenlife.backend.modules.inventory.entity.Warehouse;
import com.goldenlife.backend.modules.inventory.enums.AdjustmentStatus;
import com.goldenlife.backend.modules.inventory.enums.AdjustmentType;
import com.goldenlife.backend.modules.inventory.enums.BatchStatus;
import com.goldenlife.backend.modules.inventory.enums.InventoryTransactionType;
import com.goldenlife.backend.modules.inventory.enums.StockDirection;
import com.goldenlife.backend.modules.inventory.exception.AdjustmentNotFoundException;
import com.goldenlife.backend.modules.inventory.exception.InsufficientStockException;
import com.goldenlife.backend.modules.inventory.exception.InventoryAdjustmentException;
import com.goldenlife.backend.modules.inventory.exception.InventoryBatchNotFoundException;
import com.goldenlife.backend.modules.inventory.mapper.InventoryMapper;
import com.goldenlife.backend.modules.inventory.repository.InventoryAdjustmentRepository;
import com.goldenlife.backend.modules.inventory.repository.InventoryBatchRepository;
import com.goldenlife.backend.modules.inventory.repository.InventoryStockRepository;
import com.goldenlife.backend.modules.inventory.service.InventoryAdjustmentService;
import com.goldenlife.backend.modules.user.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class InventoryAdjustmentServiceImpl implements InventoryAdjustmentService {

    private final InventoryAdjustmentRepository adjustmentRepository;
    private final InventoryStockRepository stockRepository;
    private final InventoryBatchRepository batchRepository;
    private final InventoryStockSupport stockSupport;
    private final FefoBatchAllocationEngine fefoEngine;
    private final InventoryLedgerService ledgerService;
    private final InventoryAlertEngine alertEngine;
    private final InventoryReferenceGenerator referenceGenerator;
    private final InventoryMapper mapper;

    public InventoryAdjustmentServiceImpl(
            InventoryAdjustmentRepository adjustmentRepository,
            InventoryStockRepository stockRepository,
            InventoryBatchRepository batchRepository,
            InventoryStockSupport stockSupport,
            FefoBatchAllocationEngine fefoEngine,
            InventoryLedgerService ledgerService,
            InventoryAlertEngine alertEngine,
            InventoryReferenceGenerator referenceGenerator,
            InventoryMapper mapper
    ) {
        this.adjustmentRepository = adjustmentRepository;
        this.stockRepository = stockRepository;
        this.batchRepository = batchRepository;
        this.stockSupport = stockSupport;
        this.fefoEngine = fefoEngine;
        this.ledgerService = ledgerService;
        this.alertEngine = alertEngine;
        this.referenceGenerator = referenceGenerator;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public InventoryAdjustmentResponse createAdjustment(CreateAdjustmentRequest request, User requestedBy) {
        Warehouse warehouse = stockSupport.requireActiveWarehouse(request.warehouseId());
        ProductVariant variant = stockSupport.requireVariant(request.variantId());
        BigDecimal physicalQty = fefoEngine.scaleQuantity(request.physicalQuantity());

        if (physicalQty.compareTo(BigDecimal.ZERO) < 0) {
            throw new InventoryAdjustmentException("Physical quantity cannot be negative");
        }

        InventoryBatch batch = null;
        BigDecimal systemQty;
        if (request.batchId() != null) {
            batch = batchRepository.findWithLockByBatchId(request.batchId())
                    .orElseThrow(() -> new InventoryBatchNotFoundException(
                            "Inventory batch not found: " + request.batchId()
                    ));
            if (!batch.getWarehouse().getWarehouseId().equals(warehouse.getWarehouseId())
                    || !batch.getVariant().getVariantId().equals(variant.getVariantId())) {
                throw new InventoryAdjustmentException("Batch does not belong to specified warehouse and variant");
            }
            systemQty = stockSupport.nonNullScaled(batch.getAvailableQuantity());
        } else {
            systemQty = stockSupport.nonNullScaled(
                    stockRepository.sumTotalQuantityByWarehouseAndVariant(
                            warehouse.getWarehouseId(), variant.getVariantId()
                    )
            );
        }

        validateAdjustmentDirection(request.adjustmentType(), systemQty, physicalQty);
        BigDecimal delta = physicalQty.subtract(systemQty).abs();

        InventoryAdjustment adjustment = new InventoryAdjustment();
        adjustment.setAdjustmentReference(referenceGenerator.nextReference(InventoryConstants.ADJ_REF_PREFIX));
        adjustment.setWarehouse(warehouse);
        adjustment.setVariant(variant);
        adjustment.setBatch(batch);
        adjustment.setAdjustmentType(request.adjustmentType());
        adjustment.setSystemQuantity(systemQty);
        adjustment.setPhysicalQuantity(physicalQty);
        adjustment.setAdjustmentQuantity(delta);
        adjustment.setAdjustmentReason(request.adjustmentReason().trim());
        adjustment.setRequestedBy(requestedBy);
        adjustment.setAdjustmentStatus(AdjustmentStatus.PENDING);

        return mapper.toAdjustmentResponse(adjustmentRepository.save(adjustment));
    }

    @Override
    @Transactional
    public InventoryAdjustmentResponse approveAdjustment(
            Long adjustmentId,
            ReviewAdjustmentRequest request,
            User approver
    ) {
        InventoryAdjustment adjustment = adjustmentRepository.findWithLockByAdjustmentId(adjustmentId)
                .orElseThrow(() -> new AdjustmentNotFoundException(
                        "Inventory adjustment not found: " + adjustmentId
                ));

        if (adjustment.getAdjustmentStatus() != AdjustmentStatus.PENDING) {
            throw new InventoryAdjustmentException(
                    "Only PENDING adjustments can be approved (current=" + adjustment.getAdjustmentStatus() + ")"
            );
        }

        Warehouse warehouse = adjustment.getWarehouse();
        ProductVariant variant = adjustment.getVariant();
        BigDecimal delta = stockSupport.nonNullScaled(adjustment.getAdjustmentQuantity());
        boolean isIncrease = adjustment.getPhysicalQuantity().compareTo(adjustment.getSystemQuantity()) > 0;

        InventoryStock stock = resolveTargetStockForAdjustment(warehouse, variant, adjustment.getBatch(), isIncrease);
        InventoryBatch batch = adjustment.getBatch() != null
                ? batchRepository.findWithLockByBatchId(adjustment.getBatch().getBatchId())
                        .orElseThrow(() -> new InventoryBatchNotFoundException("Batch not found"))
                : null;

        LocalDate today = LocalDate.now();
        InventoryTransactionType txnType;
        StockDirection direction;

        if (isIncrease) {
            stock.setTotalQuantity(stockSupport.nonNullScaled(stock.getTotalQuantity()).add(delta));
            if (batch != null) {
                batch.setReceivedQuantity(stockSupport.nonNullScaled(batch.getReceivedQuantity()).add(delta));
                stockSupport.restoreBatchAvailableQuantity(batch, delta, today);
                batchRepository.save(batch);
            }
            txnType = InventoryTransactionType.ADJUSTMENT;
            direction = StockDirection.IN;
        } else {
            applyDownwardAdjustment(adjustment.getAdjustmentType(), stock, batch, delta, today);
            if (batch != null) {
                batchRepository.save(batch);
            }
            txnType = adjustment.getAdjustmentType() == AdjustmentType.DAMAGE
                    ? InventoryTransactionType.DAMAGE
                    : InventoryTransactionType.ADJUSTMENT;
            direction = StockDirection.OUT;
        }

        stockSupport.validateStockInvariant(stock);
        stockRepository.save(stock);

        LocalDateTime now = LocalDateTime.now();
        adjustment.setApprovedBy(approver);
        adjustment.setApprovedAt(now);
        adjustment.setCompletedAt(now);
        adjustment.setAdjustmentStatus(AdjustmentStatus.COMPLETED);
        InventoryAdjustment saved = adjustmentRepository.save(adjustment);

        String notes = adjustment.getAdjustmentReason();
        if (request != null && request.notes() != null && !request.notes().isBlank()) {
            notes = notes + " | Approval note: " + request.notes().trim();
        }
        BigDecimal unitCost = batch != null && batch.getPurchaseCost() != null
                ? batch.getPurchaseCost()
                : variant.getCostPrice();

        ledgerService.recordTransaction(
                null,
                warehouse,
                stock.getLocation(),
                variant,
                batch,
                txnType,
                delta,
                direction,
                InventoryConstants.REF_TYPE_ADJUSTMENT,
                saved.getAdjustmentId(),
                unitCost,
                approver,
                notes
        );

        alertEngine.evaluateStockThresholds(stock, InventoryConstants.DEFAULT_LOW_STOCK_THRESHOLD);
        return mapper.toAdjustmentResponse(saved);
    }

    @Override
    @Transactional
    public InventoryAdjustmentResponse rejectAdjustment(
            Long adjustmentId,
            ReviewAdjustmentRequest request,
            User reviewer
    ) {
        InventoryAdjustment adjustment = adjustmentRepository.findWithLockByAdjustmentId(adjustmentId)
                .orElseThrow(() -> new AdjustmentNotFoundException(
                        "Inventory adjustment not found: " + adjustmentId
                ));

        if (adjustment.getAdjustmentStatus() != AdjustmentStatus.PENDING) {
            throw new InventoryAdjustmentException(
                    "Only PENDING adjustments can be rejected (current=" + adjustment.getAdjustmentStatus() + ")"
            );
        }

        adjustment.setApprovedBy(reviewer);
        adjustment.setApprovedAt(LocalDateTime.now());
        adjustment.setAdjustmentStatus(AdjustmentStatus.REJECTED);
        if (request != null && request.notes() != null && !request.notes().isBlank()) {
            String combined = adjustment.getAdjustmentReason() + " | Rejected: " + request.notes().trim();
            adjustment.setAdjustmentReason(combined.length() > 500 ? combined.substring(0, 500) : combined);
        }
        return mapper.toAdjustmentResponse(adjustmentRepository.save(adjustment));
    }

    @Override
    @Transactional(readOnly = true)
    public InventoryAdjustmentResponse getAdjustment(Long adjustmentId) {
        InventoryAdjustment adjustment = adjustmentRepository.findById(adjustmentId)
                .orElseThrow(() -> new AdjustmentNotFoundException(
                        "Inventory adjustment not found: " + adjustmentId
                ));
        return mapper.toAdjustmentResponse(adjustment);
    }

    @Override
    @Transactional(readOnly = true)
    public InventoryPagedResponse<InventoryAdjustmentResponse> searchAdjustments(
            Long warehouseId,
            Long variantId,
            AdjustmentStatus status,
            Pageable pageable
    ) {
        Page<InventoryAdjustmentResponse> page = adjustmentRepository
                .searchAdjustments(warehouseId, variantId, status, pageable)
                .map(mapper::toAdjustmentResponse);
        return InventoryPagedResponse.from(page);
    }

    private void validateAdjustmentDirection(AdjustmentType type, BigDecimal systemQty, BigDecimal physicalQty) {
        int cmp = physicalQty.compareTo(systemQty);
        if (cmp == 0) {
            throw new InventoryAdjustmentException(
                    "Physical quantity (" + physicalQty + ") matches system quantity; no adjustment needed"
            );
        }
        if (type == AdjustmentType.INCREASE && cmp <= 0) {
            throw new InventoryAdjustmentException("INCREASE adjustment requires physicalQuantity > systemQuantity");
        }
        if ((type == AdjustmentType.DECREASE || type == AdjustmentType.DAMAGE || type == AdjustmentType.EXPIRY)
                && cmp >= 0) {
            throw new InventoryAdjustmentException(
                    type + " adjustment requires physicalQuantity < systemQuantity"
            );
        }
    }

    private InventoryStock resolveTargetStockForAdjustment(
            Warehouse warehouse,
            ProductVariant variant,
            InventoryBatch batch,
            boolean isIncrease
    ) {
        if (batch != null && batch.getLocation() != null) {
            return stockSupport.findOrCreateLockedStock(warehouse, batch.getLocation(), variant);
        }
        List<InventoryStock> existing = stockRepository.findWithLockByWarehouseAndVariant(
                warehouse.getWarehouseId(), variant.getVariantId()
        );
        if (!existing.isEmpty()) {
            return existing.get(0);
        }
        if (isIncrease) {
            return stockSupport.findOrCreateLockedStock(warehouse, null, variant);
        }
        throw new InsufficientStockException(
                "No existing stock record found for warehouse " + warehouse.getWarehouseCode()
                        + " and variant " + variant.getSku()
        );
    }

    private void applyDownwardAdjustment(
            AdjustmentType type,
            InventoryStock stock,
            InventoryBatch batch,
            BigDecimal delta,
            LocalDate today
    ) {
        BigDecimal available = stock.computeAvailableQuantity();
        if (available.compareTo(delta) < 0) {
            throw new InsufficientStockException(
                    "Available stock (" + available + ") is insufficient for downward adjustment of " + delta
            );
        }
        if (type == AdjustmentType.DAMAGE) {
            stock.setDamagedQuantity(stockSupport.nonNullScaled(stock.getDamagedQuantity()).add(delta));
            if (batch != null) {
                BigDecimal batchAvail = stockSupport.nonNullScaled(batch.getAvailableQuantity());
                if (batchAvail.compareTo(delta) < 0) {
                    throw new InsufficientStockException("Insufficient batch quantity for damage adjustment");
                }
                batch.setAvailableQuantity(batchAvail.subtract(delta));
                batch.setDamagedQuantity(stockSupport.nonNullScaled(batch.getDamagedQuantity()).add(delta));
                if (batch.getAvailableQuantity().compareTo(BigDecimal.ZERO) == 0) {
                    batch.setBatchStatus(BatchStatus.DEPLETED);
                }
            }
        } else {
            stock.setTotalQuantity(stockSupport.nonNullScaled(stock.getTotalQuantity()).subtract(delta));
            if (batch != null) {
                BigDecimal batchAvail = stockSupport.nonNullScaled(batch.getAvailableQuantity());
                if (batchAvail.compareTo(delta) < 0) {
                    throw new InsufficientStockException("Insufficient batch quantity for adjustment");
                }
                batch.setAvailableQuantity(batchAvail.subtract(delta));
                if (type == AdjustmentType.EXPIRY || batch.isExpiredOn(today)) {
                    batch.setBatchStatus(BatchStatus.EXPIRED);
                } else if (batch.getAvailableQuantity().compareTo(BigDecimal.ZERO) == 0) {
                    batch.setBatchStatus(BatchStatus.DEPLETED);
                }
            }
        }
    }
}
