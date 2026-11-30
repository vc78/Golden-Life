package com.goldenlife.backend.modules.security.service;

import com.goldenlife.backend.modules.security.dto.request.PolicyStatusUpdateRequest;
import com.goldenlife.backend.modules.security.dto.response.AuthorizationDecisionResponse;
import com.goldenlife.backend.modules.security.dto.response.PagedSecurityResponse;
import com.goldenlife.backend.modules.security.dto.response.SecurityPolicyResponse;
import com.goldenlife.backend.modules.security.enums.PolicyCategory;
import com.goldenlife.backend.modules.security.enums.PolicyStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;

import java.util.List;

public interface SecurityPolicyService {

    PagedSecurityResponse<SecurityPolicyResponse> getPolicies(PolicyStatus status, PolicyCategory category, Pageable pageable);

    List<SecurityPolicyResponse> getActivePoliciesForUser(Long userId);

    SecurityPolicyResponse updatePolicyStatus(Authentication actorAuth, Long policyId, PolicyStatusUpdateRequest request);

    AuthorizationDecisionResponse evaluatePolicies(Long userId, PolicyCategory category);
}
