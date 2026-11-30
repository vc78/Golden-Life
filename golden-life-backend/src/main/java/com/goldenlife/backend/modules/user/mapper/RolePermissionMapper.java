package com.goldenlife.backend.modules.user.mapper;

import com.goldenlife.backend.modules.user.dto.response.PermissionResponse;
import com.goldenlife.backend.modules.user.dto.response.RoleResponse;
import com.goldenlife.backend.modules.user.entity.Permission;
import com.goldenlife.backend.modules.user.entity.Role;
import org.springframework.stereotype.Component;

@Component
public class RolePermissionMapper {

    public RoleResponse toRoleResponse(Role role) {
        return new RoleResponse(
                role.getRoleId(),
                role.getRoleName(),
                role.getRoleDescription()
        );
    }

    public PermissionResponse toPermissionResponse(Permission permission) {
        return new PermissionResponse(
                permission.getPermissionId(),
                permission.getPermissionName(),
                permission.getModuleName(),
                permission.getPermissionDescription()
        );
    }
}
