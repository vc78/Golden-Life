package com.goldenlife.backend.modules.membership;

import com.goldenlife.backend.modules.membership.dto.request.MembershipPlanRequest;
import com.goldenlife.backend.modules.membership.enums.MembershipType;
import com.goldenlife.backend.modules.user.dto.CustomerRegistrationRequest;
import com.goldenlife.backend.modules.user.repository.UserRepository;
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

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class MembershipModuleIntegrationTest {

    @Autowired
    private WebApplicationContext context;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private JdbcTemplate jdbcTemplate;
    @Autowired
    private UserService userService;
    @Autowired
    private UserAuthIntegrationService authIntegrationService;
    @Autowired
    private UserRepository userRepository;

    private MockMvc mockMvc;
    private final List<Long> createdUserIds = new ArrayList<>();
    private final List<String> testMobiles = List.of("9055667788");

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
        List<Long> ids = new ArrayList<>(createdUserIds);
        for (String mobile : testMobiles) {
            userRepository.findByMobileNumber(mobile).ifPresent(u -> ids.add(u.getUserId()));
        }
        for (Long userId : ids.stream().distinct().toList()) {
            jdbcTemplate.update("DELETE FROM security_audit_logs WHERE user_id = ?", userId);
            jdbcTemplate.update("DELETE FROM user_activity_logs WHERE user_id = ?", userId);
            jdbcTemplate.update("DELETE FROM user_roles WHERE user_id = ?", userId);
            jdbcTemplate.update("DELETE FROM customer_profiles WHERE user_id = ?", userId);
            jdbcTemplate.update("DELETE FROM users WHERE user_id = ?", userId);
        }
        createdUserIds.clear();
    }

    @Test
    @DisplayName("Security: customers can browse active membership plans and are rejected from admin plan creation")
    void membershipSecurityEnforcement() throws Exception {
        var custReg = userService.registerCustomer(new CustomerRegistrationRequest(
                "Member Cust", "mem.cust@goldenlife.test", "9055667788", "MemPass@2026"
        ));
        createdUserIds.add(custReg.userId());
        authIntegrationService.markMobileVerified(custReg.userId());

        mockMvc.perform(get("/api/v1/memberships/plans")
                        .with(user("9055667788").roles("CUSTOMER")))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/admin/membership-plans")
                        .with(user("9055667788").roles("CUSTOMER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new MembershipPlanRequest(
                                "GL-UNAUTH", "Unauthorized", null, new BigDecimal("2000.00"),
                                "INR", null, MembershipType.ONE_TIME, false, true, (short) 1
                        ))))
                .andExpect(status().isForbidden());
    }
}
