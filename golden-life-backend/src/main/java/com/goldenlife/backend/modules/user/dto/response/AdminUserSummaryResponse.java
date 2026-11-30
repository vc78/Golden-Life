package com.goldenlife.backend.modules.user.dto.response;

import com.goldenlife.backend.modules.user.entity.UserStatus;
import java.time.LocalDateTime;

public record AdminUserSummaryResponse(
        Long userId,
        String fullName,
        String email,
        String mobileNumber,
        UserStatus accountStatus,
        boolean emailVerified,
        boolean mobileVerified,
        LocalDateTime createdAt
) {
}
