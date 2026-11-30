package com.goldenlife.backend.modules.user.dto.response;

public record PermissionResponse(
        Long permissionId,
        String permissionName,
        String moduleName,
        String permissionDescription
) {
}
