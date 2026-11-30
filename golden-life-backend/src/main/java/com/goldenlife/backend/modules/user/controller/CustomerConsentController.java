package com.goldenlife.backend.modules.user.controller;

import com.goldenlife.backend.common.response.ApiResponse;
import com.goldenlife.backend.modules.user.dto.request.ConsentRecordRequest;
import com.goldenlife.backend.modules.user.dto.request.ConsentWithdrawRequest;
import com.goldenlife.backend.modules.user.dto.response.ConsentHistoryResponse;
import com.goldenlife.backend.modules.user.dto.response.ConsentResponse;
import com.goldenlife.backend.modules.user.entity.User;
import com.goldenlife.backend.modules.user.service.AuthenticatedUserService;
import com.goldenlife.backend.modules.user.service.UserConsentService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/customers/me/consents")
public class CustomerConsentController {

    private final AuthenticatedUserService authenticatedUserService;
    private final UserConsentService userConsentService;

    public CustomerConsentController(
            AuthenticatedUserService authenticatedUserService,
            UserConsentService userConsentService
    ) {
        this.authenticatedUserService = authenticatedUserService;
        this.userConsentService = userConsentService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ConsentResponse>>> getMyConsents(Authentication authentication) {
        User currentUser = authenticatedUserService.requireAuthenticatedUser(authentication);
        List<ConsentResponse> consents = userConsentService.getCustomerConsents(currentUser.getUserId());
        return ResponseEntity.ok(ApiResponse.success("Consents retrieved successfully", consents));
    }

    @GetMapping("/history")
    public ResponseEntity<ApiResponse<List<ConsentHistoryResponse>>> getMyConsentHistory(
            Authentication authentication
    ) {
        User currentUser = authenticatedUserService.requireAuthenticatedUser(authentication);
        List<ConsentHistoryResponse> history = userConsentService.getCustomerConsentHistory(currentUser.getUserId());
        return ResponseEntity.ok(ApiResponse.success("Consent history retrieved successfully", history));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ConsentResponse>> recordConsent(
            @Valid @RequestBody ConsentRecordRequest request,
            Authentication authentication,
            HttpServletRequest servletRequest
    ) {
        User currentUser = authenticatedUserService.requireAuthenticatedUser(authentication);
        ConsentResponse response = userConsentService.recordConsent(
                currentUser.getUserId(),
                request,
                extractClientIp(servletRequest)
        );
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Consent recorded successfully", response));
    }

    @PostMapping("/withdraw")
    public ResponseEntity<ApiResponse<ConsentResponse>> withdrawConsent(
            @Valid @RequestBody ConsentWithdrawRequest request,
            Authentication authentication,
            HttpServletRequest servletRequest
    ) {
        User currentUser = authenticatedUserService.requireAuthenticatedUser(authentication);
        ConsentResponse response = userConsentService.withdrawConsent(
                currentUser.getUserId(),
                request,
                extractClientIp(servletRequest)
        );
        return ResponseEntity.ok(ApiResponse.success("Consent withdrawn successfully", response));
    }

    private String extractClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            int commaIdx = forwarded.indexOf(',');
            return (commaIdx > 0 ? forwarded.substring(0, commaIdx) : forwarded).trim();
        }
        return request.getRemoteAddr();
    }
}
