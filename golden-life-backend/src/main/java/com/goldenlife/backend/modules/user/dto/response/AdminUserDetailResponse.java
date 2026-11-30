package com.goldenlife.backend.modules.user.dto.response;

import com.goldenlife.backend.modules.user.entity.UserStatus;
import com.goldenlife.backend.modules.user.enums.Gender;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record AdminUserDetailResponse(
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
        String preferredLanguage,
        String occupation,
        List<String> roles,
        List<String> permissions,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
