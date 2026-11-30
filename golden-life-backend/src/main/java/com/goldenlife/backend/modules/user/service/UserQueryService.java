package com.goldenlife.backend.modules.user.service;

import com.goldenlife.backend.modules.user.dto.request.UserSearchFilterRequest;
import com.goldenlife.backend.modules.user.dto.response.AdminUserDetailResponse;
import com.goldenlife.backend.modules.user.dto.response.AdminUserSummaryResponse;
import com.goldenlife.backend.modules.user.dto.response.PagedResponse;
import org.springframework.data.domain.Pageable;

/**
 * Administrative query service for searching, filtering, and inspecting user accounts.
 */
public interface UserQueryService {

    PagedResponse<AdminUserSummaryResponse> searchUsers(UserSearchFilterRequest filter, Pageable pageable);

    AdminUserDetailResponse getAdminUserDetail(Long userId);
}
