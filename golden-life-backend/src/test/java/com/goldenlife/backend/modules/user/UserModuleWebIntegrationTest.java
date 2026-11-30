package com.goldenlife.backend.modules.user;

import com.goldenlife.backend.modules.user.dto.CustomerRegistrationRequest;
import com.goldenlife.backend.modules.user.dto.request.AddressCreateRequest;
import com.goldenlife.backend.modules.user.dto.request.AdminUserStatusUpdateRequest;
import com.goldenlife.backend.modules.user.dto.request.ConsentRecordRequest;
import com.goldenlife.backend.modules.user.dto.request.ConsentWithdrawRequest;
import com.goldenlife.backend.modules.user.dto.request.CustomerProfileUpdateRequest;
import com.goldenlife.backend.modules.user.entity.User;
import com.goldenlife.backend.modules.user.entity.UserStatus;
import com.goldenlife.backend.modules.user.enums.AddressType;
import com.goldenlife.backend.modules.user.enums.ConsentSource;
import com.goldenlife.backend.modules.user.enums.ConsentType;
import com.goldenlife.backend.modules.user.enums.Gender;
import com.goldenlife.backend.modules.user.repository.UserRepository;
import com.goldenlife.backend.modules.user.service.UserAuthIntegrationService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class UserModuleWebIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private UserAuthIntegrationService authIntegrationService;

    @Test
    @DisplayName("Full transactional user lifecycle against MySQL with ownership, security, addresses, consents, and admin search")
    void fullUserModuleLifecycle() throws Exception {
        // 1. Register Customer A publicly
        CustomerRegistrationRequest regA = new CustomerRegistrationRequest(
                "Sita Ramaiah",
                "sita.it@goldenlife.test",
                "9123456780",
                "GoldenLife@2026"
        );

        String regResponseJson = mockMvc.perform(post("/api/v1/customers/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(regA)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.accountStatus").value("PENDING_VERIFICATION"))
                .andExpect(jsonPath("$.data.passwordHash").doesNotExist())
                .andReturn().getResponse().getContentAsString();

        Long userAId = objectMapper.readTree(regResponseJson).path("data").path("userId").asLong();

        // Verify password was BCrypt hashed in MySQL
        User savedA = userRepository.findById(userAId).orElseThrow();
        assertThat(savedA.getPasswordHash()).isNotEqualTo("GoldenLife@2026");
        assertThat(passwordEncoder.matches("GoldenLife@2026", savedA.getPasswordHash())).isTrue();

        // Verify mobile verification via auth integration service activates user
        authIntegrationService.markMobileVerified(userAId);

        // 2. Register Customer B
        CustomerRegistrationRequest regB = new CustomerRegistrationRequest(
                "Lakshmi Devi",
                "lakshmi.it@goldenlife.test",
                "9123456781",
                "GoldenLife@2026"
        );
        String regBJson = mockMvc.perform(post("/api/v1/customers/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(regB)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Long userBId = objectMapper.readTree(regBJson).path("data").path("userId").asLong();
        authIntegrationService.markMobileVerified(userBId);

        // 3. Unauthenticated access to /me must fail
        mockMvc.perform(get("/api/v1/customers/me"))
                .andExpect(status().is4xxClientError());

        // 4. Authenticated Customer A reads and updates profile
        mockMvc.perform(get("/api/v1/customers/me")
                        .with(user("9123456780").roles("CUSTOMER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.userId").value(userAId))
                .andExpect(jsonPath("$.data.mobileVerified").value(true))
                .andExpect(jsonPath("$.data.accountStatus").value("ACTIVE"));

        CustomerProfileUpdateRequest profileUpdate = new CustomerProfileUpdateRequest(
                "Sita R.", null, null, Gender.FEMALE, null, null, "Telugu", "Retailer"
        );
        mockMvc.perform(patch("/api/v1/customers/me")
                        .with(user("9123456780").roles("CUSTOMER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(profileUpdate)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.fullName").value("Sita R."))
                .andExpect(jsonPath("$.data.preferredLanguage").value("Telugu"));

        // 5. Read roles/permissions for Customer A
        mockMvc.perform(get("/api/v1/customers/me/roles")
                        .with(user("9123456780").roles("CUSTOMER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.roles[0].roleName").value("CUSTOMER"));

        // 6. Address management & single default invariant
        AddressCreateRequest addr1 = new AddressCreateRequest(
                AddressType.HOME, "Sita", "9123456780", "Plot 10", null, null,
                "Hyderabad", "Hyderabad", "Telangana", "India", "500081", false
        );
        String addr1Json = mockMvc.perform(post("/api/v1/customers/me/addresses")
                        .with(user("9123456780").roles("CUSTOMER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(addr1)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.defaultAddress").value(true))
                .andReturn().getResponse().getContentAsString();
        Long addr1Id = objectMapper.readTree(addr1Json).path("data").path("addressId").asLong();

        AddressCreateRequest addr2 = new AddressCreateRequest(
                AddressType.OFFICE, "Sita Office", "9123456780", "Shop 4", null, null,
                "Guntur", "Guntur", "Andhra Pradesh", "India", "522001", true
        );
        String addr2Json = mockMvc.perform(post("/api/v1/customers/me/addresses")
                        .with(user("9123456780").roles("CUSTOMER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(addr2)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.defaultAddress").value(true))
                .andReturn().getResponse().getContentAsString();
        Long addr2Id = objectMapper.readTree(addr2Json).path("data").path("addressId").asLong();

        // Confirm addr1 is no longer default
        mockMvc.perform(get("/api/v1/customers/me/addresses/" + addr1Id)
                        .with(user("9123456780").roles("CUSTOMER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.defaultAddress").value(false));

        // 7. Cross-customer ownership protection (Customer B cannot read Customer A's profile or address)
        mockMvc.perform(get("/api/v1/customers/" + userAId)
                        .with(user("9123456781").roles("CUSTOMER")))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/v1/customers/me/addresses/" + addr2Id)
                        .with(user("9123456781").roles("CUSTOMER")))
                .andExpect(status().isForbidden());

        // 8. Consent record, withdraw, and immutable history
        ConsentRecordRequest consentReq = new ConsentRecordRequest(
                ConsentType.TERMS_AND_CONDITIONS, "v1.0", true, ConsentSource.WEBSITE, "Accepted T&C"
        );
        mockMvc.perform(post("/api/v1/customers/me/consents")
                        .with(user("9123456780").roles("CUSTOMER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(consentReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.accepted").value(true));

        ConsentWithdrawRequest withdrawReq = new ConsentWithdrawRequest(
                ConsentType.TERMS_AND_CONDITIONS, "v1.0", "User opted out", ConsentSource.WEBSITE
        );
        mockMvc.perform(post("/api/v1/customers/me/consents/withdraw")
                        .with(user("9123456780").roles("CUSTOMER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(withdrawReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.accepted").value(false));

        String historyJson = mockMvc.perform(get("/api/v1/customers/me/consents/history")
                        .with(user("9123456780").roles("CUSTOMER")))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        JsonNode historyNodes = objectMapper.readTree(historyJson).path("data");
        assertThat(historyNodes.size()).isEqualTo(2);

        // 9. Admin authorization, paginated search, and status update
        mockMvc.perform(get("/api/v1/admin/users")
                        .with(user("9123456780").roles("CUSTOMER")))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/v1/admin/users")
                        .param("keyword", "9123456780")
                        .param("accountStatus", "ACTIVE")
                        .with(user("9123456780").roles("SUPER_ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.content[0].mobileNumber").value("9123456780"));

        mockMvc.perform(patch("/api/v1/admin/users/" + userBId + "/status")
                        .with(user("9123456780").roles("SUPER_ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new AdminUserStatusUpdateRequest(UserStatus.BLOCKED, "Policy test")
                        )))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.accountStatus").value("BLOCKED"));
    }
}
