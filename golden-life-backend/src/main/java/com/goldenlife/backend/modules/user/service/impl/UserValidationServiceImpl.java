package com.goldenlife.backend.modules.user.service.impl;

import com.goldenlife.backend.modules.user.dto.CustomerRegistrationRequest;
import com.goldenlife.backend.modules.user.dto.request.CustomerProfileUpdateRequest;
import com.goldenlife.backend.modules.user.entity.CustomerAddress;
import com.goldenlife.backend.modules.user.entity.User;
import com.goldenlife.backend.modules.user.entity.UserStatus;
import com.goldenlife.backend.modules.user.exception.DuplicateUserException;
import com.goldenlife.backend.modules.user.exception.InvalidUserOperationException;
import com.goldenlife.backend.modules.user.exception.InvalidUserStatusException;
import com.goldenlife.backend.modules.user.exception.UserAccessDeniedException;
import com.goldenlife.backend.modules.user.repository.UserRepository;
import com.goldenlife.backend.modules.user.service.UserValidationService;
import com.goldenlife.backend.modules.user.validation.UserInputNormalizer;
import org.springframework.stereotype.Service;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

@Service
public class UserValidationServiceImpl implements UserValidationService {

    private static final Map<UserStatus, Set<UserStatus>> ALLOWED_ADMIN_TRANSITIONS = new EnumMap<>(UserStatus.class);

    static {
        ALLOWED_ADMIN_TRANSITIONS.put(
                UserStatus.PENDING_VERIFICATION,
                EnumSet.of(UserStatus.ACTIVE, UserStatus.INACTIVE, UserStatus.BLOCKED)
        );
        ALLOWED_ADMIN_TRANSITIONS.put(
                UserStatus.ACTIVE,
                EnumSet.of(UserStatus.INACTIVE, UserStatus.BLOCKED)
        );
        ALLOWED_ADMIN_TRANSITIONS.put(
                UserStatus.INACTIVE,
                EnumSet.of(UserStatus.ACTIVE, UserStatus.BLOCKED)
        );
        ALLOWED_ADMIN_TRANSITIONS.put(
                UserStatus.BLOCKED,
                EnumSet.of(UserStatus.ACTIVE, UserStatus.INACTIVE)
        );
    }

    private final UserRepository userRepository;

    public UserValidationServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public String normalizeName(String fullName) {
        return UserInputNormalizer.normalizeName(fullName);
    }

    @Override
    public String normalizeEmail(String email) {
        return UserInputNormalizer.normalizeEmail(email);
    }

    @Override
    public String normalizeAndValidateMobile(String mobileNumber) {
        String normalized = UserInputNormalizer.normalizeMobileNumber(mobileNumber);
        if (!UserInputNormalizer.isValidIndianMobile(normalized)) {
            throw new InvalidUserOperationException("Enter a valid 10-digit Indian mobile number");
        }
        return normalized;
    }

    @Override
    public void validateRegistrationInput(CustomerRegistrationRequest request) {
        if (request == null) {
            throw new InvalidUserOperationException("Registration payload is required");
        }
        String normalizedName = normalizeName(request.fullName());
        if (normalizedName == null || normalizedName.length() < 2) {
            throw new InvalidUserOperationException("Full name must contain at least 2 characters");
        }
        normalizeAndValidateMobile(request.mobileNumber());
        if (request.password() == null || request.password().isBlank() || request.password().length() < 8) {
            throw new InvalidUserOperationException("Password must contain between 8 and 72 characters");
        }
    }

    @Override
    public void validateUniqueNewUser(String normalizedMobile, String normalizedEmail) {
        if (userRepository.existsByMobileNumber(normalizedMobile)) {
            throw new DuplicateUserException("Mobile number is already registered: " + normalizedMobile);
        }
        if (normalizedEmail != null && userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateUserException("Email address is already registered: " + normalizedEmail);
        }
    }

    @Override
    public void validateUniqueEmailForUpdate(String normalizedEmail, Long currentUserId) {
        if (normalizedEmail != null && userRepository.existsByEmailIgnoreCaseAndUserIdNot(normalizedEmail, currentUserId)) {
            throw new DuplicateUserException("Email address is already registered: " + normalizedEmail);
        }
    }

    @Override
    public void validateProfileUpdateRequest(CustomerProfileUpdateRequest request) {
        if (request == null) {
            throw new InvalidUserOperationException("Profile update request is required");
        }
        if (request.fullName() != null) {
            String normalizedName = normalizeName(request.fullName());
            if (normalizedName == null || normalizedName.length() < 2) {
                throw new InvalidUserOperationException("Full name must contain at least 2 characters");
            }
        }
        if (request.alternateMobileNumber() != null && !request.alternateMobileNumber().isBlank()) {
            normalizeAndValidateMobile(request.alternateMobileNumber());
        }
    }

    @Override
    public void validateAccountStatusTransition(UserStatus currentStatus, UserStatus targetStatus) {
        if (currentStatus == null || targetStatus == null) {
            throw new InvalidUserStatusException("Account status cannot be null");
        }
        if (currentStatus == targetStatus) {
            throw new InvalidUserStatusException("User account is already in status: " + targetStatus);
        }
        Set<UserStatus> allowed = ALLOWED_ADMIN_TRANSITIONS.getOrDefault(currentStatus, EnumSet.noneOf(UserStatus.class));
        if (!allowed.contains(targetStatus)) {
            throw new InvalidUserStatusException(
                    "Invalid account status transition from " + currentStatus + " to " + targetStatus
            );
        }
    }

    @Override
    public void validateUserNotBlocked(User user) {
        if (user.getAccountStatus() == UserStatus.BLOCKED) {
            throw new InvalidUserStatusException("Operation not allowed because the account is blocked");
        }
    }

    @Override
    public void validateAddressOwnership(CustomerAddress address, Long customerId) {
        if (address.getCustomerProfile() == null
                || !address.getCustomerProfile().getCustomerId().equals(customerId)) {
            throw new UserAccessDeniedException("You do not have permission to access or modify this address");
        }
    }
}
