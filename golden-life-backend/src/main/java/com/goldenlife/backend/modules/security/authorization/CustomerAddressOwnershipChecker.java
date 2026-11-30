package com.goldenlife.backend.modules.security.authorization;

import com.goldenlife.backend.modules.security.enums.ResourceDomain;
import com.goldenlife.backend.modules.user.repository.CustomerAddressRepository;
import org.springframework.stereotype.Component;

@Component
public class CustomerAddressOwnershipChecker implements ResourceOwnershipChecker {

    private final CustomerAddressRepository addressRepository;

    public CustomerAddressOwnershipChecker(CustomerAddressRepository addressRepository) {
        this.addressRepository = addressRepository;
    }

    @Override
    public ResourceDomain supportedDomain() {
        return ResourceDomain.CUSTOMER_ADDRESS;
    }

    @Override
    public boolean isOwner(Long userId, Long resourceId) {
        if (userId == null || resourceId == null) {
            return false;
        }
        return addressRepository.findById(resourceId)
                .map(address -> address.getCustomerProfile() != null
                        && address.getCustomerProfile().getUser() != null
                        && userId.equals(address.getCustomerProfile().getUser().getUserId()))
                .orElse(false);
    }
}
