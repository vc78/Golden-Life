package com.goldenlife.backend.modules.security.service.impl;

import com.goldenlife.backend.common.exception.ResourceNotFoundException;
import com.goldenlife.backend.modules.auth.enums.SecurityActionStatus;
import com.goldenlife.backend.modules.auth.enums.SecurityActionType;
import com.goldenlife.backend.modules.security.constants.SecurityConstants;
import com.goldenlife.backend.modules.security.dto.request.PolicyStatusUpdateRequest;
import com.goldenlife.backend.modules.security.dto.response.AuthorizationDecisionResponse;
import com.goldenlife.backend.modules.security.dto.response.PagedSecurityResponse;
import com.goldenlife.backend.modules.security.dto.response.SecurityPolicyResponse;
import com.goldenlife.backend.modules.security.entity.SecurityPolicy;
import com.goldenlife.backend.modules.security.entity.SecurityPolicyAssignment;
import com.goldenlife.backend.modules.security.enums.EnforcementLevel;
import com.goldenlife.backend.modules.security.enums.PolicyAssignmentStatus;
import com.goldenlife.backend.modules.security.enums.PolicyCategory;
import com.goldenlife.backend.modules.security.enums.PolicyStatus;
import com.goldenlife.backend.modules.security.exception.SecurityPolicyViolationException;
import com.goldenlife.backend.modules.security.exception.UnauthorizedRoleAssignmentException;
import com.goldenlife.backend.modules.security.mapper.SecurityMapper;
import com.goldenlife.backend.modules.security.repository.SecurityPolicyAssignmentRepository;
import com.goldenlife.backend.modules.security.repository.SecurityPolicyRepository;
import com.goldenlife.backend.modules.security.service.SecurityAuditService;
import com.goldenlife.backend.modules.security.service.SecurityContextUserResolver;
import com.goldenlife.backend.modules.security.service.SecurityPolicyService;
import com.goldenlife.backend.modules.security.service.UserAuthorizationService;
import com.goldenlife.backend.modules.user.entity.User;
import com.goldenlife.backend.modules.user.entity.UserRole;
import com.goldenlife.backend.modules.user.repository.UserRoleRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class SecurityPolicyServiceImpl implements SecurityPolicyService {

    private static final Map<PolicyStatus, Set<PolicyStatus>> ALLOWED_STATUS_TRANSITIONS = new EnumMap<>(PolicyStatus.class);

    static {
        ALLOWED_STATUS_TRANSITIONS.put(PolicyStatus.DRAFT, EnumSet.of(PolicyStatus.ACTIVE, PolicyStatus.RETIRED));
        ALLOWED_STATUS_TRANSITIONS.put(PolicyStatus.ACTIVE, EnumSet.of(PolicyStatus.INACTIVE, PolicyStatus.RETIRED));
        ALLOWED_STATUS_TRANSITIONS.put(PolicyStatus.INACTIVE, EnumSet.of(PolicyStatus.ACTIVE, PolicyStatus.RETIRED));
        ALLOWED_STATUS_TRANSITIONS.put(PolicyStatus.RETIRED, EnumSet.noneOf(PolicyStatus.class));
    }

    private final SecurityPolicyRepository policyRepository;
    private final SecurityPolicyAssignmentRepository assignmentRepository;
    private final UserRoleRepository userRoleRepository;
    private final SecurityContextUserResolver userResolver;
    private final UserAuthorizationService userAuthorizationService;
    private final SecurityAuditService auditService;
    private final SecurityMapper securityMapper;
    private final ObjectMapper objectMapper;

    public SecurityPolicyServiceImpl(
            SecurityPolicyRepository policyRepository,
            SecurityPolicyAssignmentRepository assignmentRepository,
            UserRoleRepository userRoleRepository,
            SecurityContextUserResolver userResolver,
            UserAuthorizationService userAuthorizationService,
            SecurityAuditService auditService,
            SecurityMapper securityMapper,
            ObjectMapper objectMapper
    ) {
        this.policyRepository = policyRepository;
        this.assignmentRepository = assignmentRepository;
        this.userRoleRepository = userRoleRepository;
        this.userResolver = userResolver;
        this.userAuthorizationService = userAuthorizationService;
        this.auditService = auditService;
        this.securityMapper = securityMapper;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public PagedSecurityResponse<SecurityPolicyResponse> getPolicies(
            PolicyStatus status,
            PolicyCategory category,
            Pageable pageable
    ) {
        Pageable bounded = normalizePageable(pageable);
        Page<SecurityPolicy> page;
        if (status != null && category != null) {
            page = policyRepository.findByPolicyStatusAndPolicyCategory(status, category, bounded);
        } else if (status != null) {
            page = policyRepository.findByPolicyStatus(status, bounded);
        } else if (category != null) {
            page = policyRepository.findByPolicyCategory(category, bounded);
        } else {
            page = policyRepository.findAll(bounded);
        }
        return securityMapper.toPagedResponse(page.map(securityMapper::toPolicyResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public List<SecurityPolicyResponse> getActivePoliciesForUser(Long userId) {
        LocalDate today = LocalDate.now();
        List<Long> roleIds = userRoleRepository.findActiveRolesByUserId(userId).stream()
                .map(ur -> ur.getRole().getRoleId())
                .toList();

        List<SecurityPolicyAssignment> assignments = roleIds.isEmpty()
                ? assignmentRepository.findActiveGlobalAssignments(PolicyAssignmentStatus.ACTIVE, today)
                : assignmentRepository.findApplicableActiveAssignments(userId, roleIds, today);

        return assignments.stream()
                .map(SecurityPolicyAssignment::getSecurityPolicy)
                .distinct()
                .map(securityMapper::toPolicyResponse)
                .toList();
    }

    @Override
    @Transactional
    public SecurityPolicyResponse updatePolicyStatus(
            Authentication actorAuth,
            Long policyId,
            PolicyStatusUpdateRequest request
    ) {
        User actor = userResolver.requireActiveAuthenticatedUser(actorAuth);
        if (!userAuthorizationService.hasRole(actor.getUserId(), SecurityConstants.ROLE_SUPER_ADMIN)) {
            auditService.recordAccessDenied(actor.getUserId(), "SECURITY_POLICY", policyId, "Unauthorized policy status update");
            throw new UnauthorizedRoleAssignmentException("Only SUPER_ADMIN may modify security policies");
        }

        SecurityPolicy policy = policyRepository.findById(policyId)
                .orElseThrow(() -> new ResourceNotFoundException("Security policy not found with id: " + policyId));

        PolicyStatus current = policy.getPolicyStatus();
        PolicyStatus target = request.targetStatus();
        Set<PolicyStatus> allowed = ALLOWED_STATUS_TRANSITIONS.getOrDefault(current, EnumSet.noneOf(PolicyStatus.class));
        if (!allowed.contains(target)) {
            throw new SecurityPolicyViolationException(
                    "Invalid policy status transition from " + current + " to " + target
            );
        }

        if (target == PolicyStatus.ACTIVE && policy.getEffectiveUntil() != null
                && policy.getEffectiveUntil().isBefore(LocalDate.now())) {
            throw new SecurityPolicyViolationException("Cannot activate an expired security policy");
        }

        policy.setPolicyStatus(target);
        if (target == PolicyStatus.ACTIVE) {
            policy.setApprovedBy(actor);
            policy.setApprovedAt(LocalDateTime.now());
        }

        SecurityPolicy saved = policyRepository.save(policy);
        auditService.recordEvent(
                actor.getUserId(),
                SecurityActionType.POLICY_UPDATED,
                "SECURITY_POLICY",
                policyId,
                "Policy " + saved.getPolicyCode() + " transitioned from " + current + " to " + target + ". Reason: " + request.reason(),
                SecurityActionStatus.SUCCESS
        );

        return securityMapper.toPolicyResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public AuthorizationDecisionResponse evaluatePolicies(Long userId, PolicyCategory category) {
        LocalDate today = LocalDate.now();
        List<Long> roleIds = userRoleRepository.findActiveRolesByUserId(userId).stream()
                .map(ur -> ur.getRole().getRoleId())
                .toList();

        List<SecurityPolicyAssignment> assignments = roleIds.isEmpty()
                ? assignmentRepository.findActiveGlobalAssignments(PolicyAssignmentStatus.ACTIVE, today)
                : assignmentRepository.findApplicableActiveAssignments(userId, roleIds, today);

        for (SecurityPolicyAssignment assignment : assignments) {
            SecurityPolicy policy = assignment.getSecurityPolicy();
            if (category != null && policy.getPolicyCategory() != category) {
                continue;
            }
            if (policy.getEnforcementLevel() == EnforcementLevel.MANDATORY && isPolicyRestrictingAccess(policy)) {
                return AuthorizationDecisionResponse.deny(
                        userId,
                        policy.getPolicyCode(),
                        "SECURITY_POLICY",
                        policy.getSecurityPolicyId().toString(),
                        "Denied by mandatory policy: " + policy.getPolicyName()
                );
            }
        }

        return AuthorizationDecisionResponse.allow(
                userId,
                category != null ? category.name() : "ALL",
                "SECURITY_POLICY",
                null,
                "No blocking mandatory security policies active"
        );
    }

    private boolean isPolicyRestrictingAccess(SecurityPolicy policy) {
        String configJson = policy.getPolicyConfiguration();
        if (configJson == null || configJson.isBlank()) {
            return false;
        }
        try {
            JsonNode node = objectMapper.readTree(configJson);
            return node.path("denyAll").asBoolean(false)
                    || "DENY".equalsIgnoreCase(node.path("effect").asString(""));
        } catch (JacksonException ex) {
            // Invalid policy configuration on a MANDATORY policy fails closed!
            return true;
        }
    }

    private Pageable normalizePageable(Pageable pageable) {
        if (pageable == null) {
            return PageRequest.of(0, 20, Sort.by(Sort.Direction.DESC, "createdAt"));
        }
        int page = Math.max(0, pageable.getPageNumber());
        int size = Math.min(Math.max(1, pageable.getPageSize()), SecurityConstants.MAX_PAGE_SIZE);
        Sort sort = pageable.getSort().isSorted() ? pageable.getSort() : Sort.by(Sort.Direction.DESC, "createdAt");
        return PageRequest.of(page, size, sort);
    }
}
