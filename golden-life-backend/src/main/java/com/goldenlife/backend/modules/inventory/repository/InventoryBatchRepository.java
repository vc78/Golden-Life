package com.goldenlife.backend.modules.inventory.repository;

import com.goldenlife.backend.modules.inventory.entity.InventoryBatch;
import com.goldenlife.backend.modules.inventory.enums.BatchStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface InventoryBatchRepository extends JpaRepository<InventoryBatch, Long> {

    boolean existsByWarehouse_WarehouseId(Long warehouseId);

    boolean existsByLocation_LocationId(Long locationId);

    boolean existsByGoodsReceiptItemId(Long goodsReceiptItemId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT b FROM InventoryBatch b
            JOIN FETCH b.warehouse w
            JOIN FETCH b.variant v
            LEFT JOIN FETCH b.location l
            WHERE b.batchId = :batchId
            """)
    Optional<InventoryBatch> findWithLockByBatchId(@Param("batchId") Long batchId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT b FROM InventoryBatch b
            WHERE b.warehouse.warehouseId = :warehouseId
              AND b.variant.variantId = :variantId
              AND LOWER(b.batchNumber) = LOWER(:batchNumber)
            """)
    Optional<InventoryBatch> findWithLockByWarehouseVariantAndBatchNumber(
            @Param("warehouseId") Long warehouseId,
            @Param("variantId") Long variantId,
            @Param("batchNumber") String batchNumber
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT b FROM InventoryBatch b
            WHERE b.warehouse.warehouseId = :warehouseId
              AND b.variant.variantId = :variantId
            ORDER BY CASE WHEN b.expiryDate IS NULL THEN 1 ELSE 0 END ASC, b.expiryDate ASC, b.batchId ASC
            """)
    List<InventoryBatch> findWithLockFefoBatchesByWarehouseAndVariant(
            @Param("warehouseId") Long warehouseId,
            @Param("variantId") Long variantId
    );

    @Query(
            value = """
                    SELECT b FROM InventoryBatch b
                    JOIN FETCH b.warehouse w
                    JOIN FETCH b.variant v
                    LEFT JOIN FETCH b.location l
                    WHERE (:warehouseId IS NULL OR w.warehouseId = :warehouseId)
                      AND (:variantId IS NULL OR v.variantId = :variantId)
                      AND (:status IS NULL OR b.batchStatus = :status)
                    ORDER BY CASE WHEN b.expiryDate IS NULL THEN 1 ELSE 0 END ASC, b.expiryDate ASC, b.batchId ASC
                    """,
            countQuery = """
                    SELECT COUNT(b) FROM InventoryBatch b
                    JOIN b.warehouse w
                    JOIN b.variant v
                    WHERE (:warehouseId IS NULL OR w.warehouseId = :warehouseId)
                      AND (:variantId IS NULL OR v.variantId = :variantId)
                      AND (:status IS NULL OR b.batchStatus = :status)
                    """
    )
    Page<InventoryBatch> searchBatches(
            @Param("warehouseId") Long warehouseId,
            @Param("variantId") Long variantId,
            @Param("status") BatchStatus status,
            Pageable pageable
    );

    @Query("""
            SELECT b FROM InventoryBatch b
            JOIN FETCH b.warehouse w
            JOIN FETCH b.variant v
            LEFT JOIN FETCH b.location l
            WHERE b.batchStatus = com.goldenlife.backend.modules.inventory.enums.BatchStatus.ACTIVE
              AND b.availableQuantity > 0
              AND b.expiryDate IS NOT NULL
              AND b.expiryDate <= :cutoffDate
            ORDER BY b.expiryDate ASC, b.batchId ASC
            """)
    List<InventoryBatch> findActiveBatchesExpiringOnOrBefore(@Param("cutoffDate") LocalDate cutoffDate);

    @Query("""
            SELECT b FROM InventoryBatch b
            JOIN FETCH b.warehouse w
            JOIN FETCH b.variant v
            WHERE (:warehouseId IS NULL OR w.warehouseId = :warehouseId)
              AND b.availableQuantity > 0
              AND b.batchStatus IN (
                  com.goldenlife.backend.modules.inventory.enums.BatchStatus.ACTIVE,
                  com.goldenlife.backend.modules.inventory.enums.BatchStatus.QUARANTINED,
                  com.goldenlife.backend.modules.inventory.enums.BatchStatus.EXPIRED
              )
            """)
    List<InventoryBatch> findValuationEligibleBatches(@Param("warehouseId") Long warehouseId);
}
