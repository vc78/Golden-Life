package com.goldenlife.backend.modules.user.service;

import com.goldenlife.backend.modules.user.dto.response.UserRolesPermissionsResponse;

import java.util.List;

/**
 * Read-only service contract for querying user roles and permissions.
 */
public interface UserRolePermissionService {

    UserRolesPermissionsResponse getUserRolesAndPermissions(Long userId);

    List<String> getRoleNames(Long userId);

    List<String> getPermissionNames(Long userId);
}
