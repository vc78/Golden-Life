package com.goldenlife.backend.modules.payment.repository;

import com.goldenlife.backend.modules.payment.entity.PaymentWebhookEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface PaymentWebhookEventRepository extends JpaRepository<PaymentWebhookEvent, Long> {

    Optional<PaymentWebhookEvent> findByPaymentProviderIgnoreCaseAndProviderEventId(
            String paymentProvider,
            String providerEventId
    );

    List<PaymentWebhookEvent> findByPaymentProviderIgnoreCaseAndReceivedAtBetween(
            String paymentProvider,
            LocalDateTime start,
            LocalDateTime end
    );
}
