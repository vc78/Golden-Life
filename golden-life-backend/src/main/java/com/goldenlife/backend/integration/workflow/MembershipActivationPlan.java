package com.goldenlife.backend.integration.workflow;

import java.util.List;

public record MembershipActivationPlan(String idempotencyKey, List<WorkflowStep> steps) {
    public static MembershipActivationPlan create(String key) {
        if (key == null || key.isBlank())
            throw new IllegalArgumentException("idempotencyKey is required");
        return new MembershipActivationPlan(key, List.of(
                new WorkflowStep("read-configured-plan", "membership", "use plan amount and benefits", false),
                new WorkflowStep("validate-kit", "membership/catalog/inventory",
                        "validate eligible selected kit products and stock", true),
                new WorkflowStep("initiate-payment", "payment", "initiate configured membership payment", true),
                new WorkflowStep("confirm-payment", "payment", "require verified provider success", false),
                new WorkflowStep("activate-membership", "membership", "activate only after confirmed payment", false),
                new WorkflowStep("fulfill-kit", "membership", "create existing membership kit flow", true),
                new WorkflowStep("notify-customer", "notification", "queue customer notification", true)));
    }
}
