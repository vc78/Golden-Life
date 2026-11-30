package com.goldenlife.backend.modules.procurement.repository;

import com.goldenlife.backend.modules.procurement.entity.PurchaseOrder;
import com.goldenlife.backend.modules.procurement.enums.PurchaseOrderStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, Long> {

    boolean existsByPoNumberIgnoreCase(String poNumber);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT DISTINCT po FROM PurchaseOrder po
            JOIN FETCH po.supplier s
            JOIN FETCH po.createdBy u
            LEFT JOIN FETCH po.items i
            LEFT JOIN FETCH i.variant v
            WHERE po.purchaseOrderId = :purchaseOrderId
            """)
    Optional<PurchaseOrder> findWithLockAndItemsById(@Param("purchaseOrderId") Long purchaseOrderId);

    @Query("""
            SELECT DISTINCT po FROM PurchaseOrder po
            JOIN FETCH po.supplier s
            JOIN FETCH po.createdBy u
            LEFT JOIN FETCH po.items i
            LEFT JOIN FETCH i.variant v
            WHERE po.purchaseOrderId = :purchaseOrderId
            """)
    Optional<PurchaseOrder> findWithItemsById(@Param("purchaseOrderId") Long purchaseOrderId);

    @Query(
            value = """
                    SELECT po FROM PurchaseOrder po
                    JOIN FETCH po.supplier s
                    JOIN FETCH po.createdBy u
                    WHERE (:supplierId IS NULL OR s.supplierId = :supplierId)
                      AND (:status IS NULL OR po.purchaseOrderStatus = :status)
                      AND (:fromDate IS NULL OR po.orderDate >= :fromDate)
                      AND (:toDate IS NULL OR po.orderDate <= :toDate)
                    """,
            countQuery = """
                    SELECT COUNT(po) FROM PurchaseOrder po
                    JOIN po.supplier s
                    WHERE (:supplierId IS NULL OR s.supplierId = :supplierId)
                      AND (:status IS NULL OR po.purchaseOrderStatus = :status)
                      AND (:fromDate IS NULL OR po.orderDate >= :fromDate)
                      AND (:toDate IS NULL OR po.orderDate <= :toDate)
                    """
    )
    Page<PurchaseOrder> searchPurchaseOrders(
            @Param("supplierId") Long supplierId,
            @Param("status") PurchaseOrderStatus status,
            @Param("fromDate") LocalDate fromDate,
            @Param("toDate") LocalDate toDate,
            Pageable pageable
    );

    @Query("""
            SELECT po FROM PurchaseOrder po
            JOIN FETCH po.supplier s
            JOIN FETCH po.createdBy u
            WHERE po.purchaseOrderStatus IN :openStatuses
              AND po.expectedDeliveryDate IS NOT NULL
              AND po.expectedDeliveryDate < :asOfDate
            ORDER BY po.expectedDeliveryDate ASC, po.purchaseOrderId ASC
            """)
    List<PurchaseOrder> findOverduePurchaseOrders(
            @Param("openStatuses") Collection<PurchaseOrderStatus> openStatuses,
            @Param("asOfDate") LocalDate asOfDate
    );

    @Query("""
            SELECT po.purchaseOrderStatus, COUNT(po), COALESCE(SUM(po.totalAmount), 0)
            FROM PurchaseOrder po
            GROUP BY po.purchaseOrderStatus
            """)
    List<Object[]> summarizeByStatus();

    @Query("""
            SELECT DISTINCT po FROM PurchaseOrder po
            JOIN FETCH po.supplier s
            JOIN FETCH po.createdBy u
            WHERE po.purchaseOrderStatus IN :eligibleStatuses
              AND (:fromDate IS NULL OR po.orderDate >= :fromDate)
              AND (:toDate IS NULL OR po.orderDate <= :toDate)
            """)
    List<PurchaseOrder> findForSpendReporting(
            @Param("eligibleStatuses") Collection<PurchaseOrderStatus> eligibleStatuses,
            @Param("fromDate") LocalDate fromDate,
            @Param("toDate") LocalDate toDate
    );
}
