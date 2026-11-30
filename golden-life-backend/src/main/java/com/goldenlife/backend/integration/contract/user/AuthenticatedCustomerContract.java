package com.goldenlife.backend.integration.contract.user;

public interface AuthenticatedCustomerContract {
    record CustomerIdentity(Long customerId, String accountStatus) {
        public CustomerIdentity {
            if (customerId == null || customerId <= 0)
                throw new IllegalArgumentException("customerId is invalid");
        }
    }

    CustomerIdentity requireActiveCustomer(Object authenticationPrincipal);
}
