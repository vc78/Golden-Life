package com.goldenlife.backend.modules.inventory.repository;

import com.goldenlife.backend.modules.inventory.entity.InventoryTransaction;
import com.goldenlife.backend.modules.inventory.enums.InventoryTransactionType;
import com.goldenlife.backend.modules.inventory.enums.StockDirection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

public interface InventoryTransactionRepository extends JpaRepository<InventoryTransaction, Long> {

    boolean existsByTransactionReference(String transactionReference);

    boolean existsByWarehouse_WarehouseId(Long warehouseId);

    boolean existsByReferenceTypeAndReferenceIdAndTransactionType(
            String referenceType,
            Long referenceId,
            InventoryTransactionType transactionType
    );

    @Query(
            value = """
                    SELECT t FROM InventoryTransaction t
                    JOIN FETCH t.warehouse w
                    JOIN FETCH t.variant v
                    JOIN FETCH t.performedBy u
                    LEFT JOIN FETCH t.location l
                    LEFT JOIN FETCH t.batch b
                    WHERE (:warehouseId IS NULL OR w.warehouseId = :warehouseId)
                      AND (:variantId IS NULL OR v.variantId = :variantId)
                      AND (:transactionType IS NULL OR t.transactionType = :transactionType)
                      AND (:direction IS NULL OR t.stockDirection = :direction)
                      AND (:fromDate IS NULL OR t.createdAt >= :fromDate)
                      AND (:toDate IS NULL OR t.createdAt <= :toDate)
                    """,
            countQuery = """
                    SELECT COUNT(t) FROM InventoryTransaction t
                    JOIN t.warehouse w
                    JOIN t.variant v
                    WHERE (:warehouseId IS NULL OR w.warehouseId = :warehouseId)
                      AND (:variantId IS NULL OR v.variantId = :variantId)
                      AND (:transactionType IS NULL OR t.transactionType = :transactionType)
                      AND (:direction IS NULL OR t.stockDirection = :direction)
                      AND (:fromDate IS NULL OR t.createdAt >= :fromDate)
                      AND (:toDate IS NULL OR t.createdAt <= :toDate)
                    """
    )
    Page<InventoryTransaction> searchTransactions(
            @Param("warehouseId") Long warehouseId,
            @Param("variantId") Long variantId,
            @Param("transactionType") InventoryTransactionType transactionType,
            @Param("direction") StockDirection direction,
            @Param("fromDate") LocalDateTime fromDate,
            @Param("toDate") LocalDateTime toDate,
            Pageable pageable
    );
}
