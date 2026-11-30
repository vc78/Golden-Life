package com.goldenlife.backend.modules.security.authorization;

import com.goldenlife.backend.modules.security.enums.ResourceDomain;
import com.goldenlife.backend.modules.user.repository.UserRepository;
import org.springframework.stereotype.Component;

@Component
public class UserAccountOwnershipChecker implements ResourceOwnershipChecker {

    private final UserRepository userRepository;

    public UserAccountOwnershipChecker(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public ResourceDomain supportedDomain() {
        return ResourceDomain.USER;
    }

    @Override
    public boolean isOwner(Long userId, Long resourceId) {
        if (userId == null || resourceId == null || !userId.equals(resourceId)) {
            return false;
        }
        return userRepository.existsById(resourceId);
    }
}
