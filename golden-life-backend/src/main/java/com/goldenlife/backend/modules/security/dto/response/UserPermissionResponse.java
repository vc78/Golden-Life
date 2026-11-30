package com.goldenlife.backend.modules.security.dto.response;

import java.util.List;
import java.util.Set;

public record UserPermissionResponse(
        Long userId,
        Set<String> roles,
        Set<String> effectivePermissions,
        List<PermissionResponse> permissionDetails
) {
}
