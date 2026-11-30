package com.goldenlife.backend.modules.payment.repository;

import com.goldenlife.backend.modules.payment.entity.PaymentRefundTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PaymentRefundTransactionRepository extends JpaRepository<PaymentRefundTransaction, Long> {

    List<PaymentRefundTransaction> findByPaymentRefund_PaymentRefundIdOrderByRefundTransactionIdAsc(Long paymentRefundId);

    Optional<PaymentRefundTransaction> findByGatewayTransactionId(String gatewayTransactionId);
}
