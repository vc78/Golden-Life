package com.goldenlife.backend.modules.payment.repository;

import com.goldenlife.backend.modules.payment.entity.Payment;
import com.goldenlife.backend.modules.payment.enums.PaymentStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    @EntityGraph(attributePaths = {"order", "user", "paymentMethod"})
    Optional<Payment> findWithDetailsByPaymentId(Long paymentId);

    @EntityGraph(attributePaths = {"order", "user", "paymentMethod"})
    Optional<Payment> findByPaymentNumberIgnoreCase(String paymentNumber);

    Optional<Payment> findByIdempotencyKey(String idempotencyKey);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Payment p JOIN FETCH p.order JOIN FETCH p.user LEFT JOIN FETCH p.paymentMethod WHERE p.paymentId = :paymentId")
    Optional<Payment> findWithLockByPaymentId(@Param("paymentId") Long paymentId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Payment p JOIN FETCH p.order JOIN FETCH p.user WHERE p.providerOrderId = :providerOrderId")
    Optional<Payment> findWithLockByProviderOrderId(@Param("providerOrderId") String providerOrderId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Payment p JOIN FETCH p.order JOIN FETCH p.user WHERE p.providerPaymentId = :providerPaymentId")
    Optional<Payment> findWithLockByProviderPaymentId(@Param("providerPaymentId") String providerPaymentId);

    boolean existsByOrder_OrderIdAndPaymentStatusIn(Long orderId, Collection<PaymentStatus> statuses);

    List<Payment> findByOrder_OrderIdOrderByPaymentIdDesc(Long orderId);

    @EntityGraph(attributePaths = {"order", "paymentMethod"})
    Page<Payment> findByUser_UserIdOrderByInitiatedAtDesc(Long userId, Pageable pageable);

    @EntityGraph(attributePaths = {"order", "user", "paymentMethod"})
    Page<Payment> findByPaymentStatusOrderByInitiatedAtDesc(PaymentStatus status, Pageable pageable);

    @EntityGraph(attributePaths = {"order", "user"})
    List<Payment> findByPaymentProviderIgnoreCaseAndInitiatedAtBetween(
            String paymentProvider,
            LocalDateTime start,
            LocalDateTime end
    );
}
