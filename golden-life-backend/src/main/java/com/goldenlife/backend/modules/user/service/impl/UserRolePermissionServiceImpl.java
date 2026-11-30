package com.goldenlife.backend.modules.user.service.impl;

import com.goldenlife.backend.modules.user.dto.response.PermissionResponse;
import com.goldenlife.backend.modules.user.dto.response.RoleResponse;
import com.goldenlife.backend.modules.user.dto.response.UserRolesPermissionsResponse;
import com.goldenlife.backend.modules.user.entity.Role;
import com.goldenlife.backend.modules.user.entity.RolePermission;
import com.goldenlife.backend.modules.user.entity.UserRole;
import com.goldenlife.backend.modules.user.exception.UserNotFoundException;
import com.goldenlife.backend.modules.user.mapper.RolePermissionMapper;
import com.goldenlife.backend.modules.user.repository.RolePermissionRepository;
import com.goldenlife.backend.modules.user.repository.UserRepository;
import com.goldenlife.backend.modules.user.repository.UserRoleRepository;
import com.goldenlife.backend.modules.user.service.UserRolePermissionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class UserRolePermissionServiceImpl implements UserRolePermissionService {

    private final UserRepository userRepository;
    private final UserRoleRepository userRoleRepository;
    private final RolePermissionRepository rolePermissionRepository;
    private final RolePermissionMapper rolePermissionMapper;

    public UserRolePermissionServiceImpl(
            UserRepository userRepository,
            UserRoleRepository userRoleRepository,
            RolePermissionRepository rolePermissionRepository,
            RolePermissionMapper rolePermissionMapper
    ) {
        this.userRepository = userRepository;
        this.userRoleRepository = userRoleRepository;
        this.rolePermissionRepository = rolePermissionRepository;
        this.rolePermissionMapper = rolePermissionMapper;
    }

    @Override
    public UserRolesPermissionsResponse getUserRolesAndPermissions(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new UserNotFoundException("User not found with id: " + userId);
        }

        List<UserRole> userRoles = userRoleRepository.findActiveRolesByUserId(userId);
        List<Role> roles = userRoles.stream().map(UserRole::getRole).toList();
        List<RoleResponse> roleResponses = roles.stream()
                .map(rolePermissionMapper::toRoleResponse)
                .toList();

        if (roles.isEmpty()) {
            return new UserRolesPermissionsResponse(userId, roleResponses, Collections.emptyList());
        }

        List<Long> roleIds = roles.stream().map(Role::getRoleId).toList();
        List<RolePermission> rolePermissions = rolePermissionRepository.findAllByRoleIdsWithPermission(roleIds);

        Map<Long, PermissionResponse> distinctPermissions = new LinkedHashMap<>();
        for (RolePermission rp : rolePermissions) {
            distinctPermissions.putIfAbsent(
                    rp.getPermission().getPermissionId(),
                    rolePermissionMapper.toPermissionResponse(rp.getPermission())
            );
        }

        return new UserRolesPermissionsResponse(
                userId,
                roleResponses,
                List.copyOf(distinctPermissions.values())
        );
    }

    @Override
    public List<String> getRoleNames(Long userId) {
        return userRoleRepository.findActiveRolesByUserId(userId).stream()
                .map(ur -> ur.getRole().getRoleName())
                .distinct()
                .toList();
    }

    @Override
    public List<String> getPermissionNames(Long userId) {
        List<UserRole> userRoles = userRoleRepository.findActiveRolesByUserId(userId);
        if (userRoles.isEmpty()) {
            return Collections.emptyList();
        }
        List<Long> roleIds = userRoles.stream().map(ur -> ur.getRole().getRoleId()).toList();
        return rolePermissionRepository.findAllByRoleIdsWithPermission(roleIds).stream()
                .map(rp -> rp.getPermission().getPermissionName())
                .distinct()
                .toList();
    }
}
