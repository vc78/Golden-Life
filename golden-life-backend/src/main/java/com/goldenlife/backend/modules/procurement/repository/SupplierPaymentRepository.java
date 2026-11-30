package com.goldenlife.backend.modules.procurement.repository;

import com.goldenlife.backend.modules.procurement.entity.SupplierPayment;
import com.goldenlife.backend.modules.procurement.enums.SupplierPaymentStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Optional;

public interface SupplierPaymentRepository extends JpaRepository<SupplierPayment, Long> {

    boolean existsByPaymentReferenceIgnoreCase(String paymentReference);

    boolean existsBySupplierInvoice_SupplierInvoiceIdAndPaymentStatusIn(
            Long supplierInvoiceId,
            Collection<SupplierPaymentStatus> statuses
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT p FROM SupplierPayment p
            JOIN FETCH p.supplierInvoice inv
            JOIN FETCH p.supplier s
            JOIN FETCH p.processedBy u
            WHERE p.supplierPaymentId = :paymentId
            """)
    Optional<SupplierPayment> findWithLockById(@Param("paymentId") Long paymentId);

    @Query("""
            SELECT COALESCE(SUM(p.paymentAmount), 0)
            FROM SupplierPayment p
            WHERE p.supplierInvoice.supplierInvoiceId = :invoiceId
              AND p.paymentStatus IN :statuses
            """)
    BigDecimal sumAmountByInvoiceAndStatuses(
            @Param("invoiceId") Long invoiceId,
            @Param("statuses") Collection<SupplierPaymentStatus> statuses
    );

    @Query(
            value = """
                    SELECT p FROM SupplierPayment p
                    JOIN FETCH p.supplierInvoice inv
                    JOIN FETCH p.supplier s
                    JOIN FETCH p.processedBy u
                    WHERE (:supplierId IS NULL OR s.supplierId = :supplierId)
                      AND (:invoiceId IS NULL OR inv.supplierInvoiceId = :invoiceId)
                      AND (:status IS NULL OR p.paymentStatus = :status)
                    """,
            countQuery = """
                    SELECT COUNT(p) FROM SupplierPayment p
                    JOIN p.supplierInvoice inv
                    JOIN p.supplier s
                    WHERE (:supplierId IS NULL OR s.supplierId = :supplierId)
                      AND (:invoiceId IS NULL OR inv.supplierInvoiceId = :invoiceId)
                      AND (:status IS NULL OR p.paymentStatus = :status)
                    """
    )
    Page<SupplierPayment> searchPayments(
            @Param("supplierId") Long supplierId,
            @Param("invoiceId") Long invoiceId,
            @Param("status") SupplierPaymentStatus status,
            Pageable pageable
    );
}
