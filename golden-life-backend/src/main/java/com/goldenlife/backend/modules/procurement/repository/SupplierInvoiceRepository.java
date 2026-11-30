package com.goldenlife.backend.modules.procurement.repository;

import com.goldenlife.backend.modules.procurement.entity.SupplierInvoice;
import com.goldenlife.backend.modules.procurement.enums.SupplierInvoicePaymentStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface SupplierInvoiceRepository extends JpaRepository<SupplierInvoice, Long> {

    boolean existsBySupplier_SupplierIdAndInvoiceNumberIgnoreCase(Long supplierId, String invoiceNumber);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT DISTINCT inv FROM SupplierInvoice inv
            JOIN FETCH inv.supplier s
            LEFT JOIN FETCH inv.purchaseOrder po
            LEFT JOIN FETCH inv.goodsReceipt grn
            LEFT JOIN FETCH inv.items i
            LEFT JOIN FETCH i.variant v
            WHERE inv.supplierInvoiceId = :invoiceId
            """)
    Optional<SupplierInvoice> findWithLockAndItemsById(@Param("invoiceId") Long invoiceId);

    @Query("""
            SELECT DISTINCT inv FROM SupplierInvoice inv
            JOIN FETCH inv.supplier s
            LEFT JOIN FETCH inv.purchaseOrder po
            LEFT JOIN FETCH inv.goodsReceipt grn
            LEFT JOIN FETCH inv.items i
            LEFT JOIN FETCH i.variant v
            WHERE inv.supplierInvoiceId = :invoiceId
            """)
    Optional<SupplierInvoice> findWithItemsById(@Param("invoiceId") Long invoiceId);

    @Query(
            value = """
                    SELECT inv FROM SupplierInvoice inv
                    JOIN FETCH inv.supplier s
                    LEFT JOIN FETCH inv.purchaseOrder po
                    LEFT JOIN FETCH inv.goodsReceipt grn
                    WHERE (:supplierId IS NULL OR s.supplierId = :supplierId)
                      AND (:purchaseOrderId IS NULL OR po.purchaseOrderId = :purchaseOrderId)
                      AND (:paymentStatus IS NULL OR inv.paymentStatus = :paymentStatus)
                    """,
            countQuery = """
                    SELECT COUNT(inv) FROM SupplierInvoice inv
                    JOIN inv.supplier s
                    LEFT JOIN inv.purchaseOrder po
                    WHERE (:supplierId IS NULL OR s.supplierId = :supplierId)
                      AND (:purchaseOrderId IS NULL OR po.purchaseOrderId = :purchaseOrderId)
                      AND (:paymentStatus IS NULL OR inv.paymentStatus = :paymentStatus)
                    """
    )
    Page<SupplierInvoice> searchInvoices(
            @Param("supplierId") Long supplierId,
            @Param("purchaseOrderId") Long purchaseOrderId,
            @Param("paymentStatus") SupplierInvoicePaymentStatus paymentStatus,
            Pageable pageable
    );

    @Query("""
            SELECT inv FROM SupplierInvoice inv
            JOIN FETCH inv.supplier s
            LEFT JOIN FETCH inv.purchaseOrder po
            LEFT JOIN FETCH inv.goodsReceipt grn
            WHERE inv.paymentStatus IN :payableStatuses
            ORDER BY inv.dueDate ASC, inv.supplierInvoiceId ASC
            """)
    List<SupplierInvoice> findByPaymentStatusIn(
            @Param("payableStatuses") Collection<SupplierInvoicePaymentStatus> payableStatuses
    );

    @Query("""
            SELECT inv.paymentStatus, COUNT(inv), COALESCE(SUM(inv.totalAmount), 0), COALESCE(SUM(inv.amountPaid), 0)
            FROM SupplierInvoice inv
            GROUP BY inv.paymentStatus
            """)
    List<Object[]> summarizePayablesByStatus();
}
