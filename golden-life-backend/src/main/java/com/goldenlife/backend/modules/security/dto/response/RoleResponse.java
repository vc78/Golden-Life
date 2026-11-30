package com.goldenlife.backend.modules.security.dto.response;

import java.time.LocalDateTime;

public record RoleResponse(
        Long roleId,
        String roleName,
        String roleDescription,
        boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
