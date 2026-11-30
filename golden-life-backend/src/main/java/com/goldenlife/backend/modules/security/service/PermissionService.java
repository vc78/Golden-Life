package com.goldenlife.backend.modules.security.service;

import com.goldenlife.backend.modules.security.dto.response.PermissionResponse;

import java.util.List;

public interface PermissionService {

    List<PermissionResponse> getAllPermissions();

    List<PermissionResponse> getPermissionsByRoleId(Long roleId);

    PermissionResponse getPermissionByName(String permissionName);
}
