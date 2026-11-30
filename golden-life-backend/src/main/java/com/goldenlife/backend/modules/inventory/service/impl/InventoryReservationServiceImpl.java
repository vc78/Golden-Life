package com.goldenlife.backend.modules.inventory.service.impl;

import com.goldenlife.backend.modules.catalog.entity.ProductVariant;
import com.goldenlife.backend.modules.inventory.constants.InventoryConstants;
import com.goldenlife.backend.modules.inventory.domain.*;
import com.goldenlife.backend.modules.inventory.dto.request.ReserveStockRequest;
import com.goldenlife.backend.modules.inventory.dto.response.InventoryPagedResponse;
import com.goldenlife.backend.modules.inventory.dto.response.InventoryReservationResponse;
import com.goldenlife.backend.modules.inventory.dto.response.InventoryTransactionResponse;
import com.goldenlife.backend.modules.inventory.entity.*;
import com.goldenlife.backend.modules.inventory.enums.BatchStatus;
import com.goldenlife.backend.modules.inventory.enums.InventoryTransactionType;
import com.goldenlife.backend.modules.inventory.enums.ReservationStatus;
import com.goldenlife.backend.modules.inventory.enums.StockDirection;
import com.goldenlife.backend.modules.inventory.exception.*;
import com.goldenlife.backend.modules.inventory.mapper.InventoryMapper;
import com.goldenlife.backend.modules.inventory.repository.InventoryBatchRepository;
import com.goldenlife.backend.modules.inventory.repository.InventoryReservationRepository;
import com.goldenlife.backend.modules.inventory.repository.InventoryStockRepository;
import com.goldenlife.backend.modules.inventory.service.InventoryReservationService;
import com.goldenlife.backend.modules.order.integration.OrderInventoryReservationPort;
import com.goldenlife.backend.modules.user.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class InventoryReservationServiceImpl implements InventoryReservationService {

    private final InventoryReservationRepository reservationRepository;
    private final InventoryStockRepository stockRepository;
    private final InventoryBatchRepository batchRepository;
    private final InventoryStockSupport stockSupport;
    private final FefoBatchAllocationEngine fefoEngine;
    private final InventoryLedgerService ledgerService;
    private final InventoryAlertEngine alertEngine;
    private final InventoryReferenceGenerator referenceGenerator;
    private final InventoryMapper mapper;

    public InventoryReservationServiceImpl(
            InventoryReservationRepository reservationRepository,
            InventoryStockRepository stockRepository,
            InventoryBatchRepository batchRepository,
            InventoryStockSupport stockSupport,
            FefoBatchAllocationEngine fefoEngine,
            InventoryLedgerService ledgerService,
            InventoryAlertEngine alertEngine,
            InventoryReferenceGenerator referenceGenerator,
            InventoryMapper mapper
    ) {
        this.reservationRepository = reservationRepository;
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
    public InventoryReservationResponse reserveStock(ReserveStockRequest request) {
        BigDecimal qty = fefoEngine.scaleQuantity(request.quantity());
        if (qty.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InventoryReservationException("Reserved quantity must be greater than zero");
        }
        ProductVariant variant = stockSupport.requireVariant(request.variantId());
        int ttlMinutes = request.ttlMinutes() != null
                ? request.ttlMinutes()
                : InventoryConstants.DEFAULT_RESERVATION_TTL_MINUTES;

        InventoryStock targetStock;
        InventoryBatch pinnedBatch = null;
        if (request.warehouseId() != null) {
            Warehouse warehouse = stockSupport.requireActiveWarehouse(request.warehouseId());
            WarehouseLocation location = stockSupport.resolveOptionalActiveLocation(warehouse, request.locationId());
            if (request.batchId() != null) {
                pinnedBatch = validatePinnedBatchForReservation(warehouse, variant, request.batchId(), qty);
            }
            List<InventoryStock> stocks = stockSupport.lockWarehouseVariantStocks(warehouse, location, variant);
            targetStock = stocks.stream()
                    .filter(s -> s.computeAvailableQuantity().compareTo(qty) >= 0)
                    .findFirst()
                    .orElseThrow(() -> new InsufficientStockException(
                            "Insufficient available stock for SKU " + variant.getSku()
                                    + " in warehouse " + warehouse.getWarehouseCode()
                    ));
        } else {
            List<InventoryStock> stocks = stockRepository.findWithLockAvailableByVariantId(variant.getVariantId());
            targetStock = stocks.stream()
                    .filter(s -> s.computeAvailableQuantity().compareTo(qty) >= 0)
                    .findFirst()
                    .orElseThrow(() -> new InsufficientStockException(
                            "Insufficient available stock for SKU " + variant.getSku() + " across active warehouses"
                    ));
        }

        targetStock.setReservedQuantity(stockSupport.nonNullScaled(targetStock.getReservedQuantity()).add(qty));
        stockSupport.validateStockInvariant(targetStock);
        stockRepository.save(targetStock);

        LocalDateTime now = LocalDateTime.now();
        InventoryReservation reservation = createReservationEntity(
                targetStock.getWarehouse(),
                targetStock.getLocation(),
                variant,
                pinnedBatch,
                request.orderId(),
                qty,
                now,
                now.plusMinutes(ttlMinutes),
                request.notes()
        );
        return mapper.toReservationResponse(reservationRepository.save(reservation));
    }

    @Override
    @Transactional
    public List<InventoryReservationResponse> reserveStockForOrder(
            Long orderId,
            String orderNumber,
            List<OrderInventoryReservationPort.ReservationLine> lines
    ) {
        if (orderId == null || lines == null || lines.isEmpty()) {
            throw new InventoryReservationException("Order ID and at least one reservation line are required");
        }
        if (reservationRepository.existsByOrderIdAndReservationStatus(orderId, ReservationStatus.ACTIVE)) {
            throw new InventoryReservationException(
                    "Active inventory reservations already exist for order " + orderId
            );
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expiresAt = now.plusMinutes(InventoryConstants.DEFAULT_RESERVATION_TTL_MINUTES);
        String note = orderNumber != null ? "Order " + orderNumber : "Order " + orderId;

        List<InventoryReservationResponse> createdResponses = new ArrayList<>();
        for (OrderInventoryReservationPort.ReservationLine line : lines) {
            BigDecimal remaining = fefoEngine.scaleQuantity(line.quantity());
            if (remaining.compareTo(BigDecimal.ZERO) <= 0) {
                throw new InventoryReservationException(
                        "Reservation quantity must be positive for variant " + line.variantId()
                );
            }
            ProductVariant variant = stockSupport.requireVariant(line.variantId());
            List<InventoryStock> lockedStocks = stockRepository.findWithLockAvailableByVariantId(variant.getVariantId());

            BigDecimal totalAvailable = lockedStocks.stream()
                    .map(InventoryStock::computeAvailableQuantity)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            if (totalAvailable.compareTo(remaining) < 0) {
                throw new InsufficientStockException(
                        "Insufficient available stock for SKU " + variant.getSku()
                                + ": available=" + totalAvailable + ", requested=" + remaining
                );
            }

            for (InventoryStock stock : lockedStocks) {
                if (remaining.compareTo(BigDecimal.ZERO) <= 0) {
                    break;
                }
                BigDecimal available = stock.computeAvailableQuantity();
                if (available.compareTo(BigDecimal.ZERO) <= 0) {
                    continue;
                }
                BigDecimal take = remaining.min(available);
                stock.setReservedQuantity(stockSupport.nonNullScaled(stock.getReservedQuantity()).add(take));
                stockSupport.validateStockInvariant(stock);
                stockRepository.save(stock);

                InventoryReservation reservation = createReservationEntity(
                        stock.getWarehouse(),
                        stock.getLocation(),
                        variant,
                        null,
                        orderId,
                        take,
                        now,
                        expiresAt,
                        note
                );
                createdResponses.add(mapper.toReservationResponse(reservationRepository.save(reservation)));
                remaining = remaining.subtract(take);
            }
        }
        return createdResponses;
    }

    @Override
    @Transactional
    public InventoryReservationResponse releaseReservation(Long reservationId, String reason) {
        InventoryReservation reservation = reservationRepository.findWithLockByReservationId(reservationId)
                .orElseThrow(() -> new ReservationNotFoundException(
                        "Inventory reservation not found: " + reservationId
                ));

        if (reservation.getReservationStatus() == ReservationStatus.RELEASED
                || reservation.getReservationStatus() == ReservationStatus.CANCELLED
                || reservation.getReservationStatus() == ReservationStatus.EXPIRED) {
            return mapper.toReservationResponse(reservation);
        }
        if (reservation.getReservationStatus() != ReservationStatus.ACTIVE) {
            throw new InventoryReservationException(
                    "Cannot release reservation " + reservation.getReservationReference()
                            + " with status " + reservation.getReservationStatus()
            );
        }

        releaseLockedReservation(reservation, ReservationStatus.RELEASED, reason, LocalDateTime.now());
        return mapper.toReservationResponse(reservationRepository.save(reservation));
    }

    @Override
    @Transactional
    public void releaseReservationsForOrder(Long orderId, String reason) {
        if (orderId == null) {
            return;
        }
        List<InventoryReservation> activeReservations = reservationRepository.findWithLockByOrderIdAndStatus(
                orderId, ReservationStatus.ACTIVE
        );
        LocalDateTime now = LocalDateTime.now();
        for (InventoryReservation reservation : activeReservations) {
            releaseLockedReservation(reservation, ReservationStatus.RELEASED, reason, now);
            reservationRepository.save(reservation);
        }
    }

    @Override
    @Transactional
    public List<InventoryTransactionResponse> confirmReservation(Long reservationId, User performedBy) {
        InventoryReservation reservation = reservationRepository.findWithLockByReservationId(reservationId)
                .orElseThrow(() -> new ReservationNotFoundException(
                        "Inventory reservation not found: " + reservationId
                ));
        return consumeSingleReservation(reservation, performedBy);
    }

    @Override
    @Transactional
    public List<InventoryTransactionResponse> confirmReservationsForOrder(Long orderId, User performedBy) {
        List<InventoryReservation> activeReservations = reservationRepository.findWithLockByOrderIdAndStatus(
                orderId, ReservationStatus.ACTIVE
        );
        if (activeReservations.isEmpty()) {
            throw new ReservationNotFoundException("No active reservations found for order: " + orderId);
        }
        List<InventoryTransactionResponse> responses = new ArrayList<>();
        for (InventoryReservation reservation : activeReservations) {
            responses.addAll(consumeSingleReservation(reservation, performedBy));
        }
        return responses;
    }

    @Override
    @Transactional
    public int expireOverdueReservations() {
        LocalDateTime now = LocalDateTime.now();
        List<InventoryReservation> overdue = reservationRepository.findExpiredActiveReservations(now);
        for (InventoryReservation reservation : overdue) {
            releaseLockedReservation(reservation, ReservationStatus.EXPIRED, "Reservation TTL expired", now);
            reservationRepository.save(reservation);
        }
        return overdue.size();
    }

    @Override
    @Transactional(readOnly = true)
    public List<InventoryReservationResponse> getReservationsByOrder(Long orderId) {
        return reservationRepository.findByOrderIdOrderByReservationIdAsc(orderId).stream()
                .map(mapper::toReservationResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public InventoryPagedResponse<InventoryReservationResponse> searchReservations(
            Long orderId,
            Long warehouseId,
            ReservationStatus status,
            Pageable pageable
    ) {
        Page<InventoryReservationResponse> page = reservationRepository
                .searchReservations(orderId, warehouseId, status, pageable)
                .map(mapper::toReservationResponse);
        return InventoryPagedResponse.from(page);
    }

    private List<InventoryTransactionResponse> consumeSingleReservation(
            InventoryReservation reservation,
            User performedBy
    ) {
        if (reservation.getReservationStatus() != ReservationStatus.ACTIVE) {
            throw new InventoryReservationException(
                    "Reservation " + reservation.getReservationReference()
                            + " cannot be confirmed in status " + reservation.getReservationStatus()
            );
        }
        LocalDateTime now = LocalDateTime.now();
        if (reservation.getExpiresAt() != null && !reservation.getExpiresAt().isAfter(now)) {
            releaseLockedReservation(reservation, ReservationStatus.EXPIRED, "Expired before confirmation", now);
            reservationRepository.save(reservation);
            throw new InventoryReservationException(
                    "Reservation " + reservation.getReservationReference() + " has expired"
            );
        }

        BigDecimal qty = stockSupport.nonNullScaled(reservation.getReservedQuantity());
        InventoryStock stock = lockStockForReservation(reservation);
        BigDecimal reserved = stockSupport.nonNullScaled(stock.getReservedQuantity());
        BigDecimal total = stockSupport.nonNullScaled(stock.getTotalQuantity());
        if (reserved.compareTo(qty) < 0 || total.compareTo(qty) < 0) {
            throw new InsufficientStockException(
                    "Reserved stock state mismatch for reservation " + reservation.getReservationReference()
            );
        }

        // Move both reserved and total down together so available_quantity is not double-deducted
        stock.setReservedQuantity(reserved.subtract(qty));
        stock.setTotalQuantity(total.subtract(qty));
        stockSupport.validateStockInvariant(stock);
        stockRepository.save(stock);

        reservation.setReservationStatus(ReservationStatus.CONSUMED);
        reservationRepository.save(reservation);

        LocalDate today = now.toLocalDate();
        List<FefoBatchAllocationEngine.BatchAllocation> allocations = allocateBatchesOnConfirm(reservation, qty, today);
        List<InventoryTransactionResponse> txns = new ArrayList<>();
        if (allocations.isEmpty()) {
            InventoryTransaction txn = ledgerService.recordTransaction(
                    null,
                    reservation.getWarehouse(),
                    stock.getLocation(),
                    reservation.getVariant(),
                    null,
                    InventoryTransactionType.SALE,
                    qty,
                    StockDirection.OUT,
                    InventoryConstants.REF_TYPE_ORDER,
                    reservation.getOrderId(),
                    reservation.getVariant().getCostPrice(),
                    performedBy,
                    "Consumed reservation " + reservation.getReservationReference()
            );
            txns.add(mapper.toTransactionResponse(txn));
        } else {
            for (FefoBatchAllocationEngine.BatchAllocation alloc : allocations) {
                InventoryBatch batch = batchRepository.save(alloc.batch());
                BigDecimal unitCost = batch.getPurchaseCost() != null
                        ? batch.getPurchaseCost()
                        : reservation.getVariant().getCostPrice();
                InventoryTransaction txn = ledgerService.recordTransaction(
                        null,
                        reservation.getWarehouse(),
                        batch.getLocation() != null ? batch.getLocation() : stock.getLocation(),
                        reservation.getVariant(),
                        batch,
                        InventoryTransactionType.SALE,
                        alloc.allocatedQuantity(),
                        StockDirection.OUT,
                        InventoryConstants.REF_TYPE_ORDER,
                        reservation.getOrderId(),
                        unitCost,
                        performedBy,
                        "Consumed reservation " + reservation.getReservationReference()
                );
                txns.add(mapper.toTransactionResponse(txn));
            }
        }

        alertEngine.evaluateStockThresholds(stock, InventoryConstants.DEFAULT_LOW_STOCK_THRESHOLD);
        return txns;
    }

    private List<FefoBatchAllocationEngine.BatchAllocation> allocateBatchesOnConfirm(
            InventoryReservation reservation,
            BigDecimal qty,
            LocalDate today
    ) {
        if (reservation.getBatch() != null) {
            InventoryBatch pinned = batchRepository.findWithLockByBatchId(reservation.getBatch().getBatchId())
                    .orElseThrow(() -> new InventoryBatchNotFoundException(
                            "Reserved batch not found: " + reservation.getBatch().getBatchId()
                    ));
            fefoEngine.allocateExplicitBatch(pinned, qty, today);
            return List.of(new FefoBatchAllocationEngine.BatchAllocation(pinned, qty));
        }
        List<InventoryBatch> batches = batchRepository.findWithLockFefoBatchesByWarehouseAndVariant(
                reservation.getWarehouse().getWarehouseId(),
                reservation.getVariant().getVariantId()
        );
        if (batches.isEmpty()) {
            return List.of();
        }
        return fefoEngine.allocateFefo(batches, qty, today);
    }

    private void releaseLockedReservation(
            InventoryReservation reservation,
            ReservationStatus targetStatus,
            String reason,
            LocalDateTime timestamp
    ) {
        InventoryStock stock = lockStockForReservation(reservation);
        BigDecimal qty = stockSupport.nonNullScaled(reservation.getReservedQuantity());
        BigDecimal currentReserved = stockSupport.nonNullScaled(stock.getReservedQuantity());
        BigDecimal updatedReserved = currentReserved.subtract(qty).max(InventoryConstants.ZERO_QTY);
        stock.setReservedQuantity(updatedReserved);
        stockSupport.validateStockInvariant(stock);
        stockRepository.save(stock);

        reservation.setReservationStatus(targetStatus);
        reservation.setReleasedAt(timestamp);
        if (reason != null && !reason.isBlank()) {
            String trimmed = reason.trim();
            reservation.setNotes(trimmed.length() > 500 ? trimmed.substring(0, 500) : trimmed);
        }
    }

    private InventoryStock lockStockForReservation(InventoryReservation reservation) {
        Long warehouseId = reservation.getWarehouse().getWarehouseId();
        Long variantId = reservation.getVariant().getVariantId();
        if (reservation.getLocation() != null) {
            return stockRepository.findWithLockByWarehouseVariantAndLocation(
                            warehouseId, variantId, reservation.getLocation().getLocationId())
                    .orElseThrow(() -> new InventoryNotFoundException(
                            "Stock record not found for reservation " + reservation.getReservationReference()
                    ));
        }
        return stockRepository.findWithLockByWarehouseVariantWithoutLocation(warehouseId, variantId)
                .orElseGet(() -> stockRepository.findWithLockByWarehouseAndVariant(warehouseId, variantId)
                        .stream()
                        .findFirst()
                        .orElseThrow(() -> new InventoryNotFoundException(
                                "Stock record not found for reservation " + reservation.getReservationReference()
                        )));
    }

    private InventoryBatch validatePinnedBatchForReservation(
            Warehouse warehouse,
            ProductVariant variant,
            Long batchId,
            BigDecimal qty
    ) {
        InventoryBatch batch = batchRepository.findWithLockByBatchId(batchId)
                .orElseThrow(() -> new InventoryBatchNotFoundException("Batch not found: " + batchId));
        if (!batch.getWarehouse().getWarehouseId().equals(warehouse.getWarehouseId())
                || !batch.getVariant().getVariantId().equals(variant.getVariantId())) {
            throw new InventoryReservationException(
                    "Batch " + batchId + " does not belong to warehouse " + warehouse.getWarehouseCode()
                            + " and variant " + variant.getSku()
            );
        }
        LocalDate today = LocalDate.now();
        if (batch.getBatchStatus() == BatchStatus.EXPIRED || batch.isExpiredOn(today)) {
            throw new ExpiredBatchException("Cannot reserve expired batch " + batch.getBatchNumber());
        }
        if (batch.getBatchStatus() != BatchStatus.ACTIVE) {
            throw new InventoryReservationException("Batch " + batch.getBatchNumber() + " is not active");
        }
        if (stockSupport.nonNullScaled(batch.getAvailableQuantity()).compareTo(qty) < 0) {
            throw new InsufficientStockException("Batch " + batch.getBatchNumber() + " has insufficient quantity");
        }
        return batch;
    }

    private InventoryReservation createReservationEntity(
            Warehouse warehouse,
            WarehouseLocation location,
            ProductVariant variant,
            InventoryBatch batch,
            Long orderId,
            BigDecimal qty,
            LocalDateTime reservedAt,
            LocalDateTime expiresAt,
            String notes
    ) {
        InventoryReservation reservation = new InventoryReservation();
        reservation.setReservationReference(referenceGenerator.nextReference(InventoryConstants.RES_REF_PREFIX));
        reservation.setWarehouse(warehouse);
        reservation.setLocation(location);
        reservation.setVariant(variant);
        reservation.setBatch(batch);
        reservation.setOrderId(orderId);
        reservation.setReservedQuantity(qty);
        reservation.setReservationStatus(ReservationStatus.ACTIVE);
        reservation.setReservedAt(reservedAt);
        reservation.setExpiresAt(expiresAt);
        reservation.setNotes(notes != null && notes.length() > 500 ? notes.substring(0, 500) : notes);
        return reservation;
    }
}
