package com.goldenlife.backend.modules;

import com.goldenlife.backend.integration.contract.compliance.ConsentVerificationContract;
import com.goldenlife.backend.integration.contract.finance.FinancePostingContract;
import com.goldenlife.backend.integration.contract.notification.NotificationPublishContract;
import com.goldenlife.backend.modules.compliance.dto.RecordConsentRequest;
import com.goldenlife.backend.modules.user.enums.ConsentType;
import com.goldenlife.backend.modules.compliance.service.ComplianceService;
import com.goldenlife.backend.modules.notification.service.NotificationService;
import com.goldenlife.backend.modules.user.entity.User;
import com.goldenlife.backend.modules.user.entity.UserStatus;
import com.goldenlife.backend.modules.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@Transactional
class NewModulesIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private FinancePostingContract financePostingContract;

    @Autowired
    private NotificationPublishContract notificationPublishContract;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private ComplianceService complianceService;

    @Autowired
    private ConsentVerificationContract consentVerificationContract;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private UserRepository userRepository;

    @Test
    void financePostingIdempotencyAndNotificationQueueAndComplianceWork() {
        String key = "test-fin-" + UUID.randomUUID();
        var first = financePostingContract.post(new FinancePostingContract.PostingRequest(
                key, "payment", "PAY-TEST-1", "Test capture", new BigDecimal("250.00"), new BigDecimal("250.00"), "INR"
        ));
        assertTrue(first.posted());
        assertFalse(first.duplicate());

        var duplicate = financePostingContract.post(new FinancePostingContract.PostingRequest(
                key, "payment", "PAY-TEST-1", "Test capture", new BigDecimal("250.00"), new BigDecimal("250.00"), "INR"
        ));
        assertTrue(duplicate.duplicate());
        assertEquals(first.transactionId(), duplicate.transactionId());

        User testUser = new User();
        testUser.setFullName("NewMod Test User");
        testUser.setEmail("newmod-" + UUID.randomUUID() + "@goldenlife.test");
        testUser.setMobileNumber("91" + (System.nanoTime() % 100000000L));
        testUser.setAccountStatus(UserStatus.ACTIVE);
        Long anyUserId = userRepository.save(testUser).getUserId();

        var notif = notificationPublishContract.publish(new NotificationPublishContract.NotificationRequest(
                "test-notif-" + UUID.randomUUID(), anyUserId, "IN_APP", "ORDER_CONFIRMED", "ORDER", "1"
        ));
        assertTrue(notif.queued());
        assertTrue(notificationService.processPendingQueue(10) >= 1);

        complianceService.recordConsent(
                anyUserId,
                new RecordConsentRequest(ConsentType.PRIVACY_POLICY, "v1.0", true),
                "127.0.0.1"
        );
        assertTrue(consentVerificationContract.hasValidConsent(
                new ConsentVerificationContract.ConsentRequest(anyUserId, "PRIVACY_POLICY")
        ));
    }

    @Test
    void newModuleEndpointsEnforceAuthorization() throws Exception {
        MockMvc mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();

        mockMvc.perform(get("/api/v1/admin/finance/accounts")
                        .with(user("cust@test.local").roles("CUSTOMER")))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/v1/admin/finance/accounts")
                        .with(user("admin@test.local").roles("SUPER_ADMIN")))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/admin/procurement/suppliers")
                        .with(user("admin@test.local").roles("SUPER_ADMIN")))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/delivery/partners")
                        .with(user("admin@test.local").roles("SUPER_ADMIN")))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/partners/eligible")
                        .with(user("admin@test.local").roles("SUPER_ADMIN")))
                .andExpect(status().isOk());
    }
}
