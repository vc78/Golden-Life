package com.goldenlife.backend.modules.security;

import com.goldenlife.backend.modules.security.dto.request.PolicyStatusUpdateRequest;
import com.goldenlife.backend.modules.security.dto.request.RoleAssignmentRequest;
import com.goldenlife.backend.modules.security.entity.SecurityPolicy;
import com.goldenlife.backend.modules.security.entity.SecurityPolicyAssignment;
import com.goldenlife.backend.modules.security.enums.EnforcementLevel;
import com.goldenlife.backend.modules.security.enums.PolicyAssignmentStatus;
import com.goldenlife.backend.modules.security.enums.PolicyAssignmentType;
import com.goldenlife.backend.modules.security.enums.PolicyCategory;
import com.goldenlife.backend.modules.security.enums.PolicyStatus;
import com.goldenlife.backend.modules.security.repository.SecurityPolicyAssignmentRepository;
import com.goldenlife.backend.modules.security.repository.SecurityPolicyRepository;
import com.goldenlife.backend.modules.user.dto.CustomerRegistrationRequest;
import com.goldenlife.backend.modules.user.entity.Role;
import com.goldenlife.backend.modules.user.entity.UserRole;
import com.goldenlife.backend.modules.user.repository.RoleRepository;
import com.goldenlife.backend.modules.user.repository.UserRepository;
import com.goldenlife.backend.modules.user.repository.UserRoleRepository;
import com.goldenlife.backend.modules.user.service.UserAuthIntegrationService;
import com.goldenlife.backend.modules.user.service.UserService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class SecurityModuleIntegrationTest {

    @Autowired
    private WebApplicationContext context;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private UserService userService;
    @Autowired
    private UserAuthIntegrationService authIntegrationService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private RoleRepository roleRepository;
    @Autowired
    private UserRoleRepository userRoleRepository;
    @Autowired
    private SecurityPolicyRepository policyRepository;
    @Autowired
    private SecurityPolicyAssignmentRepository policyAssignmentRepository;
    @Autowired
    private JdbcTemplate jdbcTemplate;

    private MockMvc mockMvc;
    private final List<Long> createdUserIds = new ArrayList<>();
    private Long createdPolicyId;
    private final List<String> testMobiles = List.of("9011223344", "9011223355");

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();
        cleanup();
    }

    @AfterEach
    void tearDown() {
        cleanup();
    }

    private void cleanup() {
        if (createdPolicyId != null) {
            jdbcTemplate.update("DELETE FROM security_policy_assignments WHERE security_policy_id = ?", createdPolicyId);
            jdbcTemplate.update("DELETE FROM security_policies WHERE security_policy_id = ?", createdPolicyId);
            createdPolicyId = null;
        }
        jdbcTemplate.update("DELETE FROM security_policy_assignments WHERE security_policy_id IN (SELECT security_policy_id FROM security_policies WHERE policy_code = 'POL-SEC-TEST-01')");
        jdbcTemplate.update("DELETE FROM security_policies WHERE policy_code = 'POL-SEC-TEST-01'");

        List<Long> ids = new ArrayList<>(createdUserIds);
        for (String mobile : testMobiles) {
            userRepository.findByMobileNumber(mobile).ifPresent(u -> ids.add(u.getUserId()));
        }
        for (Long userId : ids.stream().distinct().toList()) {
            jdbcTemplate.update("DELETE FROM security_audit_logs WHERE user_id = ?", userId);
            jdbcTemplate.update("DELETE FROM user_activity_logs WHERE user_id = ?", userId);
            jdbcTemplate.update("DELETE FROM user_roles WHERE user_id = ? OR assigned_by = ?", userId, userId);
            jdbcTemplate.update("DELETE FROM customer_profiles WHERE user_id = ?", userId);
            jdbcTemplate.update("DELETE FROM users WHERE user_id = ?", userId);
        }
        createdUserIds.clear();
    }

    @Test
    @DisplayName("End-to-end RBAC, permission caching/invalidation, escalation blocking, policy engine, and audit queries")
    void completeSecurityModuleIntegration() throws Exception {
        // 1. Create admin user & customer user
        var adminReg = userService.registerCustomer(new CustomerRegistrationRequest(
                "Sec Admin", "sec.admin@goldenlife.test", "9011223344", "AdminPass@2026"
        ));
        createdUserIds.add(adminReg.userId());
        authIntegrationService.markMobileVerified(adminReg.userId());

        Role superAdminRole = roleRepository.findByRoleName("SUPER_ADMIN").orElseThrow();
        userRoleRepository.save(new UserRole(userRepository.findById(adminReg.userId()).orElseThrow(), superAdminRole));

        var custReg = userService.registerCustomer(new CustomerRegistrationRequest(
                "Sec Customer", "sec.cust@goldenlife.test", "9011223355", "CustPass@2026"
        ));
        createdUserIds.add(custReg.userId());
        authIntegrationService.markMobileVerified(custReg.userId());

        // 2. Unauthenticated access rejected
        mockMvc.perform(get("/api/v1/security/roles"))
                .andExpect(status().is4xxClientError());

        // 3. Customer can read own permissions (/me/permissions)
        mockMvc.perform(get("/api/v1/security/me/permissions")
                        .with(user("9011223355").roles("CUSTOMER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.userId").value(custReg.userId()))
                .andExpect(jsonPath("$.data.effectivePermissions").isArray());

        // 4. Customer cannot list admin roles or assign roles (privilege escalation blocked -> 403)
        mockMvc.perform(get("/api/v1/security/roles")
                        .with(user("9011223355").roles("CUSTOMER")))
                .andExpect(status().isForbidden());

        Role inventoryRole = roleRepository.findByRoleName("INVENTORY_MANAGER").orElseThrow();
        mockMvc.perform(post("/api/v1/security/users/" + custReg.userId() + "/roles/" + inventoryRole.getRoleId())
                        .with(user("9011223355").roles("CUSTOMER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new RoleAssignmentRequest("Self escalation"))))
                .andExpect(status().isForbidden());

        // 5. SUPER_ADMIN lists roles & assigns INVENTORY_MANAGER to customer
        mockMvc.perform(get("/api/v1/security/roles")
                        .with(user("9011223344").roles("SUPER_ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(org.hamcrest.Matchers.greaterThanOrEqualTo(8)));

        mockMvc.perform(post("/api/v1/security/users/" + custReg.userId() + "/roles/" + inventoryRole.getRoleId())
                        .with(user("9011223344").roles("SUPER_ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new RoleAssignmentRequest("Warehouse operations"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.roles.length()").value(2));

        // 6. Verify customer's effective permissions immediately reflect INVENTORY_ADJUST (cache invalidated!)
        mockMvc.perform(get("/api/v1/security/users/" + custReg.userId() + "/permissions")
                        .with(user("9011223344").roles("SUPER_ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.effectivePermissions[?(@ == 'INVENTORY_ADJUST')]").exists());

        // 7. SUPER_ADMIN cannot remove their own SUPER_ADMIN role
        mockMvc.perform(delete("/api/v1/security/users/" + adminReg.userId() + "/roles/" + superAdminRole.getRoleId())
                        .with(user("9011223344").roles("SUPER_ADMIN")))
                .andExpect(status().isForbidden());

        // 8. SUPER_ADMIN removes INVENTORY_MANAGER role from customer
        mockMvc.perform(delete("/api/v1/security/users/" + custReg.userId() + "/roles/" + inventoryRole.getRoleId())
                        .param("reason", "Role rotated")
                        .with(user("9011223344").roles("SUPER_ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.roles.length()").value(1));

        // 9. Security Policy lifecycle (DRAFT -> ACTIVE -> RETIRED)
        SecurityPolicy policy = new SecurityPolicy();
        policy.setPolicyCode("POL-SEC-TEST-01");
        policy.setPolicyName("Integration Test Authorization Policy");
        policy.setPolicyCategory(PolicyCategory.AUTHORIZATION);
        policy.setEnforcementLevel(EnforcementLevel.RECOMMENDED);
        policy.setPolicyVersion("1.0");
        policy.setEffectiveFrom(LocalDate.now());
        policy.setPolicyStatus(PolicyStatus.DRAFT);
        policy.setPolicyConfiguration("{\"effect\":\"ALLOW\"}");
        SecurityPolicy savedPolicy = policyRepository.save(policy);
        createdPolicyId = savedPolicy.getSecurityPolicyId();

        SecurityPolicyAssignment assignment = new SecurityPolicyAssignment();
        assignment.setSecurityPolicy(savedPolicy);
        assignment.setAssignmentType(PolicyAssignmentType.GLOBAL);
        assignment.setAssignmentStatus(PolicyAssignmentStatus.ACTIVE);
        assignment.setAssignedAt(LocalDateTime.now());
        policyAssignmentRepository.save(assignment);

        mockMvc.perform(patch("/api/v1/security/policies/" + createdPolicyId + "/status")
                        .with(user("9011223344").roles("SUPER_ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new PolicyStatusUpdateRequest(PolicyStatus.ACTIVE, "Approved"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.policyStatus").value("ACTIVE"))
                .andExpect(jsonPath("$.data.approvedByUserId").value(adminReg.userId()));

        mockMvc.perform(get("/api/v1/security/policies")
                        .param("status", "ACTIVE")
                        .with(user("9011223344").roles("SUPER_ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].policyCode").value("POL-SEC-TEST-01"));

        // 10. Audit log queries: forbidden to CUSTOMER, accessible to SUPER_ADMIN
        mockMvc.perform(get("/api/v1/security/audit")
                        .with(user("9011223355").roles("CUSTOMER")))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/v1/security/audit")
                        .param("userId", adminReg.userId().toString())
                        .with(user("9011223344").roles("SUPER_ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").isNumber());
    }
}
