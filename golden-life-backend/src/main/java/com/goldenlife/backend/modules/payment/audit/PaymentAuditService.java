package com.goldenlife.backend.modules.payment.audit;

import com.goldenlife.backend.modules.payment.entity.Payment;
import com.goldenlife.backend.modules.payment.entity.PaymentAuditLog;
import com.goldenlife.backend.modules.payment.entity.PaymentRefund;
import com.goldenlife.backend.modules.payment.enums.PaymentAuditActionType;
import com.goldenlife.backend.modules.payment.repository.PaymentAuditLogRepository;
import com.goldenlife.backend.modules.user.entity.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaymentAuditService {

    private final PaymentAuditLogRepository auditLogRepository;

    public PaymentAuditService(PaymentAuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Transactional
    public void recordAudit(
            User user,
            Payment payment,
            PaymentRefund refund,
            PaymentAuditActionType actionType,
            String entityType,
            Long entityId,
            String oldValueJson,
            String newValueJson,
            String description
    ) {
        PaymentAuditLog log = new PaymentAuditLog();
        log.setUser(user);
        log.setPayment(payment);
        log.setPaymentRefund(refund);
        log.setActionType(actionType);
        log.setEntityType(entityType);
        log.setEntityId(entityId);
        log.setOldValue(oldValueJson);
        log.setNewValue(newValueJson);
        log.setActionDescription(description);
        auditLogRepository.save(log);
    }
}
