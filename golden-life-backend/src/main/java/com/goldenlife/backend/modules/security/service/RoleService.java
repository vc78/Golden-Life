package com.goldenlife.backend.modules.security.service;

import com.goldenlife.backend.modules.security.dto.response.RoleResponse;

import java.util.List;

public interface RoleService {

    List<RoleResponse> getAllRoles();

    RoleResponse getRoleById(Long roleId);

    RoleResponse getRoleByName(String roleName);
}
