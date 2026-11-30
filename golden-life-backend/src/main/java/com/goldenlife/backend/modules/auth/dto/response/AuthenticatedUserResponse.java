package com.goldenlife.backend.modules.auth.dto.response;

import com.goldenlife.backend.modules.user.entity.UserStatus;
import java.util.List;

public record AuthenticatedUserResponse(
        Long userId,
        String fullName,
        String email,
        String mobileNumber,
        UserStatus accountStatus,
        boolean emailVerified,
        boolean mobileVerified,
        Long sessionId,
        List<String> roles,
        List<String> permissions
) {
}
