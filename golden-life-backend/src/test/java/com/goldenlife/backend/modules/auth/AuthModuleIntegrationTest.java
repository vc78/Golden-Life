package com.goldenlife.backend.modules.auth;

import com.goldenlife.backend.modules.auth.dto.request.ForgotPasswordRequest;
import com.goldenlife.backend.modules.auth.dto.request.LoginRequest;
import com.goldenlife.backend.modules.auth.dto.request.LogoutRequest;
import com.goldenlife.backend.modules.auth.dto.request.PasswordChangeRequest;
import com.goldenlife.backend.modules.auth.dto.request.PasswordResetRequest;
import com.goldenlife.backend.modules.auth.dto.request.RefreshTokenRequest;
import com.goldenlife.backend.modules.auth.dto.request.VerifyEmailRequest;
import com.goldenlife.backend.modules.auth.dto.response.TokenResponse;
import com.goldenlife.backend.modules.auth.entity.UserSession;
import com.goldenlife.backend.modules.auth.enums.DeviceType;
import com.goldenlife.backend.modules.auth.enums.LoginSource;
import com.goldenlife.backend.modules.auth.repository.UserSessionRepository;
import com.goldenlife.backend.modules.auth.security.JwtAuthenticationFilter;
import com.goldenlife.backend.modules.auth.service.SessionService;
import com.goldenlife.backend.modules.auth.token.JwtTokenService;
import com.goldenlife.backend.modules.user.dto.CustomerRegistrationRequest;
import com.goldenlife.backend.modules.user.entity.User;
import com.goldenlife.backend.modules.user.entity.UserStatus;
import com.goldenlife.backend.modules.user.repository.UserRepository;
import com.goldenlife.backend.modules.user.service.UserAuthIntegrationService;
import com.goldenlife.backend.modules.user.service.UserService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@TestPropertySource(properties = {
        "goldenlife.auth.jwt.secret=golden-life-integration-test-secret-key-at-least-32-bytes!",
        "goldenlife.auth.lockout.max-failed-attempts=3",
        "goldenlife.auth.lockout.lockout-window-minutes=15"
})
class AuthModuleIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserAuthIntegrationService userAuthIntegrationService;

    @Autowired
    private UserSessionRepository sessionRepository;

    @Autowired
    private JwtTokenService jwtTokenService;

    @Autowired
    private SessionService sessionService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private MockMvc mockMvc;
    private final List<Long> createdUserIds = new ArrayList<>();
    private final List<String> testMobiles = List.of("9000112233", "9000112244", "9999999999");

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .addFilters(jwtAuthenticationFilter)
                .build();
        cleanupTestRecords();
    }

    @AfterEach
    void tearDown() {
        cleanupTestRecords();
    }

    private void cleanupTestRecords() {
        List<Long> ids = new ArrayList<>(createdUserIds);
        for (String mobile : testMobiles) {
            userRepository.findByMobileNumber(mobile).ifPresent(u -> ids.add(u.getUserId()));
        }
        for (String mobile : testMobiles) {
            jdbcTemplate.update("DELETE FROM user_otps WHERE mobile_number = ?", mobile);
        }
        jdbcTemplate.update("DELETE FROM user_login_history WHERE user_id IS NULL");
        for (Long userId : ids.stream().distinct().toList()) {
            jdbcTemplate.update("DELETE FROM security_audit_logs WHERE user_id = ?", userId);
            jdbcTemplate.update("DELETE FROM user_login_history WHERE user_id = ?", userId);
            jdbcTemplate.update("DELETE FROM user_sessions WHERE user_id = ?", userId);
            jdbcTemplate.update("DELETE FROM user_devices WHERE user_id = ?", userId);
            jdbcTemplate.update("DELETE FROM user_security_settings WHERE user_id = ?", userId);
            jdbcTemplate.update("DELETE FROM user_otps WHERE user_id = ?", userId);
            jdbcTemplate.update("DELETE FROM user_activity_logs WHERE user_id = ?", userId);
            jdbcTemplate.update("DELETE FROM user_roles WHERE user_id = ?", userId);
            jdbcTemplate.update("DELETE FROM customer_profiles WHERE user_id = ?", userId);
            jdbcTemplate.update("DELETE FROM users WHERE user_id = ?", userId);
        }
        createdUserIds.clear();
    }

    @Test
    @DisplayName("Full Auth lifecycle: login, JWT filter, refresh rotation, reuse detection, sessions, password change/reset, lockout")
    void completeAuthLifecycleIntegration() throws Exception {
        // 1. Register user via existing UserService
        var reg = userService.registerCustomer(new CustomerRegistrationRequest(
                "Kiran Kumar",
                "kiran.auth@goldenlife.test",
                "9000112233",
                "KiranPass@2026"
        ));
        createdUserIds.add(reg.userId());

        // 2. Pending verification account cannot log in -> 403 AccountNotActiveException
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest(
                                "9000112233", "KiranPass@2026", "Pixel 9", DeviceType.MOBILE, "Android", "Chrome", "dev-1", LoginSource.MOBILE_APP
                        ))))
                .andExpect(status().isForbidden());

        // 3. Complete mobile verification -> ACTIVE
        userAuthIntegrationService.markMobileVerified(reg.userId());

        // 4. Invalid password -> 401 generic error
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest(
                                "9000112233", "WrongPass!", null, null, null, null, null, null
                        ))))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid credentials"));

        // Unknown account -> same generic 401 error
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest(
                                "9999999999", "AnyPass!", null, null, null, null, null, null
                        ))))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid credentials"));

        // 5. Valid mobile login -> 200 OK with JWT & refresh token
        String mobileLoginJson = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest(
                                "9000112233", "KiranPass@2026", "Pixel 9", DeviceType.MOBILE, "Android", "Chrome", "dev-1", LoginSource.MOBILE_APP
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.user.userId").value(reg.userId()))
                .andExpect(jsonPath("$.data.user.passwordHash").doesNotExist())
                .andExpect(jsonPath("$.data.tokens.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.data.tokens.refreshToken").isNotEmpty())
                .andReturn().getResponse().getContentAsString();

        JsonNode loginTokens1 = objectMapper.readTree(mobileLoginJson).path("data").path("tokens");
        String accessToken1 = loginTokens1.path("accessToken").asString();
        String refreshToken1 = loginTokens1.path("refreshToken").asString();
        Long session1Id = loginTokens1.path("sessionId").asLong();

        // Verify stored session has SHA-256 hash, NOT plaintext refreshToken1
        UserSession storedSession1 = sessionRepository.findById(session1Id).orElseThrow();
        assertThat(storedSession1.getSessionTokenHash()).isNotEqualTo(refreshToken1);

        // 6. Access /api/v1/auth/me and /api/v1/auth/sessions using Bearer JWT
        mockMvc.perform(get("/api/v1/auth/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.mobileNumber").value("9000112233"))
                .andExpect(jsonPath("$.data.sessionId").value(session1Id))
                .andExpect(jsonPath("$.data.roles[0]").value("CUSTOMER"));

        mockMvc.perform(get("/api/v1/auth/sessions")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].sessionId").value(session1Id))
                .andExpect(jsonPath("$.data[0].currentSession").value(true));

        // 7. Refresh token rotation
        String refreshJson = mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new RefreshTokenRequest(refreshToken1))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.data.refreshToken").isNotEmpty())
                .andReturn().getResponse().getContentAsString();

        String accessToken2 = objectMapper.readTree(refreshJson).path("data").path("accessToken").asString();
        String refreshToken2 = objectMapper.readTree(refreshJson).path("data").path("refreshToken").asString();
        assertThat(refreshToken2).isNotEqualTo(refreshToken1);

        // 8. Replaying old refreshToken1 triggers RefreshTokenReuseException and revokes ALL sessions!
        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new RefreshTokenRequest(refreshToken1))))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Refresh token reuse detected; all active sessions have been revoked"));

        // Confirm session1 is now revoked in DB and accessToken2 is rejected
        mockMvc.perform(get("/api/v1/auth/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken2))
                .andExpect(status().isUnauthorized());

        // 9. Valid email login creates a new session
        String emailLoginJson = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest(
                                "KIRAN.AUTH@GOLDENLIFE.TEST", "KiranPass@2026", "Laptop", DeviceType.LAPTOP, "Windows", "Edge", "dev-2", LoginSource.WEBSITE
                        ))))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        String emailAccess = objectMapper.readTree(emailLoginJson).path("data").path("tokens").path("accessToken").asString();
        String emailRefresh = objectMapper.readTree(emailLoginJson).path("data").path("tokens").path("refreshToken").asString();

        // 10. Password change: wrong current password -> 401, valid change -> 200 & revokes session
        mockMvc.perform(post("/api/v1/auth/password/change")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + emailAccess)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new PasswordChangeRequest("WrongCurr", "NewPass@2026"))))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/v1/auth/password/change")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + emailAccess)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new PasswordChangeRequest("KiranPass@2026", "NewPass@2026"))))
                .andExpect(status().isOk());

        // Old refresh token is now revoked after password change
        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new RefreshTokenRequest(emailRefresh))))
                .andExpect(status().isUnauthorized());

        // 11. Email verification token flow
        String emailVerifyToken = jwtTokenService.generateEmailVerificationToken(reg.userId(), "9000112233", "kiran.auth@goldenlife.test");
        mockMvc.perform(post("/api/v1/auth/verify-email")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new VerifyEmailRequest(emailVerifyToken))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.emailVerified").value(true));

        // 12. Forgot password + reset password token validation
        mockMvc.perform(post("/api/v1/auth/password/forgot")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ForgotPasswordRequest("9000112233"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.maskedDestination").value("******2233"));

        mockMvc.perform(post("/api/v1/auth/password/reset")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new PasswordResetRequest("invalid.reset.token", "ResetPass@2026"))))
                .andExpect(status().isUnauthorized());

        // 13. Cross-user session isolation + logout
        var reg2 = userService.registerCustomer(new CustomerRegistrationRequest(
                "Other User", "other.auth@goldenlife.test", "9000112244", "OtherPass@2026"
        ));
        createdUserIds.add(reg2.userId());
        userAuthIntegrationService.markMobileVerified(reg2.userId());

        String login1Again = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest(
                                "9000112233", "NewPass@2026", null, null, null, null, null, null
                        ))))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String activeAccess1 = objectMapper.readTree(login1Again).path("data").path("tokens").path("accessToken").asString();
        Long activeSession1 = objectMapper.readTree(login1Again).path("data").path("tokens").path("sessionId").asLong();

        String login2Json = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest(
                                "9000112244", "OtherPass@2026", null, null, null, null, null, null
                        ))))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String activeAccess2 = objectMapper.readTree(login2Json).path("data").path("tokens").path("accessToken").asString();

        // User 2 cannot revoke User 1's session
        mockMvc.perform(delete("/api/v1/auth/sessions/" + activeSession1)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + activeAccess2))
                .andExpect(status().isForbidden());

        // User 1 logs out cleanly
        mockMvc.perform(post("/api/v1/auth/logout")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + activeAccess1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LogoutRequest(null))))
                .andExpect(status().isOk());

        // 14. Brute-force temporary lockout after 3 failed login attempts
        for (int i = 0; i < 3; i++) {
            mockMvc.perform(post("/api/v1/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(new LoginRequest(
                                    "9000112244", "WrongPass!", null, null, null, null, null, null
                            ))))
                    .andExpect(status().isUnauthorized());
        }
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest(
                                "9000112244", "OtherPass@2026", null, null, null, null, null, null
                        ))))
                .andExpect(status().isTooManyRequests());

        // 15. Blocked user cannot log in (test using reg.userId() blocked)
        User u1 = userRepository.findById(reg.userId()).orElseThrow();
        u1.setAccountStatus(UserStatus.BLOCKED);
        userRepository.save(u1);

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest(
                                "9000112233", "NewPass@2026", null, null, null, null, null, null
                        ))))
                .andExpect(status().isForbidden());

        // 16. Expired refresh token check
        TokenResponse tokensToExpire = sessionService.createSessionAndIssueTokens(
                userAuthIntegrationService.findByUserId(reg.userId()).orElseThrow(), null
        );
        UserSession toExpire = sessionRepository.findById(tokensToExpire.sessionId()).orElseThrow();
        toExpire.setExpiresAt(LocalDateTime.now().minusMinutes(5));
        sessionRepository.saveAndFlush(toExpire);

        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new RefreshTokenRequest(tokensToExpire.refreshToken()))))
                .andExpect(status().isUnauthorized());
    }
}
