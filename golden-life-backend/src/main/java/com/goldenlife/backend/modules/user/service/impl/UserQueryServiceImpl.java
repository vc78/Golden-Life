package com.goldenlife.backend.modules.user.service.impl;

import com.goldenlife.backend.modules.user.dto.request.UserSearchFilterRequest;
import com.goldenlife.backend.modules.user.dto.response.AdminUserDetailResponse;
import com.goldenlife.backend.modules.user.dto.response.AdminUserSummaryResponse;
import com.goldenlife.backend.modules.user.dto.response.PagedResponse;
import com.goldenlife.backend.modules.user.entity.CustomerProfile;
import com.goldenlife.backend.modules.user.entity.User;
import com.goldenlife.backend.modules.user.exception.UserNotFoundException;
import com.goldenlife.backend.modules.user.mapper.CustomerProfileMapper;
import com.goldenlife.backend.modules.user.mapper.UserMapper;
import com.goldenlife.backend.modules.user.repository.CustomerProfileRepository;
import com.goldenlife.backend.modules.user.repository.UserRepository;
import com.goldenlife.backend.modules.user.service.UserQueryService;
import com.goldenlife.backend.modules.user.service.UserRolePermissionService;
import com.goldenlife.backend.modules.user.specification.UserSpecifications;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class UserQueryServiceImpl implements UserQueryService {

    private static final int MAX_PAGE_SIZE = 100;

    private final UserRepository userRepository;
    private final CustomerProfileRepository customerProfileRepository;
    private final UserRolePermissionService rolePermissionService;
    private final UserMapper userMapper;
    private final CustomerProfileMapper profileMapper;

    public UserQueryServiceImpl(
            UserRepository userRepository,
            CustomerProfileRepository customerProfileRepository,
            UserRolePermissionService rolePermissionService,
            UserMapper userMapper,
            CustomerProfileMapper profileMapper
    ) {
        this.userRepository = userRepository;
        this.customerProfileRepository = customerProfileRepository;
        this.rolePermissionService = rolePermissionService;
        this.userMapper = userMapper;
        this.profileMapper = profileMapper;
    }

    @Override
    public PagedResponse<AdminUserSummaryResponse> searchUsers(UserSearchFilterRequest filter, Pageable pageable) {
        Pageable bounded = normalizePageable(pageable);
        Page<AdminUserSummaryResponse> page = userRepository
                .findAll(UserSpecifications.withFilter(filter), bounded)
                .map(userMapper::toAdminSummaryResponse);
        return userMapper.toPagedResponse(page);
    }

    @Override
    public AdminUserDetailResponse getAdminUserDetail(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));
        CustomerProfile profile = customerProfileRepository.findByUser_UserId(userId).orElse(null);
        List<String> roles = rolePermissionService.getRoleNames(userId);
        List<String> permissions = rolePermissionService.getPermissionNames(userId);
        return profileMapper.toAdminDetailResponse(user, profile, roles, permissions);
    }

    private Pageable normalizePageable(Pageable pageable) {
        if (pageable == null) {
            return PageRequest.of(0, 20, Sort.by(Sort.Direction.DESC, "createdAt"));
        }
        int pageNumber = Math.max(0, pageable.getPageNumber());
        int pageSize = Math.min(Math.max(1, pageable.getPageSize()), MAX_PAGE_SIZE);
        Sort sort = pageable.getSort().isSorted()
                ? pageable.getSort()
                : Sort.by(Sort.Direction.DESC, "createdAt");
        return PageRequest.of(pageNumber, pageSize, sort);
    }
}
