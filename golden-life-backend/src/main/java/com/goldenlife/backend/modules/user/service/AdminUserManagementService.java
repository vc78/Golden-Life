package com.goldenlife.backend.modules.user.service;

import com.goldenlife.backend.modules.user.dto.request.AdminCreateRequest;
import com.goldenlife.backend.modules.user.dto.request.AdminPasswordResetRequest;
import com.goldenlife.backend.modules.user.dto.response.AdminUserDetailResponse;

public interface AdminUserManagementService {

    AdminUserDetailResponse createAdminUser(Long actorUserId, AdminCreateRequest request);

    void resetUserPasswordByAdmin(Long actorUserId, Long targetUserId, AdminPasswordResetRequest request);
}
