package com.goldenlife.backend.modules.security.dto.response;

import com.goldenlife.backend.modules.security.enums.EnforcementLevel;
import com.goldenlife.backend.modules.security.enums.PolicyCategory;
import com.goldenlife.backend.modules.security.enums.PolicyStatus;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record SecurityPolicyResponse(
        Long securityPolicyId,
        String policyCode,
        String policyName,
        PolicyCategory policyCategory,
        String policyDescription,
        EnforcementLevel enforcementLevel,
        String policyVersion,
        LocalDate effectiveFrom,
        LocalDate effectiveUntil,
        PolicyStatus policyStatus,
        Long approvedByUserId,
        LocalDateTime approvedAt,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
