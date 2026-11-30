package com.goldenlife.backend.modules.security.dto.response;

import java.time.LocalDateTime;

public record PermissionResponse(
        Long permissionId,
        String permissionName,
        String moduleName,
        String permissionDescription,
        LocalDateTime createdAt
) {
}
