package com.goldenlife.backend.common;

import com.goldenlife.backend.common.constants.ApiErrorCodes;
import com.goldenlife.backend.common.constants.CommonConstants;
import com.goldenlife.backend.common.exception.BusinessRuleException;
import com.goldenlife.backend.common.exception.DuplicateResourceException;
import com.goldenlife.backend.common.exception.GlobalExceptionHandler;
import com.goldenlife.backend.common.exception.InvalidRequestException;
import com.goldenlife.backend.common.exception.ResourceNotFoundException;
import com.goldenlife.backend.common.pagination.PaginationUtils;
import com.goldenlife.backend.common.response.ApiErrorResponse;
import com.goldenlife.backend.common.response.ApiResponse;
import com.goldenlife.backend.common.response.PagedResponse;
import com.goldenlife.backend.common.util.CorrelationIdContext;
import com.goldenlife.backend.common.util.MaskingUtils;
import com.goldenlife.backend.common.validation.ValidationUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class CommonInfrastructureUnitTests {

    @AfterEach
    void cleanupMdc() {
        CorrelationIdContext.clear();
    }

    @Test
    @DisplayName("ApiResponse populates success, data, timestamp, and correlation requestId")
    void apiResponseSuccessAndCorrelationId() {
        CorrelationIdContext.set("corr-123");
        ApiResponse<String> created = ApiResponse.created("Created item", "payload");
        ApiResponse<Void> empty = ApiResponse.empty("Deleted");

        assertThat(created.success()).isTrue();
        assertThat(created.message()).isEqualTo("Created item");
        assertThat(created.data()).isEqualTo("payload");
        assertThat(created.requestId()).isEqualTo("corr-123");
        assertThat(created.timestamp()).isNotNull();

        assertThat(empty.success()).isTrue();
        assertThat(empty.data()).isNull();
        assertThat(empty.requestId()).isEqualTo("corr-123");
    }

    @Test
    @DisplayName("ApiErrorResponse supports both legacy and errorCode factories")
    void apiErrorResponseFactories() {
        CorrelationIdContext.set("req-456");
        ApiErrorResponse legacy = ApiErrorResponse.of(400, "Bad Request", "Invalid input", "/api/v1/test");
        ApiErrorResponse coded = ApiErrorResponse.of(404, ApiErrorCodes.RESOURCE_NOT_FOUND, "Not Found", "Missing", "/api/v1/test");

        assertThat(legacy.success()).isFalse();
        assertThat(legacy.errorCode()).isNull();
        assertThat(legacy.requestId()).isEqualTo("req-456");

        assertThat(coded.errorCode()).isEqualTo(ApiErrorCodes.RESOURCE_NOT_FOUND);
        assertThat(coded.requestId()).isEqualTo("req-456");
    }

    @Test
    @DisplayName("PaginationUtils enforces defaults, max page size, and sort field whitelist")
    void paginationValidation() {
        Pageable defaultPageable = PaginationUtils.createPageable(
                null, null, null, null, "createdAt", Set.of("createdAt", "name"));
        assertThat(defaultPageable.getPageNumber()).isEqualTo(CommonConstants.DEFAULT_PAGE_NUMBER);
        assertThat(defaultPageable.getPageSize()).isEqualTo(CommonConstants.DEFAULT_PAGE_SIZE);
        assertThat(defaultPageable.getSort().getOrderFor("createdAt").getDirection()).isEqualTo(Sort.Direction.DESC);

        Pageable capped = PaginationUtils.createPageable(
                -1, 500, "name", "ASC", "createdAt", Set.of("createdAt", "name"));
        assertThat(capped.getPageNumber()).isEqualTo(0);
        assertThat(capped.getPageSize()).isEqualTo(CommonConstants.MAX_PAGE_SIZE);
        assertThat(capped.getSort().getOrderFor("name").getDirection()).isEqualTo(Sort.Direction.ASC);

        assertThrows(InvalidRequestException.class, () ->
                PaginationUtils.createPageable(0, 10, "passwordHash", "ASC", "createdAt", Set.of("createdAt", "name")));
    }

    @Test
    @DisplayName("PagedResponse maps Spring Data Page metadata accurately")
    void pagedResponseMapping() {
        Pageable pageable = PaginationUtils.createPageable(0, 2, "createdAt", "DESC", "createdAt", Set.of("createdAt"));
        Page<String> page = new PageImpl<>(List.of("a", "b"), pageable, 5);
        PagedResponse<String> response = PagedResponse.from(page);

        assertThat(response.content()).containsExactly("a", "b");
        assertThat(response.totalElements()).isEqualTo(5);
        assertThat(response.totalPages()).isEqualTo(3);
        assertThat(response.hasNext()).isTrue();
        assertThat(response.first()).isTrue();
        assertThat(response.sortBy()).isEqualTo("createdAt");
        assertThat(response.sortDirection()).isEqualTo("DESC");
    }

    @Test
    @DisplayName("ValidationUtils validates amounts, identifiers, mobile numbers, and date ranges")
    void validationUtilsChecks() {
        ValidationUtils.validateEmail("user@goldenlife.in", "email");
        ValidationUtils.validateMobileNumber("9876543210", "mobileNumber");
        ValidationUtils.validateSafeIdentifier("CAMP-2026_01", "campaignCode");
        ValidationUtils.requirePositiveAmount(new BigDecimal("100.00"), "amount");
        ValidationUtils.validateDateRange(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 10), "campaign");

        assertThrows(InvalidRequestException.class, () -> ValidationUtils.validateMobileNumber("12345", "mobile"));
        assertThrows(InvalidRequestException.class, () -> ValidationUtils.requirePositiveAmount(BigDecimal.ZERO, "amount"));
        assertThrows(InvalidRequestException.class, () -> ValidationUtils.validateDateRange(
                LocalDate.of(2026, 2, 1), LocalDate.of(2026, 1, 1), "campaign"));
    }

    @Test
    @DisplayName("MaskingUtils redacts sensitive values")
    void maskingUtilsChecks() {
        assertThat(MaskingUtils.maskMobile("9876543210")).isEqualTo("******3210");
        assertThat(MaskingUtils.maskEmail("venkat@goldenlife.in")).isEqualTo("v***t@goldenlife.in");
        assertThat(MaskingUtils.maskToken("secret-jwt-token")).isEqualTo("[REDACTED]");
    }

    @Test
    @DisplayName("Jackson 3 serializes LocalDateTime without failing")
    void dateSerialization() {
        ObjectMapper mapper = JsonMapper.builder().findAndAddModules().build();
        ApiResponse<String> response = ApiResponse.success("ok", "data");
        String json = mapper.writeValueAsString(response);
        assertThat(json).contains("\"success\":true").contains("\"timestamp\":");
    }

    @Test
    @DisplayName("GlobalExceptionHandler maps validation, not-found, conflict, malformed JSON, and DB integrity errors")
    void globalExceptionHandlerMappings() throws Exception {
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        MockMvc mockMvc = MockMvcBuilders
                .standaloneSetup(new TestController())
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .build();

        mockMvc.perform(get("/test/not-found"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value(ApiErrorCodes.RESOURCE_NOT_FOUND));

        mockMvc.perform(get("/test/duplicate"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errorCode").value(ApiErrorCodes.DUPLICATE_RESOURCE));

        mockMvc.perform(get("/test/db-conflict"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errorCode").value(ApiErrorCodes.DATA_INTEGRITY_VIOLATION));

        mockMvc.perform(get("/test/business"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value(ApiErrorCodes.BUSINESS_RULE_VIOLATION));

        mockMvc.perform(get("/test/missing-param"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value(ApiErrorCodes.MISSING_PARAMETER));

        mockMvc.perform(post("/test/validate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value(ApiErrorCodes.VALIDATION_ERROR))
                .andExpect(jsonPath("$.validationErrors.name").exists());

        mockMvc.perform(post("/test/validate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{invalid-json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value(ApiErrorCodes.MALFORMED_JSON));
    }

    record SamplePayload(@NotBlank(message = "Name is required") String name) {
    }

    @RestController
    static class TestController {
        @GetMapping("/test/not-found")
        void notFound() {
            throw new ResourceNotFoundException("Not found");
        }

        @GetMapping("/test/duplicate")
        void duplicate() {
            throw new DuplicateResourceException("Already exists");
        }

        @GetMapping("/test/db-conflict")
        void dbConflict() {
            throw new DataIntegrityViolationException("UK_TEST violated");
        }

        @GetMapping("/test/business")
        void business() {
            throw new BusinessRuleException("Rule violated");
        }

        @GetMapping("/test/missing-param")
        String missingParam(@RequestParam String code) {
            return code;
        }

        @PostMapping("/test/validate")
        String validate(@Valid @RequestBody SamplePayload payload) {
            return payload.name();
        }
    }
}
