package com.goldenlife.backend.modules.user.service;

import com.goldenlife.backend.modules.user.dto.CustomerRegistrationRequest;
import com.goldenlife.backend.modules.user.dto.request.CustomerProfileUpdateRequest;
import com.goldenlife.backend.modules.user.entity.CustomerAddress;
import com.goldenlife.backend.modules.user.entity.User;
import com.goldenlife.backend.modules.user.entity.UserStatus;

/**
 * Centralized validation and input normalization service for User module operations.
 */
public interface UserValidationService {

    String normalizeName(String fullName);

    String normalizeEmail(String email);

    String normalizeAndValidateMobile(String mobileNumber);

    void validateRegistrationInput(CustomerRegistrationRequest request);

    void validateUniqueNewUser(String normalizedMobile, String normalizedEmail);

    void validateUniqueEmailForUpdate(String normalizedEmail, Long currentUserId);

    void validateProfileUpdateRequest(CustomerProfileUpdateRequest request);

    void validateAccountStatusTransition(UserStatus currentStatus, UserStatus targetStatus);

    void validateUserNotBlocked(User user);

    void validateAddressOwnership(CustomerAddress address, Long customerId);
}
