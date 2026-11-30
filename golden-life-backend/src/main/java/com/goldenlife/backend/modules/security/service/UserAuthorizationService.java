package com.goldenlife.backend.modules.security.service;

import com.goldenlife.backend.modules.security.dto.response.UserPermissionResponse;
import com.goldenlife.backend.modules.security.dto.response.UserRoleResponse;

import java.util.Collection;
import java.util.Set;

public interface UserAuthorizationService {

    UserRoleResponse getUserRoles(Long userId);

    UserPermissionResponse getUserEffectivePermissions(Long userId);

    Set<String> getEffectiveRoleNames(Long userId);

    Set<String> getEffectivePermissionNames(Long userId);

    boolean hasRole(Long userId, String roleName);

    boolean hasPermission(Long userId, String permissionName);

    boolean hasAllPermissions(Long userId, Collection<String> permissionNames);

    boolean hasAnyPermission(Long userId, Collection<String> permissionNames);

    void invalidateUserAuthorizationCache(Long userId);
}
