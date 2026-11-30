package com.goldenlife.backend.integration.contract.membership;

public interface MembershipActivationContract {
    record ActivationRequest(Long customerId, Long membershipId, Long confirmedPaymentId, String idempotencyKey) {
        public ActivationRequest {
            if (customerId == null || customerId <= 0)
                throw new IllegalArgumentException("customerId is invalid");
            if (membershipId == null || membershipId <= 0)
                throw new IllegalArgumentException("membershipId is invalid");
            if (confirmedPaymentId == null || confirmedPaymentId <= 0)
                throw new IllegalArgumentException("confirmedPaymentId is required");
            if (idempotencyKey == null || idempotencyKey.isBlank())
                throw new IllegalArgumentException("idempotencyKey is required");
        }
    }

    record ActivationResult(boolean activated, String status, String failureCode) {
    }

    ActivationResult activate(ActivationRequest request);
}
