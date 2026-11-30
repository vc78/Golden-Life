package com.goldenlife.backend.modules.security.dto.response;

import java.time.LocalDateTime;
import java.util.List;

public record UserRoleResponse(
        Long userId,
        List<AssignedRoleDetail> roles
) {
    public record AssignedRoleDetail(
            Long userRoleId,
            Long roleId,
            String roleName,
            String roleDescription,
            boolean active,
            LocalDateTime assignedAt,
            Long assignedByUserId
    ) {
    }
}
