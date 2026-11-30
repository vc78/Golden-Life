package com.goldenlife.backend.integration.workflow;

import java.util.List;

public record CheckoutWorkflowPlan(String idempotencyKey, List<WorkflowStep> steps,
        List<WorkflowStep> compensationSteps) {
    public CheckoutWorkflowPlan {
        if (idempotencyKey == null || idempotencyKey.isBlank())
            throw new IllegalArgumentException("idempotencyKey is required");
        steps = List.copyOf(steps);
        compensationSteps = List.copyOf(compensationSteps);
    }

    public static CheckoutWorkflowPlan create(String idempotencyKey) {
        List<WorkflowStep> steps = List.of(
                new WorkflowStep("validate-cart", "cart", "retrieve and validate owned cart", true),
                new WorkflowStep("validate-catalog", "catalog", "validate variants and configured prices", true),
                new WorkflowStep("validate-marketing", "marketing", "validate coupon eligibility", true),
                new WorkflowStep("validate-inventory", "inventory", "verify availability", true),
                new WorkflowStep("create-order", "order", "create order snapshot", true),
                new WorkflowStep("reserve-inventory", "inventory", "reserve stock", true),
                new WorkflowStep("initiate-payment", "payment", "create payment request", true),
                new WorkflowStep("confirm-payment", "payment", "confirm only verified provider success", false),
                new WorkflowStep("confirm-order", "order", "confirm order lifecycle", false),
                new WorkflowStep("notify", "notification", "queue notification", true));
        List<WorkflowStep> compensation = List.of(
                new WorkflowStep("release-inventory", "inventory", "release reservation using idempotency key", true),
                new WorkflowStep("cancel-payment-flow", "payment", "do not confirm pending or failed payment", true),
                new WorkflowStep("cancel-order", "order", "apply valid cancellation lifecycle", true));
        return new CheckoutWorkflowPlan(idempotencyKey, steps, compensation);
    }
}
