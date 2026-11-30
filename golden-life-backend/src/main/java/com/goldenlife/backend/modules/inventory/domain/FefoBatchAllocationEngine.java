package com.goldenlife.backend.modules.inventory.domain;

import com.goldenlife.backend.modules.inventory.entity.InventoryBatch;
import com.goldenlife.backend.modules.inventory.enums.BatchStatus;
import com.goldenlife.backend.modules.inventory.exception.ExpiredBatchException;
import com.goldenlife.backend.modules.inventory.exception.InsufficientStockException;
import com.goldenlife.backend.modules.inventory.exception.InvalidStockMovementException;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Implements First-Expired-First-Out (FEFO) batch selection and batch eligibility validation.
 */
@Component
public class FefoBatchAllocationEngine {

    private static final Comparator<InventoryBatch> FEFO_COMPARATOR = Comparator
            .comparing((InventoryBatch b) -> b.getExpiryDate() == null ? 1 : 0)
            .thenComparing(InventoryBatch::getExpiryDate, Comparator.nullsLast(Comparator.naturalOrder()))
            .thenComparing(b -> b.getBatchId() != null ? b.getBatchId() : Long.MAX_VALUE);

    public record BatchAllocation(InventoryBatch batch, BigDecimal allocatedQuantity) {
    }

    public BigDecimal scaleQuantity(BigDecimal quantity) {
        if (quantity == null) {
            throw new InvalidStockMovementException("Quantity must not be null");
        }
        return quantity.setScale(3, RoundingMode.HALF_UP);
    }

    public List<BatchAllocation> allocateFefo(
            List<InventoryBatch> candidateBatches,
            BigDecimal requestedQuantity,
            LocalDate businessDate
    ) {
        BigDecimal remaining = scaleQuantity(requestedQuantity);
        if (remaining.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidStockMovementException("Outbound quantity must be greater than zero");
        }

        List<InventoryBatch> sorted = candidateBatches.stream()
                .sorted(FEFO_COMPARATOR)
                .toList();

        List<BatchAllocation> allocations = new ArrayList<>();
        for (InventoryBatch batch : sorted) {
            if (remaining.compareTo(BigDecimal.ZERO) <= 0) {
                break;
            }
            if (batch.getBatchStatus() != BatchStatus.ACTIVE) {
                continue;
            }
            if (batch.isExpiredOn(businessDate)) {
                // Lazily transition expired batch so expired stock is never issued
                batch.setBatchStatus(BatchStatus.EXPIRED);
                continue;
            }
            BigDecimal batchAvailable = batch.getAvailableQuantity() != null
                    ? batch.getAvailableQuantity()
                    : BigDecimal.ZERO;
            if (batchAvailable.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }

            BigDecimal take = remaining.min(batchAvailable);
            BigDecimal updatedBatchAvailable = batchAvailable.subtract(take);
            batch.setAvailableQuantity(updatedBatchAvailable);
            if (updatedBatchAvailable.compareTo(BigDecimal.ZERO) == 0) {
                batch.setBatchStatus(BatchStatus.DEPLETED);
            }
            allocations.add(new BatchAllocation(batch, take));
            remaining = remaining.subtract(take);
        }

        if (remaining.compareTo(BigDecimal.ZERO) > 0) {
            throw new InsufficientStockException(
                    "Insufficient non-expired batch stock; short by " + remaining + " units"
            );
        }
        return allocations;
    }

    public void allocateExplicitBatch(
            InventoryBatch batch,
            BigDecimal requestedQuantity,
            LocalDate businessDate
    ) {
        BigDecimal qty = scaleQuantity(requestedQuantity);
        if (qty.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidStockMovementException("Outbound quantity must be greater than zero");
        }
        if (batch.getBatchStatus() == BatchStatus.EXPIRED || batch.isExpiredOn(businessDate)) {
            batch.setBatchStatus(BatchStatus.EXPIRED);
            throw new ExpiredBatchException(
                    "Cannot issue or dispatch expired batch " + batch.getBatchNumber()
            );
        }
        if (batch.getBatchStatus() != BatchStatus.ACTIVE) {
            throw new InvalidStockMovementException(
                    "Batch " + batch.getBatchNumber() + " is not active (status=" + batch.getBatchStatus() + ")"
            );
        }
        BigDecimal available = batch.getAvailableQuantity() != null
                ? batch.getAvailableQuantity()
                : BigDecimal.ZERO;
        if (available.compareTo(qty) < 0) {
            throw new InsufficientStockException(
                    "Batch " + batch.getBatchNumber() + " has only " + available + " available; requested " + qty
            );
        }
        BigDecimal updated = available.subtract(qty);
        batch.setAvailableQuantity(updated);
        if (updated.compareTo(BigDecimal.ZERO) == 0) {
            batch.setBatchStatus(BatchStatus.DEPLETED);
        }
    }
}
