package com.goldenlife.backend.modules.security.service.impl;

import com.goldenlife.backend.modules.security.authorization.ResourceOwnershipChecker;
import com.goldenlife.backend.modules.security.enums.ResourceDomain;
import com.goldenlife.backend.modules.security.exception.ResourceOwnershipViolationException;
import com.goldenlife.backend.modules.security.service.ResourceOwnershipService;
import com.goldenlife.backend.modules.security.service.SecurityAuditService;
import com.goldenlife.backend.modules.security.service.UserAuthorizationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
public class ResourceOwnershipServiceImpl implements ResourceOwnershipService {

    private final Map<ResourceDomain, ResourceOwnershipChecker> checkersByDomain = new EnumMap<>(ResourceDomain.class);
    private final UserAuthorizationService userAuthorizationService;
    private final SecurityAuditService auditService;

    public ResourceOwnershipServiceImpl(
            List<ResourceOwnershipChecker> checkers,
            UserAuthorizationService userAuthorizationService,
            SecurityAuditService auditService
    ) {
        for (ResourceOwnershipChecker checker : checkers) {
            checkersByDomain.put(checker.supportedDomain(), checker);
        }
        this.userAuthorizationService = userAuthorizationService;
        this.auditService = auditService;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isResourceOwner(Long userId, ResourceDomain domain, Long resourceId) {
        if (userId == null || domain == null || resourceId == null) {
            return false;
        }
        ResourceOwnershipChecker checker = checkersByDomain.get(domain);
        if (checker == null) {
            // Fail closed (default deny) when no ownership checker is registered for this domain
            return false;
        }
        return checker.isOwner(userId, resourceId);
    }

    @Override
    @Transactional(readOnly = true)
    public void assertResourceOwnerOrPrivilege(
            Long userId,
            ResourceDomain domain,
            Long resourceId,
            String overridePermission
    ) {
        if (isResourceOwner(userId, domain, resourceId)) {
            return;
        }
        if (overridePermission != null
                && !overridePermission.isBlank()
                && userAuthorizationService.hasPermission(userId, overridePermission)) {
            return;
        }
        auditService.recordAccessDenied(
                userId,
                domain != null ? domain.name() : "UNKNOWN",
                resourceId,
                "Resource ownership check failed"
        );
        throw new ResourceOwnershipViolationException("Access denied to the requested resource");
    }
}
