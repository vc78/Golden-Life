package com.goldenlife.backend.integration.workflow;

public record WorkflowStep(String name, String owningModule, String action, boolean compensatable) {
    public WorkflowStep {
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("step name is required");
    }
}
