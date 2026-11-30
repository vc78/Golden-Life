package com.goldenlife.backend.modules.user.dto.response;

public record RoleResponse(
        Long roleId,
        String roleName,
        String roleDescription
) {
}
