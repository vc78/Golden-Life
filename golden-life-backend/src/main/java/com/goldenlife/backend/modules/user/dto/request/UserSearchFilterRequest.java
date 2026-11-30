package com.goldenlife.backend.modules.user.dto.request;

import com.goldenlife.backend.modules.user.entity.UserStatus;
import java.time.LocalDate;

public record UserSearchFilterRequest(
        String keyword,
        UserStatus accountStatus,
        LocalDate registeredFrom,
        LocalDate registeredTo
) {
}
