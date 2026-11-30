package com.goldenlife.backend.modules.procurement.repository;

import com.goldenlife.backend.modules.procurement.entity.GoodsReceipt;
import com.goldenlife.backend.modules.procurement.enums.GoodsReceiptStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface GoodsReceiptRepository extends JpaRepository<GoodsReceipt, Long> {

    boolean existsByGrnNumberIgnoreCase(String grnNumber);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT DISTINCT g FROM GoodsReceipt g
            JOIN FETCH g.purchaseOrder po
            JOIN FETCH g.supplier s
            JOIN FETCH g.receivedBy u
            LEFT JOIN FETCH g.items i
            LEFT JOIN FETCH i.purchaseOrderItem poi
            LEFT JOIN FETCH i.variant v
            WHERE g.goodsReceiptId = :goodsReceiptId
            """)
    Optional<GoodsReceipt> findWithLockAndItemsById(@Param("goodsReceiptId") Long goodsReceiptId);

    @Query("""
            SELECT DISTINCT g FROM GoodsReceipt g
            JOIN FETCH g.purchaseOrder po
            JOIN FETCH g.supplier s
            JOIN FETCH g.receivedBy u
            LEFT JOIN FETCH g.items i
            LEFT JOIN FETCH i.purchaseOrderItem poi
            LEFT JOIN FETCH i.variant v
            WHERE g.goodsReceiptId = :goodsReceiptId
            """)
    Optional<GoodsReceipt> findWithItemsById(@Param("goodsReceiptId") Long goodsReceiptId);

    @Query(
            value = """
                    SELECT g FROM GoodsReceipt g
                    JOIN FETCH g.purchaseOrder po
                    JOIN FETCH g.supplier s
                    JOIN FETCH g.receivedBy u
                    WHERE (:purchaseOrderId IS NULL OR po.purchaseOrderId = :purchaseOrderId)
                      AND (:supplierId IS NULL OR s.supplierId = :supplierId)
                      AND (:status IS NULL OR g.receivedStatus = :status)
                    """,
            countQuery = """
                    SELECT COUNT(g) FROM GoodsReceipt g
                    JOIN g.purchaseOrder po
                    JOIN g.supplier s
                    WHERE (:purchaseOrderId IS NULL OR po.purchaseOrderId = :purchaseOrderId)
                      AND (:supplierId IS NULL OR s.supplierId = :supplierId)
                      AND (:status IS NULL OR g.receivedStatus = :status)
                    """
    )
    Page<GoodsReceipt> searchGoodsReceipts(
            @Param("purchaseOrderId") Long purchaseOrderId,
            @Param("supplierId") Long supplierId,
            @Param("status") GoodsReceiptStatus status,
            Pageable pageable
    );
}
