package com.goldenlife.backend.modules.security.service;

import com.goldenlife.backend.modules.security.dto.request.RoleAssignmentRequest;
import com.goldenlife.backend.modules.security.dto.response.UserRoleResponse;
import org.springframework.security.core.Authentication;

public interface RoleAssignmentService {

    UserRoleResponse assignRoleToUser(
            Authentication actorAuth,
            Long targetUserId,
            Long roleId,
            RoleAssignmentRequest request
    );

    UserRoleResponse removeRoleFromUser(
            Authentication actorAuth,
            Long targetUserId,
            Long roleId,
            String reason
    );
}
