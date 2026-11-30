package com.goldenlife.backend.modules.payment.repository;

import com.goldenlife.backend.modules.payment.entity.PaymentGatewayLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PaymentGatewayLogRepository extends JpaRepository<PaymentGatewayLog, Long> {

    List<PaymentGatewayLog> findByPayment_PaymentIdOrderByGatewayLogIdDesc(Long paymentId);
}
