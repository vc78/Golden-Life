package com.goldenlife.backend.modules.user.service.impl;

import com.goldenlife.backend.modules.user.constants.UserConstants;
import com.goldenlife.backend.modules.user.entity.User;
import com.goldenlife.backend.modules.user.entity.UserStatus;
import com.goldenlife.backend.modules.user.exception.InvalidUserStatusException;
import com.goldenlife.backend.modules.user.exception.UserAccessDeniedException;
import com.goldenlife.backend.modules.user.exception.UserNotFoundException;
import com.goldenlife.backend.modules.user.repository.UserRepository;
import com.goldenlife.backend.modules.user.service.AuthenticatedUserService;
import com.goldenlife.backend.modules.user.service.UserRolePermissionService;
import com.goldenlife.backend.modules.user.validation.UserInputNormalizer;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class AuthenticatedUserServiceImpl implements AuthenticatedUserService {

    private static final Set<String> ADMIN_VIEW_AUTHORITIES = Set.of(
            "ROLE_" + UserConstants.ROLE_SUPER_ADMIN,
            "ROLE_" + UserConstants.ROLE_CUSTOMER_SUPPORT,
            "ROLE_" + UserConstants.ROLE_AUDITOR,
            UserConstants.ROLE_SUPER_ADMIN,
            UserConstants.ROLE_CUSTOMER_SUPPORT,
            UserConstants.ROLE_AUDITOR,
            UserConstants.PERMISSION_USER_VIEW
    );

    private static final Set<String> ADMIN_MANAGE_AUTHORITIES = Set.of(
            "ROLE_" + UserConstants.ROLE_SUPER_ADMIN,
            UserConstants.ROLE_SUPER_ADMIN,
            UserConstants.PERMISSION_USER_UPDATE,
            UserConstants.PERMISSION_USER_BLOCK
    );

    private final UserRepository userRepository;
    private final UserRolePermissionService rolePermissionService;

    public AuthenticatedUserServiceImpl(
            UserRepository userRepository,
            UserRolePermissionService rolePermissionService
    ) {
        this.userRepository = userRepository;
        this.rolePermissionService = rolePermissionService;
    }

    @Override
    public User requireAuthenticatedUser(Authentication authentication) {
        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication.getName() == null
                || "anonymousUser".equalsIgnoreCase(authentication.getName())) {
            throw new AuthenticationCredentialsNotFoundException("Authentication is required");
        }

        String identifier = authentication.getName().trim();
        return findUserByPrincipalIdentifier(identifier)
                .orElseThrow(() -> new UserNotFoundException("Authenticated user account was not found"));
    }

    @Override
    public User requireActiveAuthenticatedUser(Authentication authentication) {
        User user = requireAuthenticatedUser(authentication);
        if (user.getAccountStatus() == UserStatus.BLOCKED) {
            throw new InvalidUserStatusException("Your account is blocked and cannot perform this action");
        }
        if (user.getAccountStatus() == UserStatus.INACTIVE) {
            throw new InvalidUserStatusException("Your account is inactive");
        }
        return user;
    }

    @Override
    public void requireSelfOrAdmin(Authentication authentication, Long targetUserId) {
        User currentUser = requireAuthenticatedUser(authentication);
        if (currentUser.getUserId().equals(targetUserId)) {
            return;
        }
        if (!hasAuthorityOrDbPrivilege(authentication, currentUser.getUserId(), ADMIN_VIEW_AUTHORITIES, false)) {
            throw new UserAccessDeniedException("You do not have permission to access another customer's record");
        }
    }

    @Override
    public void requireAdminUserViewAccess(Authentication authentication) {
        User currentUser = requireActiveAuthenticatedUser(authentication);
        if (!hasAuthorityOrDbPrivilege(authentication, currentUser.getUserId(), ADMIN_VIEW_AUTHORITIES, false)) {
            throw new UserAccessDeniedException("Administrative privileges are required to view user records");
        }
    }

    @Override
    public void requireAdminUserManageAccess(Authentication authentication) {
        User currentUser = requireActiveAuthenticatedUser(authentication);
        if (!hasAuthorityOrDbPrivilege(authentication, currentUser.getUserId(), ADMIN_MANAGE_AUTHORITIES, true)) {
            throw new UserAccessDeniedException("Administrative privileges are required to modify user account status");
        }
    }

    private Optional<User> findUserByPrincipalIdentifier(String identifier) {
        if (identifier.chars().allMatch(Character::isDigit) && identifier.length() != 10) {
            Optional<User> byId = userRepository.findById(Long.parseLong(identifier));
            if (byId.isPresent()) {
                return byId;
            }
        }
        String normalizedMobile = UserInputNormalizer.normalizeMobileNumber(identifier);
        if (UserInputNormalizer.isValidIndianMobile(normalizedMobile)) {
            Optional<User> byMobile = userRepository.findByMobileNumber(normalizedMobile);
            if (byMobile.isPresent()) {
                return byMobile;
            }
        }
        String normalizedEmail = UserInputNormalizer.normalizeEmail(identifier);
        if (normalizedEmail != null && normalizedEmail.contains("@")) {
            Optional<User> byEmail = userRepository.findByEmailIgnoreCase(normalizedEmail);
            if (byEmail.isPresent()) {
                return byEmail;
            }
        }
        if (identifier.chars().allMatch(Character::isDigit)) {
            return userRepository.findById(Long.parseLong(identifier));
        }
        return Optional.empty();
    }

    private boolean hasAuthorityOrDbPrivilege(
            Authentication authentication,
            Long userId,
            Set<String> requiredAuthorities,
            boolean manageOperation
    ) {
        Set<String> granted = authentication.getAuthorities() == null
                ? Set.of()
                : authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());

        boolean hasGrantedAuthority = granted.stream().anyMatch(requiredAuthorities::contains);
        if (hasGrantedAuthority) {
            return true;
        }

        List<String> dbRoles = rolePermissionService.getRoleNames(userId);
        List<String> dbPermissions = rolePermissionService.getPermissionNames(userId);
        if (manageOperation) {
            return dbRoles.contains(UserConstants.ROLE_SUPER_ADMIN)
                    || dbPermissions.contains(UserConstants.PERMISSION_USER_UPDATE)
                    || dbPermissions.contains(UserConstants.PERMISSION_USER_BLOCK);
        }
        return dbRoles.contains(UserConstants.ROLE_SUPER_ADMIN)
                || dbRoles.contains(UserConstants.ROLE_CUSTOMER_SUPPORT)
                || dbRoles.contains(UserConstants.ROLE_AUDITOR)
                || dbPermissions.contains(UserConstants.PERMISSION_USER_VIEW);
    }
}
