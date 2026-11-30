package com.goldenlife.backend.integration.contract.order;

public interface OrderLifecycleContract {
    record LifecycleUpdate(Long orderId, Long actorId, String targetStatus, String reason, String idempotencyKey) {
        public LifecycleUpdate {
            if (orderId == null || orderId <= 0)
                throw new IllegalArgumentException("orderId is invalid");
            if (targetStatus == null || targetStatus.isBlank())
                throw new IllegalArgumentException("targetStatus is required");
            if (idempotencyKey == null || idempotencyKey.isBlank())
                throw new IllegalArgumentException("idempotencyKey is required");
        }
    }

    boolean applyUpdate(LifecycleUpdate update);
}
