package com.goldenlife.backend.modules.user.service;

import com.goldenlife.backend.modules.user.dto.request.AdminUserStatusUpdateRequest;
import com.goldenlife.backend.modules.user.dto.response.UserStatusResponse;

/**
 * Service contract for account status transitions, self-deactivation, and admin controls.
 */
public interface UserAccountService {

    UserStatusResponse getAccountStatus(Long userId);

    UserStatusResponse activateAfterVerification(Long userId);

    UserStatusResponse deactivateCustomerAccount(Long userId, String reason);

    UserStatusResponse updateAccountStatusByAdmin(Long actorUserId, Long targetUserId, AdminUserStatusUpdateRequest request);
}
