package com.goldenlife.backend.config;

import com.goldenlife.backend.modules.auth.token.JwtTokenService;
import com.goldenlife.backend.modules.user.entity.Role;
import com.goldenlife.backend.modules.user.entity.User;
import com.goldenlife.backend.modules.user.entity.UserRole;
import com.goldenlife.backend.modules.user.entity.UserStatus;
import com.goldenlife.backend.modules.user.repository.RoleRepository;
import com.goldenlife.backend.modules.user.repository.UserRepository;
import com.goldenlife.backend.modules.user.repository.UserRoleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.lessThan;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@Transactional
@TestPropertySource(properties = {
        "goldenlife.auth.jwt.secret=golden-life-security-matrix-test-secret-key-32-bytes!",
        "goldenlife.payment.razorpay.webhook-secret=test_webhook_secret_12345"
})
class Phase0SecurityMatrixTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private JwtTokenService jwtTokenService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private UserRoleRepository userRoleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private MockMvc mockMvc;
    private String customerToken;
    private String adminToken;

    @BeforeEach
    void setUp() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();

        Role customerRole = ensureRole("CUSTOMER");
        Role adminRole = ensureRole("SUPER_ADMIN");

        String suffix = UUID.randomUUID().toString().substring(0, 6);
        User customer = createUser("98" + System.nanoTime() % 100000000L, "cust-" + suffix + "@test.local", customerRole);
        User admin = createUser("99" + System.nanoTime() % 100000000L, "admin-" + suffix + "@test.local", adminRole);

        this.customerToken = jwtTokenService.generateAccessToken(
                customer.getUserId(),
                customer.getMobileNumber(),
                null,
                List.of("CUSTOMER"),
                List.of()
        );
        this.adminToken = jwtTokenService.generateAccessToken(
                admin.getUserId(),
                admin.getMobileNumber(),
                null,
                List.of("SUPER_ADMIN"),
                List.of("PRODUCT_VIEW", "ORDER_VIEW", "FINANCE_VIEW", "SERVICE_MANAGE",
                        "SUPPORT_VIEW", "INVENTORY_VIEW", "REPORT_VIEW", "USER_VIEW")
        );
    }

    private Role ensureRole(String roleName) {
        return roleRepository.findByRoleName(roleName).orElseGet(() -> {
            Role role = new Role();
            role.setRoleName(roleName);
            role.setActive(true);
            return roleRepository.save(role);
        });
    }

    private User createUser(String mobile, String email, Role role) {
        String normalizedMobile = mobile.length() > 10 ? mobile.substring(0, 10) : String.format("%-10s", mobile).replace(' ', '1');
        User user = new User();
        user.setFullName("Matrix User");
        user.setMobileNumber(normalizedMobile);
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode("StrongPass@123"));
        user.setAccountStatus(UserStatus.ACTIVE);
        user.setMobileVerified(true);
        user.setEmailVerified(true);
        user = userRepository.save(user);
        userRoleRepository.save(new UserRole(user, role));
        return user;
    }

    @Test
    @DisplayName("Anonymous access allowed on public catalog, plans, payment methods, and health")
    void anonymousPublicEndpointsSucceed() throws Exception {
        mockMvc.perform(get("/api/v1/catalog/products")).andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/catalog/categories")).andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/memberships/plans")).andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/payments/methods")).andExpect(status().isOk());
        mockMvc.perform(get("/actuator/health")).andExpect(status().isOk());
    }

    @Test
    @DisplayName("Anonymous access returns 401 on all protected routes")
    void anonymousProtectedEndpointsReturn401() throws Exception {
        List<String> protectedGets = List.of(
                "/api/v1/auth/me",
                "/api/v1/customers/me",
                "/api/v1/orders",
                "/api/v1/catalog/reviews/me",
                "/api/v1/catalog/admin/products",
                "/api/v1/admin/orders",
                "/api/v1/admin/payments",
                "/api/v1/admin/memberships",
                "/api/v1/admin/users",
                "/api/v1/support/admin/tickets",
                "/api/v1/support/agent/tickets",
                "/api/v1/inventory/warehouses",
                "/api/v1/analytics/executive-dashboard",
                "/api/v1/security/roles"
        );
        for (String path : protectedGets) {
            mockMvc.perform(get(path)).andExpect(status().isUnauthorized());
        }
    }

    @Test
    @DisplayName("Webhook rejects missing or invalid Razorpay signature with 401")
    void webhookRejectsInvalidSignature() throws Exception {
        mockMvc.perform(post("/api/v1/payments/webhooks/razorpay")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"event\":\"payment.captured\"}"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/v1/payments/webhooks/razorpay")
                        .header("X-Razorpay-Signature", "invalid-signature-hex")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"event\":\"payment.captured\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("CUSTOMER token receives 403 on all admin, agent, inventory, analytics, and security endpoints")
    void customerForbiddenOnPrivilegedEndpoints() throws Exception {
        List<String> privilegedGets = List.of(
                "/api/v1/catalog/admin/products",
                "/api/v1/admin/orders",
                "/api/v1/admin/payments",
                "/api/v1/admin/memberships",
                "/api/v1/admin/users",
                "/api/v1/support/admin/tickets",
                "/api/v1/support/agent/tickets",
                "/api/v1/inventory/warehouses",
                "/api/v1/analytics/executive-dashboard",
                "/api/v1/security/roles"
        );
        for (String path : privilegedGets) {
            mockMvc.perform(get(path).header(HttpHeaders.AUTHORIZATION, "Bearer " + customerToken))
                    .andExpect(status().isForbidden());
        }

        mockMvc.perform(post("/api/v1/security/users/1/roles/1")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"reason\":\"Self escalation\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("SUPER_ADMIN token succeeds on privileged endpoints")
    void adminSucceedsOnPrivilegedEndpoints() throws Exception {
        List<String> privilegedGets = List.of(
                "/api/v1/catalog/admin/products",
                "/api/v1/admin/orders",
                "/api/v1/admin/payments",
                "/api/v1/admin/memberships",
                "/api/v1/admin/users",
                "/api/v1/support/admin/tickets",
                "/api/v1/support/agent/tickets",
                "/api/v1/inventory/warehouses",
                "/api/v1/analytics/executive-dashboard",
                "/api/v1/security/roles"
        );
        for (String path : privilegedGets) {
            mockMvc.perform(get(path).header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                    .andExpect(status().is(lessThan(400)));
        }
    }
}
