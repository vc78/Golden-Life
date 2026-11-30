package com.goldenlife.backend.modules.security.authorization;

import com.goldenlife.backend.modules.security.enums.ResourceDomain;
import com.goldenlife.backend.modules.user.repository.CustomerProfileRepository;
import org.springframework.stereotype.Component;

@Component
public class CustomerProfileOwnershipChecker implements ResourceOwnershipChecker {

    private final CustomerProfileRepository customerProfileRepository;

    public CustomerProfileOwnershipChecker(CustomerProfileRepository customerProfileRepository) {
        this.customerProfileRepository = customerProfileRepository;
    }

    @Override
    public ResourceDomain supportedDomain() {
        return ResourceDomain.CUSTOMER_PROFILE;
    }

    @Override
    public boolean isOwner(Long userId, Long resourceId) {
        if (userId == null || resourceId == null) {
            return false;
        }
        return customerProfileRepository.findById(resourceId)
                .map(profile -> profile.getUser() != null && userId.equals(profile.getUser().getUserId()))
                .orElse(false);
    }
}
