package com.goldenlife.backend.modules.user.service.impl;

import com.goldenlife.backend.modules.user.constants.UserConstants;
import com.goldenlife.backend.modules.user.dto.request.CustomerProfileUpdateRequest;
import com.goldenlife.backend.modules.user.dto.response.CustomerProfileResponse;
import com.goldenlife.backend.modules.user.entity.CustomerProfile;
import com.goldenlife.backend.modules.user.entity.User;
import com.goldenlife.backend.modules.user.exception.DuplicateUserException;
import com.goldenlife.backend.modules.user.exception.UserNotFoundException;
import com.goldenlife.backend.modules.user.mapper.CustomerProfileMapper;
import com.goldenlife.backend.modules.user.repository.CustomerProfileRepository;
import com.goldenlife.backend.modules.user.repository.UserRepository;
import com.goldenlife.backend.modules.user.service.UserAuditService;
import com.goldenlife.backend.modules.user.service.UserProfileService;
import com.goldenlife.backend.modules.user.service.UserValidationService;
import com.goldenlife.backend.modules.user.validation.UserInputNormalizer;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserProfileServiceImpl implements UserProfileService {

    private final UserRepository userRepository;
    private final CustomerProfileRepository customerProfileRepository;
    private final CustomerProfileMapper profileMapper;
    private final UserValidationService validationService;
    private final UserAuditService auditService;

    public UserProfileServiceImpl(
            UserRepository userRepository,
            CustomerProfileRepository customerProfileRepository,
            CustomerProfileMapper profileMapper,
            UserValidationService validationService,
            UserAuditService auditService
    ) {
        this.userRepository = userRepository;
        this.customerProfileRepository = customerProfileRepository;
        this.profileMapper = profileMapper;
        this.validationService = validationService;
        this.auditService = auditService;
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerProfileResponse getCustomerProfile(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));
        CustomerProfile profile = customerProfileRepository.findByUser_UserId(userId).orElse(null);
        return profileMapper.toResponse(user, profile);
    }

    @Override
    @Transactional
    public CustomerProfileResponse updateCustomerProfile(Long userId, CustomerProfileUpdateRequest request) {
        validationService.validateProfileUpdateRequest(request);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));
        validationService.validateUserNotBlocked(user);

        if (request.fullName() != null) {
            user.setFullName(validationService.normalizeName(request.fullName()));
        }

        if (request.email() != null) {
            String normalizedEmail = validationService.normalizeEmail(request.email());
            if (normalizedEmail != null) {
                validationService.validateUniqueEmailForUpdate(normalizedEmail, userId);
                if (!normalizedEmail.equalsIgnoreCase(user.getEmail())) {
                    user.setEmail(normalizedEmail);
                    user.setEmailVerified(false);
                }
            }
        }

        CustomerProfile profile = customerProfileRepository.findByUser_UserId(userId)
                .orElseGet(() -> new CustomerProfile(user));

        if (request.dateOfBirth() != null) {
            profile.setDateOfBirth(request.dateOfBirth());
        }
        if (request.gender() != null) {
            profile.setGender(request.gender());
        }
        if (request.profileImageUrl() != null) {
            profile.setProfileImageUrl(UserInputNormalizer.trimToNull(request.profileImageUrl()));
        }
        if (request.alternateMobileNumber() != null) {
            if (request.alternateMobileNumber().isBlank()) {
                profile.setAlternateMobileNumber(null);
            } else {
                profile.setAlternateMobileNumber(
                        validationService.normalizeAndValidateMobile(request.alternateMobileNumber())
                );
            }
        }
        if (request.preferredLanguage() != null && !request.preferredLanguage().isBlank()) {
            profile.setPreferredLanguage(request.preferredLanguage().trim());
        }
        if (request.occupation() != null) {
            profile.setOccupation(UserInputNormalizer.trimToNull(request.occupation()));
        }

        try {
            User savedUser = userRepository.saveAndFlush(user);
            CustomerProfile savedProfile = customerProfileRepository.save(profile);

            auditService.recordEvent(
                    savedUser,
                    UserConstants.ACTIVITY_PROFILE_UPDATED,
                    "Customer profile updated",
                    "CUSTOMER_PROFILE",
                    savedProfile.getCustomerId() != null ? savedProfile.getCustomerId().toString() : null
            );

            return profileMapper.toResponse(savedUser, savedProfile);
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateUserException("Email address is already in use by another account");
        }
    }
}
