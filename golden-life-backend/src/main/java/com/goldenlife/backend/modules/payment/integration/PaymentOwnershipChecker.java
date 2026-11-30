package com.goldenlife.backend.modules.payment.integration;

import com.goldenlife.backend.modules.payment.repository.PaymentRepository;
import com.goldenlife.backend.modules.security.authorization.ResourceOwnershipChecker;
import com.goldenlife.backend.modules.security.enums.ResourceDomain;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class PaymentOwnershipChecker implements ResourceOwnershipChecker {

    private final PaymentRepository paymentRepository;

    public PaymentOwnershipChecker(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    @Override
    public ResourceDomain supportedDomain() {
        return ResourceDomain.PAYMENT;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isOwner(Long userId, Long resourceId) {
        if (userId == null || resourceId == null) {
            return false;
        }
        return paymentRepository.findWithDetailsByPaymentId(resourceId)
                .map(p -> p.getUser() != null && userId.equals(p.getUser().getUserId()))
                .orElse(false);
    }
}
