package com.goldenlife.backend.modules.payment.integration;

import java.math.BigDecimal;

/**
 * Optional SPI notified when a verified payment capture or refund settles for a MEMBERSHIP/MIXED order.
 */
public interface PaymentMembershipNotificationPort {

    void onMembershipPaymentCaptured(Long orderId, Long userId, Long paymentId, BigDecimal amount);

    void onMembershipPaymentRefunded(Long orderId, Long userId, Long paymentId, BigDecimal refundAmount);
}
