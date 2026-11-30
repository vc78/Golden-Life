
package com.goldenlife.backend.modules.user.dto;

import com.goldenlife.backend.modules.user.entity.UserStatus;
import java.time.LocalDateTime;

public record CustomerRegistrationResponse(

        Long userId,
        String fullName,
        String email,
        String mobileNumber,
        UserStatus accountStatus,
        LocalDateTime createdAt

) {}
