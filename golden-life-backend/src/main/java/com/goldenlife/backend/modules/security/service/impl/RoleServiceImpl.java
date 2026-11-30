package com.goldenlife.backend.modules.security.service.impl;

import com.goldenlife.backend.modules.security.dto.response.RoleResponse;
import com.goldenlife.backend.modules.security.exception.RoleNotFoundException;
import com.goldenlife.backend.modules.security.mapper.SecurityMapper;
import com.goldenlife.backend.modules.security.service.RoleService;
import com.goldenlife.backend.modules.user.repository.RoleRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;
    private final SecurityMapper securityMapper;

    public RoleServiceImpl(RoleRepository roleRepository, SecurityMapper securityMapper) {
        this.roleRepository = roleRepository;
        this.securityMapper = securityMapper;
    }

    @Override
    public List<RoleResponse> getAllRoles() {
        return roleRepository.findAll(Sort.by(Sort.Direction.ASC, "roleId")).stream()
                .map(securityMapper::toRoleResponse)
                .toList();
    }

    @Override
    public RoleResponse getRoleById(Long roleId) {
        return roleRepository.findById(roleId)
                .map(securityMapper::toRoleResponse)
                .orElseThrow(() -> new RoleNotFoundException("Role not found with id: " + roleId));
    }

    @Override
    public RoleResponse getRoleByName(String roleName) {
        if (roleName == null || roleName.isBlank()) {
            throw new RoleNotFoundException("Role name cannot be blank");
        }
        return roleRepository.findByRoleName(roleName.trim().toUpperCase())
                .map(securityMapper::toRoleResponse)
                .orElseThrow(() -> new RoleNotFoundException("Role not found: " + roleName));
    }
}
