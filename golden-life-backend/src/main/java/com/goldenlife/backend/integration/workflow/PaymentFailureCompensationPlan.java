package com.goldenlife.backend.integration.workflow;

import java.util.List;

public record PaymentFailureCompensationPlan(String paymentIdempotencyKey, List<WorkflowStep> compensationSteps) {
    public static PaymentFailureCompensationPlan create(String key, Long orderId) {
        if (key == null || key.isBlank())
            throw new IllegalArgumentException("paymentIdempotencyKey is required");
        if (orderId == null || orderId <= 0)
            throw new IllegalArgumentException("orderId is invalid");
        return new PaymentFailureCompensationPlan(key, List.of(
                new WorkflowStep("release-reservation", "inventory", "release reservation once", true),
                new WorkflowStep("record-payment-failure", "payment", "persist provider-verified failure", false),
                new WorkflowStep("cancel-or-fail-order", "order", "apply valid lifecycle transition", true),
                new WorkflowStep("notify-customer", "notification", "queue customer notification", true)));
    }
}
