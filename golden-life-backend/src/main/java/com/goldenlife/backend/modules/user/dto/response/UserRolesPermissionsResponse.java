package com.goldenlife.backend.modules.user.dto.response;

import java.util.List;

public record UserRolesPermissionsResponse(
        Long userId,
        List<RoleResponse> roles,
        List<PermissionResponse> permissions
) {
}
