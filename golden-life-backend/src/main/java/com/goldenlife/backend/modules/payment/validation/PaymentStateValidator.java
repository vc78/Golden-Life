package com.goldenlife.backend.modules.payment.validation;

import com.goldenlife.backend.modules.payment.enums.PaymentStatus;
import com.goldenlife.backend.modules.payment.exception.InvalidPaymentStateException;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * Guards PaymentStatus transitions so captured payments can never regress to failed/cancelled.
 */
@Component
public class PaymentStateValidator {

    private static final Map<PaymentStatus, Set<PaymentStatus>> ALLOWED_TRANSITIONS = new EnumMap<>(PaymentStatus.class);

    static {
        ALLOWED_TRANSITIONS.put(PaymentStatus.INITIATED, EnumSet.of(
                PaymentStatus.PENDING, PaymentStatus.AUTHORIZED, PaymentStatus.CAPTURED, PaymentStatus.FAILED, PaymentStatus.CANCELLED));
        ALLOWED_TRANSITIONS.put(PaymentStatus.PENDING, EnumSet.of(
                PaymentStatus.AUTHORIZED, PaymentStatus.CAPTURED, PaymentStatus.FAILED, PaymentStatus.CANCELLED));
        ALLOWED_TRANSITIONS.put(PaymentStatus.AUTHORIZED, EnumSet.of(
                PaymentStatus.CAPTURED, PaymentStatus.FAILED, PaymentStatus.CANCELLED));
        ALLOWED_TRANSITIONS.put(PaymentStatus.CAPTURED, EnumSet.of(
                PaymentStatus.PARTIALLY_REFUNDED, PaymentStatus.REFUNDED));
        ALLOWED_TRANSITIONS.put(PaymentStatus.PARTIALLY_REFUNDED, EnumSet.of(
                PaymentStatus.PARTIALLY_REFUNDED, PaymentStatus.REFUNDED));
        ALLOWED_TRANSITIONS.put(PaymentStatus.FAILED, EnumSet.of(
                PaymentStatus.INITIATED, PaymentStatus.PENDING));
        ALLOWED_TRANSITIONS.put(PaymentStatus.CANCELLED, EnumSet.noneOf(PaymentStatus.class));
        ALLOWED_TRANSITIONS.put(PaymentStatus.REFUNDED, EnumSet.noneOf(PaymentStatus.class));
    }

    public boolean canTransition(PaymentStatus current, PaymentStatus target) {
        if (current == null || target == null) {
            return false;
        }
        return ALLOWED_TRANSITIONS.getOrDefault(current, EnumSet.noneOf(PaymentStatus.class)).contains(target);
    }

    public void validateTransition(PaymentStatus current, PaymentStatus target) {
        if (!canTransition(current, target)) {
            throw new InvalidPaymentStateException(
                    "Invalid payment status transition from " + current + " to " + target
            );
        }
    }

    public boolean isTerminalSuccess(PaymentStatus status) {
        return status == PaymentStatus.CAPTURED
                || status == PaymentStatus.PARTIALLY_REFUNDED
                || status == PaymentStatus.REFUNDED;
    }
}
