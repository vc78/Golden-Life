package com.goldenlife.backend.modules.payment.repository;

import com.goldenlife.backend.modules.payment.entity.PaymentAuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PaymentAuditLogRepository extends JpaRepository<PaymentAuditLog, Long> {

    List<PaymentAuditLog> findByPayment_PaymentIdOrderByAuditLogIdDesc(Long paymentId);
}
