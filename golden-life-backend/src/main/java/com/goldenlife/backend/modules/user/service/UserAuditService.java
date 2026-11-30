package com.goldenlife.backend.modules.user.service;

import com.goldenlife.backend.modules.user.entity.User;
import com.goldenlife.backend.modules.user.entity.UserStatus;
import com.goldenlife.backend.modules.user.enums.ConsentType;

/**
 * Audit service responsible for recording user module activity events without logging secrets.
 */
public interface UserAuditService {

    void recordEvent(
            User user,
            String activityType,
            String description,
            String entityType,
            String entityId
    );

    void recordAccountStatusChange(
            User targetUser,
            User actorUser,
            UserStatus previousStatus,
            UserStatus newStatus,
            String reason
    );

    void recordConsentActivity(
            User user,
            String activityType,
            ConsentType consentType,
            String consentVersion
    );
}
