package com.goldenlife.backend.modules.user.dto.response;

import com.goldenlife.backend.modules.user.entity.UserStatus;
import com.goldenlife.backend.modules.user.enums.Gender;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record CustomerProfileResponse(
        Long userId,
        Long customerId,
        String fullName,
        String email,
        String mobileNumber,
        UserStatus accountStatus,
        boolean emailVerified,
        boolean mobileVerified,
        LocalDate dateOfBirth,
        Gender gender,
        String profileImageUrl,
        String alternateMobileNumber,
        String preferredLanguage,
        String occupation,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
