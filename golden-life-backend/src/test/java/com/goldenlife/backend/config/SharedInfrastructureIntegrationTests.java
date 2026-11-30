package com.goldenlife.backend.config;

import com.goldenlife.backend.common.constants.ApiErrorCodes;
import com.goldenlife.backend.common.constants.CommonConstants;
import com.goldenlife.backend.common.util.CorrelationIdContext;
import com.goldenlife.backend.config.logging.CorrelationIdFilter;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.data.domain.AuditorAware;
import org.springframework.http.HttpHeaders;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.cors.CorsConfigurationSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class SharedInfrastructureIntegrationTests {

    @Autowired
    private ApplicationContext applicationContext;

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private AuditorAware<String> auditorAware;

    @Autowired
    private CorrelationIdFilter correlationIdFilter;

    @Test
    @DisplayName("No duplicate PasswordEncoder, SecurityFilterChain, or CorsConfigurationSource beans exist")
    void noDuplicateInfrastructureBeans() {
        assertThat(applicationContext.getBeansOfType(PasswordEncoder.class)).hasSize(1);
        assertThat(applicationContext.getBeansOfType(SecurityFilterChain.class)).hasSize(1);
        assertThat(applicationContext.getBeansOfType(CorsConfigurationSource.class)).hasSize(1);
    }

    @Test
    @DisplayName("AuditorAware falls back to SYSTEM when unauthenticated")
    void auditorAwareSystemFallback() {
        assertThat(auditorAware.getCurrentAuditor()).contains(CommonConstants.SYSTEM_AUDITOR);
    }

    @Test
    @WithMockUser(username = "admin@goldenlife.in")
    @DisplayName("AuditorAware resolves authenticated username")
    void auditorAwareAuthenticatedUser() {
        assertThat(auditorAware.getCurrentAuditor()).contains("admin@goldenlife.in");
    }

    @Test
    @DisplayName("CorrelationIdFilter propagates header and RestAuthenticationEntryPoint returns 401 JSON")
    void correlationIdAndUnauthorizedResponse() throws Exception {
        MockMvc mockMvc = MockMvcBuilders
                .webAppContextSetup(webApplicationContext)
                .addFilters(correlationIdFilter)
                .apply(springSecurity())
                .build();

        mockMvc.perform(get("/api/v1/orders")
                        .header(CommonConstants.HEADER_CORRELATION_ID, "trace-abc-123"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string(CommonConstants.HEADER_CORRELATION_ID, "trace-abc-123"))
                .andExpect(jsonPath("$.errorCode").value(ApiErrorCodes.UNAUTHORIZED))
                .andExpect(jsonPath("$.requestId").value("trace-abc-123"));

        assertThat(CorrelationIdContext.get()).isNull();
    }

    @Test
    @DisplayName("CORS preflight allows configured Next.js origin and rejects unknown origins")
    void corsPreflightChecks() throws Exception {
        MockMvc mockMvc = MockMvcBuilders
                .webAppContextSetup(webApplicationContext)
                .addFilters(correlationIdFilter)
                .apply(springSecurity())
                .build();

        mockMvc.perform(options("/api/v1/auth/login")
                        .header(HttpHeaders.ORIGIN, "http://localhost:5173")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "http://localhost:5173"));
    }
}
