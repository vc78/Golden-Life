package com.goldenlife.backend.integration.contract.compliance;

public interface ConsentVerificationContract {
    record ConsentRequest(Long customerId, String consentPurpose) {
        public ConsentRequest {
            if (customerId == null || customerId <= 0)
                throw new IllegalArgumentException("customerId is invalid");
            if (consentPurpose == null || consentPurpose.isBlank())
                throw new IllegalArgumentException("consentPurpose is required");
        }
    }

    boolean hasValidConsent(ConsentRequest request);
}
