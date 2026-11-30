package com.goldenlife.backend.modules.security.service.impl;

import com.goldenlife.backend.modules.security.constants.SecurityConstants;
import com.goldenlife.backend.modules.security.dto.response.PermissionResponse;
import com.goldenlife.backend.modules.security.dto.response.UserPermissionResponse;
import com.goldenlife.backend.modules.security.dto.response.UserRoleResponse;
import com.goldenlife.backend.modules.security.mapper.SecurityMapper;
import com.goldenlife.backend.modules.security.service.UserAuthorizationService;
import com.goldenlife.backend.modules.user.entity.Permission;
import com.goldenlife.backend.modules.user.entity.RolePermission;
import com.goldenlife.backend.modules.user.entity.User;
import com.goldenlife.backend.modules.user.entity.UserRole;
import com.goldenlife.backend.modules.user.entity.UserStatus;
import com.goldenlife.backend.modules.user.exception.UserNotFoundException;
import com.goldenlife.backend.modules.user.repository.RolePermissionRepository;
import com.goldenlife.backend.modules.user.repository.UserRepository;
import com.goldenlife.backend.modules.user.repository.UserRoleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class UserAuthorizationServiceImpl implements UserAuthorizationService {

    private final UserRepository userRepository;
    private final UserRoleRepository userRoleRepository;
    private final RolePermissionRepository rolePermissionRepository;
    private final SecurityMapper securityMapper;
    private final ConcurrentHashMap<Long, CachedAuthorization> authorizationCache = new ConcurrentHashMap<>();

    public UserAuthorizationServiceImpl(
            UserRepository userRepository,
            UserRoleRepository userRoleRepository,
            RolePermissionRepository rolePermissionRepository,
            SecurityMapper securityMapper
    ) {
        this.userRepository = userRepository;
        this.userRoleRepository = userRoleRepository;
        this.rolePermissionRepository = rolePermissionRepository;
        this.securityMapper = securityMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public UserRoleResponse getUserRoles(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new UserNotFoundException("User not found with id: " + userId);
        }
        List<UserRoleResponse.AssignedRoleDetail> roles = userRoleRepository.findActiveRolesByUserId(userId).stream()
                .map(securityMapper::toAssignedRoleDetail)
                .toList();
        return new UserRoleResponse(userId, roles);
    }

    @Override
    @Transactional(readOnly = true)
    public UserPermissionResponse getUserEffectivePermissions(Long userId) {
        CachedAuthorization cached = loadOrComputeAuthorization(userId);
        return new UserPermissionResponse(
                userId,
                cached.roles(),
                cached.permissions(),
                cached.permissionDetails()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public Set<String> getEffectiveRoleNames(Long userId) {
        return loadOrComputeAuthorization(userId).roles();
    }

    @Override
    @Transactional(readOnly = true)
    public Set<String> getEffectivePermissionNames(Long userId) {
        return loadOrComputeAuthorization(userId).permissions();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasRole(Long userId, String roleName) {
        if (roleName == null || roleName.isBlank()) {
            return false;
        }
        String normalized = roleName.trim().toUpperCase();
        if (normalized.startsWith("ROLE_")) {
            normalized = normalized.substring(5);
        }
        return getEffectiveRoleNames(userId).contains(normalized);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasPermission(Long userId, String permissionName) {
        if (permissionName == null || permissionName.isBlank()) {
            return false;
        }
        return getEffectivePermissionNames(userId).contains(permissionName.trim().toUpperCase());
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasAllPermissions(Long userId, Collection<String> permissionNames) {
        if (permissionNames == null || permissionNames.isEmpty()) {
            return false;
        }
        Set<String> effective = getEffectivePermissionNames(userId);
        return permissionNames.stream()
                .filter(p -> p != null && !p.isBlank())
                .map(p -> p.trim().toUpperCase())
                .allMatch(effective::contains);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasAnyPermission(Long userId, Collection<String> permissionNames) {
        if (permissionNames == null || permissionNames.isEmpty()) {
            return false;
        }
        Set<String> effective = getEffectivePermissionNames(userId);
        return permissionNames.stream()
                .filter(p -> p != null && !p.isBlank())
                .map(p -> p.trim().toUpperCase())
                .anyMatch(effective::contains);
    }

    @Override
    public void invalidateUserAuthorizationCache(Long userId) {
        if (userId != null) {
            authorizationCache.remove(userId);
        }
    }

    private CachedAuthorization loadOrComputeAuthorization(Long userId) {
        Instant now = Instant.now();
        CachedAuthorization existing = authorizationCache.get(userId);
        if (existing != null && existing.expiresAt().isAfter(now)) {
            return existing;
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));

        if (user.getAccountStatus() != UserStatus.ACTIVE) {
            return new CachedAuthorization(
                    Collections.emptySet(),
                    Collections.emptySet(),
                    List.of(),
                    now.plusSeconds(SecurityConstants.PERMISSION_CACHE_TTL_SECONDS)
            );
        }

        List<UserRole> activeUserRoles = userRoleRepository.findActiveRolesByUserId(userId);
        Set<String> roleNames = new LinkedHashSet<>();
        List<Long> roleIds = activeUserRoles.stream()
                .map(ur -> {
                    roleNames.add(ur.getRole().getRoleName());
                    return ur.getRole().getRoleId();
                })
                .toList();

        if (roleIds.isEmpty()) {
            CachedAuthorization empty = new CachedAuthorization(
                    Set.copyOf(roleNames),
                    Collections.emptySet(),
                    List.of(),
                    now.plusSeconds(SecurityConstants.PERMISSION_CACHE_TTL_SECONDS)
            );
            authorizationCache.put(userId, empty);
            return empty;
        }

        List<RolePermission> rolePermissions = rolePermissionRepository.findAllByRoleIdsWithPermission(roleIds);
        Set<String> permissionNames = new LinkedHashSet<>();
        Map<Long, PermissionResponse> detailMap = new LinkedHashMap<>();

        for (RolePermission rp : rolePermissions) {
            Permission permission = rp.getPermission();
            permissionNames.add(permission.getPermissionName());
            detailMap.putIfAbsent(permission.getPermissionId(), securityMapper.toPermissionResponse(permission));
        }

        CachedAuthorization computed = new CachedAuthorization(
                Set.copyOf(roleNames),
                Set.copyOf(permissionNames),
                List.copyOf(detailMap.values()),
                now.plusSeconds(SecurityConstants.PERMISSION_CACHE_TTL_SECONDS)
        );
        authorizationCache.put(userId, computed);
        return computed;
    }

    private record CachedAuthorization(
            Set<String> roles,
            Set<String> permissions,
            List<PermissionResponse> permissionDetails,
            Instant expiresAt
    ) {
    }
}
