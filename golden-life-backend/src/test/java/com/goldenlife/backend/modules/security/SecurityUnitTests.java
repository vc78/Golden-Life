package com.goldenlife.backend.modules.security;

import com.goldenlife.backend.modules.security.authorization.CustomerAddressOwnershipChecker;
import com.goldenlife.backend.modules.security.authorization.CustomerProfileOwnershipChecker;
import com.goldenlife.backend.modules.security.authorization.UserAccountOwnershipChecker;
import com.goldenlife.backend.modules.security.dto.request.PolicyStatusUpdateRequest;
import com.goldenlife.backend.modules.security.dto.response.AuthorizationDecisionResponse;
import com.goldenlife.backend.modules.security.entity.SecurityPolicy;
import com.goldenlife.backend.modules.security.entity.SecurityPolicyAssignment;
import com.goldenlife.backend.modules.security.enums.EnforcementLevel;
import com.goldenlife.backend.modules.security.enums.PolicyAssignmentStatus;
import com.goldenlife.backend.modules.security.enums.PolicyAssignmentType;
import com.goldenlife.backend.modules.security.enums.PolicyCategory;
import com.goldenlife.backend.modules.security.enums.PolicyStatus;
import com.goldenlife.backend.modules.security.enums.ResourceDomain;
import com.goldenlife.backend.modules.security.evaluator.GoldenLifePermissionEvaluator;
import com.goldenlife.backend.modules.security.exception.ResourceOwnershipViolationException;
import com.goldenlife.backend.modules.security.exception.SecurityPolicyViolationException;
import com.goldenlife.backend.modules.security.mapper.SecurityMapper;
import com.goldenlife.backend.modules.security.repository.SecurityPolicyAssignmentRepository;
import com.goldenlife.backend.modules.security.repository.SecurityPolicyRepository;
import com.goldenlife.backend.modules.security.service.AuthorizationEvaluationService;
import com.goldenlife.backend.modules.security.service.SecurityAuditService;
import com.goldenlife.backend.modules.security.service.SecurityContextUserResolver;
import com.goldenlife.backend.modules.security.service.UserAuthorizationService;
import com.goldenlife.backend.modules.security.service.impl.ResourceOwnershipServiceImpl;
import com.goldenlife.backend.modules.security.service.impl.SecurityPolicyServiceImpl;
import com.goldenlife.backend.modules.security.service.impl.UserAuthorizationServiceImpl;
import com.goldenlife.backend.modules.user.entity.CustomerAddress;
import com.goldenlife.backend.modules.user.entity.CustomerProfile;
import com.goldenlife.backend.modules.user.entity.Permission;
import com.goldenlife.backend.modules.user.entity.Role;
import com.goldenlife.backend.modules.user.entity.RolePermission;
import com.goldenlife.backend.modules.user.entity.User;
import com.goldenlife.backend.modules.user.entity.UserRole;
import com.goldenlife.backend.modules.user.entity.UserStatus;
import com.goldenlife.backend.modules.user.repository.CustomerAddressRepository;
import com.goldenlife.backend.modules.user.repository.CustomerProfileRepository;
import com.goldenlife.backend.modules.user.repository.RolePermissionRepository;
import com.goldenlife.backend.modules.user.repository.UserRepository;
import com.goldenlife.backend.modules.user.repository.UserRoleRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.test.util.ReflectionTestUtils;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SecurityUnitTests {

    @Mock
    private UserRepository userRepository;
    @Mock
    private UserRoleRepository userRoleRepository;
    @Mock
    private RolePermissionRepository rolePermissionRepository;
    @Mock
    private CustomerProfileRepository customerProfileRepository;
    @Mock
    private CustomerAddressRepository addressRepository;
    @Mock
    private SecurityAuditService auditService;
    @Mock
    private SecurityPolicyRepository policyRepository;
    @Mock
    private SecurityPolicyAssignmentRepository assignmentRepository;
    @Mock
    private SecurityContextUserResolver userResolver;
    @Mock
    private UserAuthorizationService mockAuthzService;
    @Mock
    private AuthorizationEvaluationService mockEvaluationService;

    @Test
    @DisplayName("Aggregates permissions across multiple roles and invalidates cache on role change")
    void multipleRoleAggregationAndCacheInvalidation() {
        User user = new User();
        ReflectionTestUtils.setField(user, "userId", 10L);
        user.setAccountStatus(UserStatus.ACTIVE);

        Role r1 = new Role(1L, "CUSTOMER");
        Role r2 = new Role(4L, "INVENTORY_MANAGER");

        Permission p1 = new Permission();
        ReflectionTestUtils.setField(p1, "permissionId", 5L);
        p1.setPermissionName("PRODUCT_VIEW");
        p1.setModuleName("PRODUCT");

        Permission p2 = new Permission();
        ReflectionTestUtils.setField(p2, "permissionId", 12L);
        p2.setPermissionName("INVENTORY_VIEW");
        p2.setModuleName("INVENTORY");

        RolePermission rp1 = new RolePermission();
        rp1.setRole(r1);
        rp1.setPermission(p1);

        RolePermission rp2 = new RolePermission();
        rp2.setRole(r2);
        rp2.setPermission(p2);

        RolePermission rp3 = new RolePermission();
        rp3.setRole(r2);
        rp3.setPermission(p1); // overlap

        when(userRepository.findById(10L)).thenReturn(Optional.of(user));
        when(userRoleRepository.findActiveRolesByUserId(10L))
                .thenReturn(List.of(new UserRole(user, r1)))
                .thenReturn(List.of(new UserRole(user, r1), new UserRole(user, r2)));
        when(rolePermissionRepository.findAllByRoleIdsWithPermission(List.of(1L)))
                .thenReturn(List.of(rp1));
        when(rolePermissionRepository.findAllByRoleIdsWithPermission(List.of(1L, 4L)))
                .thenReturn(List.of(rp1, rp2, rp3));

        UserAuthorizationServiceImpl service = new UserAuthorizationServiceImpl(
                userRepository, userRoleRepository, rolePermissionRepository, new SecurityMapper()
        );

        assertThat(service.hasPermission(10L, "PRODUCT_VIEW")).isTrue();
        assertThat(service.hasPermission(10L, "INVENTORY_VIEW")).isFalse();

        // Cached before invalidation
        assertThat(service.hasPermission(10L, "INVENTORY_VIEW")).isFalse();

        // After invalidation, loads newly assigned INVENTORY_MANAGER role permissions
        service.invalidateUserAuthorizationCache(10L);
        assertThat(service.hasAllPermissions(10L, List.of("PRODUCT_VIEW", "INVENTORY_VIEW"))).isTrue();
        assertThat(service.hasPermission(10L, "FINANCE_MANAGE")).isFalse();
    }

    @Test
    @DisplayName("ResourceOwnershipService verifies ownership and fails closed on unregistered domains")
    void ownershipCheckAndFailClosed() {
        User u1 = new User();
        ReflectionTestUtils.setField(u1, "userId", 1L);
        User u2 = new User();
        ReflectionTestUtils.setField(u2, "userId", 2L);

        CustomerProfile p1 = new CustomerProfile(u1);
        ReflectionTestUtils.setField(p1, "customerId", 100L);
        CustomerAddress a1 = new CustomerAddress();
        ReflectionTestUtils.setField(a1, "addressId", 500L);
        a1.setCustomerProfile(p1);

        when(userRepository.existsById(1L)).thenReturn(true);
        when(customerProfileRepository.findById(100L)).thenReturn(Optional.of(p1));
        when(addressRepository.findById(500L)).thenReturn(Optional.of(a1));

        ResourceOwnershipServiceImpl ownershipService = new ResourceOwnershipServiceImpl(
                List.of(
                        new UserAccountOwnershipChecker(userRepository),
                        new CustomerProfileOwnershipChecker(customerProfileRepository),
                        new CustomerAddressOwnershipChecker(addressRepository)
                ),
                mockAuthzService,
                auditService
        );

        assertThat(ownershipService.isResourceOwner(1L, ResourceDomain.USER, 1L)).isTrue();
        assertThat(ownershipService.isResourceOwner(2L, ResourceDomain.USER, 1L)).isFalse();
        assertThat(ownershipService.isResourceOwner(1L, ResourceDomain.CUSTOMER_PROFILE, 100L)).isTrue();
        assertThat(ownershipService.isResourceOwner(1L, ResourceDomain.CUSTOMER_ADDRESS, 500L)).isTrue();
        assertThat(ownershipService.isResourceOwner(2L, ResourceDomain.CUSTOMER_ADDRESS, 500L)).isFalse();
        assertThat(ownershipService.isResourceOwner(1L, ResourceDomain.ORDER, 99L)).isFalse(); // unregistered domain

        assertThatThrownBy(() -> ownershipService.assertResourceOwnerOrPrivilege(2L, ResourceDomain.CUSTOMER_ADDRESS, 500L, null))
                .isInstanceOf(ResourceOwnershipViolationException.class);
        verify(auditService).recordAccessDenied(eq(2L), eq("CUSTOMER_ADDRESS"), eq(500L), anyString());
    }

    @Test
    @DisplayName("SecurityPolicyService denies mandatory DENY/invalid policies and blocks invalid status transitions")
    void policyEvaluationAndInvalidTransitions() {
        SecurityPolicy denyPolicy = new SecurityPolicy();
        ReflectionTestUtils.setField(denyPolicy, "securityPolicyId", 7L);
        denyPolicy.setPolicyCode("POL-DENY-TEST");
        denyPolicy.setPolicyName("Emergency Lockdown");
        denyPolicy.setPolicyCategory(PolicyCategory.ACCESS_CONTROL);
        denyPolicy.setEnforcementLevel(EnforcementLevel.MANDATORY);
        denyPolicy.setPolicyStatus(PolicyStatus.ACTIVE);
        denyPolicy.setEffectiveFrom(LocalDate.now().minusDays(1));
        denyPolicy.setPolicyConfiguration("{\"effect\":\"DENY\"}");

        SecurityPolicyAssignment assignment = new SecurityPolicyAssignment();
        assignment.setAssignmentType(PolicyAssignmentType.GLOBAL);
        assignment.setAssignmentStatus(PolicyAssignmentStatus.ACTIVE);
        assignment.setSecurityPolicy(denyPolicy);

        when(userRoleRepository.findActiveRolesByUserId(5L)).thenReturn(List.of());
        when(assignmentRepository.findActiveGlobalAssignments(eq(PolicyAssignmentStatus.ACTIVE), any()))
                .thenReturn(List.of(assignment));

        SecurityPolicyServiceImpl policyService = new SecurityPolicyServiceImpl(
                policyRepository,
                assignmentRepository,
                userRoleRepository,
                userResolver,
                mockAuthzService,
                auditService,
                new SecurityMapper(),
                new ObjectMapper()
        );

        AuthorizationDecisionResponse decision = policyService.evaluatePolicies(5L, PolicyCategory.ACCESS_CONTROL);
        assertThat(decision.allowed()).isFalse();
        assertThat(decision.requiredAuthority()).isEqualTo("POL-DENY-TEST");

        // Invalid policy JSON on MANDATORY policy fails closed
        denyPolicy.setPolicyConfiguration("{invalid-json");
        assertThat(policyService.evaluatePolicies(5L, PolicyCategory.ACCESS_CONTROL).allowed()).isFalse();

        // Retired policy cannot transition back to ACTIVE
        User admin = new User();
        ReflectionTestUtils.setField(admin, "userId", 1L);
        SecurityPolicy retired = new SecurityPolicy();
        ReflectionTestUtils.setField(retired, "securityPolicyId", 9L);
        retired.setPolicyStatus(PolicyStatus.RETIRED);

        when(userResolver.requireActiveAuthenticatedUser(any())).thenReturn(admin);
        when(mockAuthzService.hasRole(1L, "SUPER_ADMIN")).thenReturn(true);
        when(policyRepository.findById(9L)).thenReturn(Optional.of(retired));

        Authentication auth = new TestingAuthenticationToken("admin", "pw");
        assertThatThrownBy(() -> policyService.updatePolicyStatus(
                auth, 9L, new PolicyStatusUpdateRequest(PolicyStatus.ACTIVE, "Reactivate")
        )).isInstanceOf(SecurityPolicyViolationException.class);
    }

    @Test
    @DisplayName("GoldenLifePermissionEvaluator handles invalid target types and delegates valid checks")
    void permissionEvaluatorValidation() {
        GoldenLifePermissionEvaluator evaluator = new GoldenLifePermissionEvaluator(mockEvaluationService);
        Authentication auth = new TestingAuthenticationToken("9876543210", "pw");

        assertThat(evaluator.hasPermission(auth, 1L, "UNKNOWN_DOMAIN", "ORDER_VIEW")).isFalse();
        assertThat(evaluator.hasPermission(auth, "non-numeric", "CUSTOMER_ADDRESS", "USER_VIEW")).isFalse();

        when(mockEvaluationService.evaluateResourceAccess(auth, ResourceDomain.CUSTOMER_ADDRESS, 12L, "USER_VIEW"))
                .thenReturn(AuthorizationDecisionResponse.allow(1L, "USER_VIEW", "CUSTOMER_ADDRESS", "12", "OK"));

        assertThat(evaluator.hasPermission(auth, 12L, "CUSTOMER_ADDRESS", "USER_VIEW")).isTrue();
    }
}
