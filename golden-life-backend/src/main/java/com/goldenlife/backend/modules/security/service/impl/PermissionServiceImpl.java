package com.goldenlife.backend.modules.security.service.impl;

import com.goldenlife.backend.modules.security.dto.response.PermissionResponse;
import com.goldenlife.backend.modules.security.exception.PermissionNotFoundException;
import com.goldenlife.backend.modules.security.exception.RoleNotFoundException;
import com.goldenlife.backend.modules.security.mapper.SecurityMapper;
import com.goldenlife.backend.modules.security.service.PermissionService;
import com.goldenlife.backend.modules.user.repository.PermissionRepository;
import com.goldenlife.backend.modules.user.repository.RolePermissionRepository;
import com.goldenlife.backend.modules.user.repository.RoleRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class PermissionServiceImpl implements PermissionService {

    private final PermissionRepository permissionRepository;
    private final RoleRepository roleRepository;
    private final RolePermissionRepository rolePermissionRepository;
    private final SecurityMapper securityMapper;

    public PermissionServiceImpl(
            PermissionRepository permissionRepository,
            RoleRepository roleRepository,
            RolePermissionRepository rolePermissionRepository,
            SecurityMapper securityMapper
    ) {
        this.permissionRepository = permissionRepository;
        this.roleRepository = roleRepository;
        this.rolePermissionRepository = rolePermissionRepository;
        this.securityMapper = securityMapper;
    }

    @Override
    public List<PermissionResponse> getAllPermissions() {
        return permissionRepository.findAll(Sort.by(Sort.Direction.ASC, "moduleName", "permissionName")).stream()
                .map(securityMapper::toPermissionResponse)
                .toList();
    }

    @Override
    public List<PermissionResponse> getPermissionsByRoleId(Long roleId) {
        if (!roleRepository.existsById(roleId)) {
            throw new RoleNotFoundException("Role not found with id: " + roleId);
        }
        return rolePermissionRepository.findAllByRoleIdsWithPermission(List.of(roleId)).stream()
                .map(rp -> securityMapper.toPermissionResponse(rp.getPermission()))
                .toList();
    }

    @Override
    public PermissionResponse getPermissionByName(String permissionName) {
        if (permissionName == null || permissionName.isBlank()) {
            throw new PermissionNotFoundException("Permission name cannot be blank");
        }
        return permissionRepository.findByPermissionName(permissionName.trim().toUpperCase())
                .map(securityMapper::toPermissionResponse)
                .orElseThrow(() -> new PermissionNotFoundException("Permission not found: " + permissionName));
    }
}
