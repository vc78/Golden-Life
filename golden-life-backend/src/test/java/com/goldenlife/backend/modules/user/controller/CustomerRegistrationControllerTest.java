package com.goldenlife.backend.modules.user.controller;

import com.goldenlife.backend.common.exception.DuplicateResourceException;
import com.goldenlife.backend.common.exception.GlobalExceptionHandler;
import com.goldenlife.backend.modules.user.dto.CustomerRegistrationRequest;
import com.goldenlife.backend.modules.user.dto.CustomerRegistrationResponse;
import com.goldenlife.backend.modules.user.entity.UserStatus;
import com.goldenlife.backend.modules.user.exception.UserModuleExceptionHandler;
import com.goldenlife.backend.modules.user.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class CustomerRegistrationControllerTest {

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @Mock
    private UserService userService;

    @InjectMocks
    private CustomerRegistrationController customerRegistrationController;

    private CustomerRegistrationRequest validRequest;
    private CustomerRegistrationResponse mockResponse;

    @BeforeEach
    void setUp() {
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders
                .standaloneSetup(customerRegistrationController)
                .setControllerAdvice(new UserModuleExceptionHandler(), new GlobalExceptionHandler())
                .setValidator(validator)
                .build();

        objectMapper = new ObjectMapper();

        validRequest = new CustomerRegistrationRequest(
                "Venkat Chowdary",
                "venkat@example.com",
                "9876543210",
                "SecureP@ssw0rd!"
        );

        mockResponse = new CustomerRegistrationResponse(
                1L,
                "Venkat Chowdary",
                "venkat@example.com",
                "9876543210",
                UserStatus.PENDING_VERIFICATION,
                LocalDateTime.now()
        );
    }

    @Test
    @DisplayName("POST /api/v1/customers/register - Success 201 Created without passwordHash")
    void registerCustomer_Returns201() throws Exception {
        when(userService.registerCustomer(any(CustomerRegistrationRequest.class)))
                .thenReturn(mockResponse);

        mockMvc.perform(post("/api/v1/customers/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Customer registered successfully"))
                .andExpect(jsonPath("$.data.userId").value(1))
                .andExpect(jsonPath("$.data.fullName").value("Venkat Chowdary"))
                .andExpect(jsonPath("$.data.mobileNumber").value("9876543210"))
                .andExpect(jsonPath("$.data.accountStatus").value("PENDING_VERIFICATION"))
                .andExpect(jsonPath("$.data.passwordHash").doesNotExist())
                .andExpect(jsonPath("$.data.password").doesNotExist());
    }

    @Test
    @DisplayName("POST /api/v1/customers/register - Validation Failure 400 Bad Request")
    void registerCustomer_InvalidInput_Returns400() throws Exception {
        CustomerRegistrationRequest invalid = new CustomerRegistrationRequest(
                "",
                "not-an-email",
                "12345",
                "short"
        );

        mockMvc.perform(post("/api/v1/customers/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.validationErrors.fullName").exists())
                .andExpect(jsonPath("$.validationErrors.email").exists())
                .andExpect(jsonPath("$.validationErrors.mobileNumber").exists())
                .andExpect(jsonPath("$.validationErrors.password").exists());
    }

    @Test
    @DisplayName("POST /api/v1/customers/register - Duplicate Resource 409 Conflict")
    void registerCustomer_Duplicate_Returns409() throws Exception {
        when(userService.registerCustomer(any(CustomerRegistrationRequest.class)))
                .thenThrow(new DuplicateResourceException("Mobile number is already registered: 9876543210"));

        mockMvc.perform(post("/api/v1/customers/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value("Mobile number is already registered: 9876543210"));
    }
}
