package com.goldenlife.backend.modules.user.service.impl;

import com.goldenlife.backend.modules.user.constants.UserConstants;
import com.goldenlife.backend.modules.user.entity.User;
import com.goldenlife.backend.modules.user.entity.UserActivityLog;
import com.goldenlife.backend.modules.user.entity.UserStatus;
import com.goldenlife.backend.modules.user.enums.ConsentType;
import com.goldenlife.backend.modules.user.repository.UserActivityLogRepository;
import com.goldenlife.backend.modules.user.service.UserAuditService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserAuditServiceImpl implements UserAuditService {

    private static final Logger log = LoggerFactory.getLogger(UserAuditServiceImpl.class);

    private final UserActivityLogRepository activityLogRepository;

    public UserAuditServiceImpl(UserActivityLogRepository activityLogRepository) {
        this.activityLogRepository = activityLogRepository;
    }

    @Override
    @Transactional
    public void recordEvent(
            User user,
            String activityType,
            String description,
            String entityType,
            String entityId
    ) {
        UserActivityLog entry = new UserActivityLog();
        entry.setUser(user);
        entry.setActivityType(activityType);
        entry.setActivityDescription(truncate(description, 500));
        entry.setEntityType(entityType);
        entry.setEntityId(entityId);
        activityLogRepository.save(entry);
        log.debug("Recorded user audit event {} for userId={} entity={}:{}",
                activityType,
                user != null ? user.getUserId() : null,
                entityType,
                entityId);
    }

    @Override
    @Transactional
    public void recordAccountStatusChange(
            User targetUser,
            User actorUser,
            UserStatus previousStatus,
            UserStatus newStatus,
            String reason
    ) {
        String actorInfo = actorUser != null ? "actorUserId=" + actorUser.getUserId() : "system";
        String description = String.format(
                "Status changed from %s to %s (%s). Reason: %s",
                previousStatus,
                newStatus,
                actorInfo,
                reason != null ? reason : "N/A"
        );
        recordEvent(
                targetUser,
                UserConstants.ACTIVITY_ACCOUNT_STATUS_CHANGED,
                description,
                "USER",
                targetUser != null && targetUser.getUserId() != null ? targetUser.getUserId().toString() : null
        );
    }

    @Override
    @Transactional
    public void recordConsentActivity(
            User user,
            String activityType,
            ConsentType consentType,
            String consentVersion
    ) {
        String description = String.format("Consent %s version %s", consentType, consentVersion);
        recordEvent(
                user,
                activityType,
                description,
                "USER_CONSENT",
                consentType + ":" + consentVersion
        );
    }

    private String truncate(String value, int maxLen) {
        if (value == null || value.length() <= maxLen) {
            return value;
        }
        return value.substring(0, maxLen);
    }
}
