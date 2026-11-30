package com.goldenlife.backend.modules.payment.repository;

import com.goldenlife.backend.modules.payment.entity.PaymentRefund;
import com.goldenlife.backend.modules.payment.enums.PaymentRefundStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface PaymentRefundRepository extends JpaRepository<PaymentRefund, Long> {

    @EntityGraph(attributePaths = {"payment", "order", "orderRefund", "requestedBy", "reviewedBy"})
    Optional<PaymentRefund> findWithDetailsByPaymentRefundId(Long paymentRefundId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM PaymentRefund r JOIN FETCH r.payment JOIN FETCH r.order LEFT JOIN FETCH r.orderRefund WHERE r.paymentRefundId = :refundId")
    Optional<PaymentRefund> findWithLockByPaymentRefundId(@Param("refundId") Long refundId);

    Optional<PaymentRefund> findByGatewayRefundId(String gatewayRefundId);

    Optional<PaymentRefund> findByOrderRefund_RefundId(Long orderRefundId);

    List<PaymentRefund> findByPayment_PaymentIdOrderByPaymentRefundIdDesc(Long paymentId);

    List<PaymentRefund> findByOrder_OrderIdOrderByPaymentRefundIdDesc(Long orderId);

    @Query("""
            SELECT COALESCE(SUM(r.refundAmount), 0)
            FROM PaymentRefund r
            WHERE r.payment.paymentId = :paymentId
              AND r.refundStatus NOT IN ('REJECTED', 'FAILED', 'CANCELLED')
            """)
    BigDecimal sumCommittedRefundAmountByPaymentId(@Param("paymentId") Long paymentId);

    @Query("""
            SELECT r FROM PaymentRefund r
            JOIN FETCH r.payment p
            WHERE UPPER(p.paymentProvider) = UPPER(:provider)
              AND r.requestedAt BETWEEN :start AND :end
            """)
    List<PaymentRefund> findForReconciliation(
            @Param("provider") String provider,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );

    List<PaymentRefund> findByRefundStatus(PaymentRefundStatus status);
}
