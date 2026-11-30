package com.goldenlife.backend.modules.compliance.controller;

import com.goldenlife.backend.common.response.ApiResponse;
import com.goldenlife.backend.modules.compliance.dto.ConsentResponse;
import com.goldenlife.backend.modules.compliance.dto.PrivacyRequestResponse;
import com.goldenlife.backend.modules.compliance.dto.RecordConsentRequest;
import com.goldenlife.backend.modules.compliance.dto.SubmitPrivacyRequest;
import com.goldenlife.backend.modules.compliance.enums.DataAccessRequestStatus;
import com.goldenlife.backend.modules.compliance.service.ComplianceService;
import com.goldenlife.backend.modules.user.service.AuthenticatedUserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/compliance")
public class ComplianceController {

    private final ComplianceService complianceService;
    private final AuthenticatedUserService authenticatedUserService;

    public ComplianceController(
            ComplianceService complianceService,
            AuthenticatedUserService authenticatedUserService
    ) {
        this.complianceService = complianceService;
        this.authenticatedUserService = authenticatedUserService;
    }

    @PostMapping("/consents")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<ConsentResponse>> recordConsent(
            @Valid @RequestBody RecordConsentRequest request,
            Authentication authentication,
            HttpServletRequest servletRequest
    ) {
        Long userId = authenticatedUserService.requireActiveAuthenticatedUser(authentication).getUserId();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                        "Consent recorded",
                        complianceService.recordConsent(userId, request, servletRequest.getRemoteAddr())
                ));
    }

    @GetMapping("/consents/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<ConsentResponse>>> getMyConsents(Authentication authentication) {
        Long userId = authenticatedUserService.requireActiveAuthenticatedUser(authentication).getUserId();
        return ResponseEntity.ok(ApiResponse.success("Consents retrieved", complianceService.getUserConsents(userId)));
    }

    @PostMapping("/privacy-requests")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<PrivacyRequestResponse>> submitPrivacyRequest(
            @Valid @RequestBody SubmitPrivacyRequest request,
            Authentication authentication
    ) {
        Long userId = authenticatedUserService.requireActiveAuthenticatedUser(authentication).getUserId();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                        "Privacy request submitted",
                        complianceService.submitPrivacyRequest(userId, request)
                ));
    }

    @GetMapping("/privacy-requests/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<PrivacyRequestResponse>>> getMyPrivacyRequests(
            @PageableDefault(size = 20) Pageable pageable,
            Authentication authentication
    ) {
        Long userId = authenticatedUserService.requireActiveAuthenticatedUser(authentication).getUserId();
        return ResponseEntity.ok(ApiResponse.success(
                "Privacy requests retrieved",
                complianceService.getMyPrivacyRequests(userId, pageable)
        ));
    }

    @PatchMapping("/admin/privacy-requests/{requestId:\\d+}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','AUDITOR')")
    public ResponseEntity<ApiResponse<PrivacyRequestResponse>> reviewPrivacyRequest(
            @PathVariable Long requestId,
            @RequestParam DataAccessRequestStatus status,
            @RequestParam(required = false) String notes,
            Authentication authentication
    ) {
        Long actorId = authenticatedUserService.requireActiveAuthenticatedUser(authentication).getUserId();
        return ResponseEntity.ok(ApiResponse.success(
                "Privacy request updated",
                complianceService.reviewPrivacyRequest(requestId, status, actorId, notes)
        ));
    }
}
