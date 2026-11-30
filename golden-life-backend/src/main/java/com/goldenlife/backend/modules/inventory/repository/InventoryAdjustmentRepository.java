package com.goldenlife.backend.modules.inventory.repository;

import com.goldenlife.backend.modules.inventory.entity.InventoryAdjustment;
import com.goldenlife.backend.modules.inventory.enums.AdjustmentStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface InventoryAdjustmentRepository extends JpaRepository<InventoryAdjustment, Long> {

    boolean existsByAdjustmentReference(String adjustmentReference);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT a FROM InventoryAdjustment a
            JOIN FETCH a.warehouse w
            JOIN FETCH a.variant v
            JOIN FETCH a.requestedBy req
            LEFT JOIN FETCH a.batch b
            LEFT JOIN FETCH a.approvedBy app
            WHERE a.adjustmentId = :adjustmentId
            """)
    Optional<InventoryAdjustment> findWithLockByAdjustmentId(@Param("adjustmentId") Long adjustmentId);

    @Query(
            value = """
                    SELECT a FROM InventoryAdjustment a
                    JOIN FETCH a.warehouse w
                    JOIN FETCH a.variant v
                    JOIN FETCH a.requestedBy req
                    LEFT JOIN FETCH a.batch b
                    LEFT JOIN FETCH a.approvedBy app
                    WHERE (:warehouseId IS NULL OR w.warehouseId = :warehouseId)
                      AND (:variantId IS NULL OR v.variantId = :variantId)
                      AND (:status IS NULL OR a.adjustmentStatus = :status)
                    """,
            countQuery = """
                    SELECT COUNT(a) FROM InventoryAdjustment a
                    JOIN a.warehouse w
                    JOIN a.variant v
                    WHERE (:warehouseId IS NULL OR w.warehouseId = :warehouseId)
                      AND (:variantId IS NULL OR v.variantId = :variantId)
                      AND (:status IS NULL OR a.adjustmentStatus = :status)
                    """
    )
    Page<InventoryAdjustment> searchAdjustments(
            @Param("warehouseId") Long warehouseId,
            @Param("variantId") Long variantId,
            @Param("status") AdjustmentStatus status,
            Pageable pageable
    );
}
