package com.goldenlife.backend.modules.security.service.impl;

import com.goldenlife.backend.modules.auth.principal.GoldenLifeUserPrincipal;
import com.goldenlife.backend.modules.security.service.SecurityContextUserResolver;
import com.goldenlife.backend.modules.user.entity.User;
import com.goldenlife.backend.modules.user.entity.UserStatus;
import com.goldenlife.backend.modules.user.exception.InvalidUserStatusException;
import com.goldenlife.backend.modules.user.exception.UserNotFoundException;
import com.goldenlife.backend.modules.user.repository.UserRepository;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class SecurityContextUserResolverImpl implements SecurityContextUserResolver {

    private final UserRepository userRepository;

    public SecurityContextUserResolverImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public User requireAuthenticatedUser(Authentication authentication) {
        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication.getName() == null
                || "anonymousUser".equalsIgnoreCase(authentication.getName())) {
            throw new AuthenticationCredentialsNotFoundException("Authentication is required");
        }

        if (authentication.getPrincipal() instanceof GoldenLifeUserPrincipal principal) {
            return userRepository.findById(principal.getUserId())
                    .orElseThrow(() -> new UserNotFoundException("Authenticated user not found"));
        }

        String identifier = authentication.getName().trim();
        return findByIdentifier(identifier)
                .orElseThrow(() -> new UserNotFoundException("Authenticated user not found"));
    }

    @Override
    public User requireActiveAuthenticatedUser(Authentication authentication) {
        User user = requireAuthenticatedUser(authentication);
        if (user.getAccountStatus() != UserStatus.ACTIVE) {
            throw new InvalidUserStatusException("User account is not active: " + user.getAccountStatus());
        }
        return user;
    }

    private Optional<User> findByIdentifier(String identifier) {
        if (identifier.contains("@")) {
            return userRepository.findByEmailIgnoreCase(identifier.toLowerCase(Locale.ROOT));
        }
        String digits = identifier.replaceAll("[\\s\\-()]", "");
        if (digits.matches("^[6-9][0-9]{9}$")) {
            Optional<User> byMobile = userRepository.findByMobileNumber(digits);
            if (byMobile.isPresent()) {
                return byMobile;
            }
        }
        if (digits.chars().allMatch(Character::isDigit)) {
            return userRepository.findById(Long.parseLong(digits));
        }
        return Optional.empty();
    }
}
