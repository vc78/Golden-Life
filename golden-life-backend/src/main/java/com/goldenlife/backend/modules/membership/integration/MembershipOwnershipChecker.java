package com.goldenlife.backend.modules.membership.integration;

import com.goldenlife.backend.modules.membership.repository.CustomerMembershipRepository;
import com.goldenlife.backend.modules.security.authorization.ResourceOwnershipChecker;
import com.goldenlife.backend.modules.security.enums.ResourceDomain;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class MembershipOwnershipChecker implements ResourceOwnershipChecker {

    private final CustomerMembershipRepository membershipRepository;

    public MembershipOwnershipChecker(CustomerMembershipRepository membershipRepository) {
        this.membershipRepository = membershipRepository;
    }

    @Override
    public ResourceDomain supportedDomain() {
        return ResourceDomain.MEMBERSHIP;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isOwner(Long userId, Long resourceId) {
        if (userId == null || resourceId == null) {
            return false;
        }
        return membershipRepository.findWithDetailsByMembershipId(resourceId)
                .map(m -> m.getUser() != null && userId.equals(m.getUser().getUserId()))
                .orElse(false);
    }
}
