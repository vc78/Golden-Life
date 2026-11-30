package com.goldenlife.backend.modules.user.controller;

import com.goldenlife.backend.common.response.ApiResponse;
import com.goldenlife.backend.modules.user.dto.request.AdminCreateRequest;
import com.goldenlife.backend.modules.user.dto.request.AdminPasswordResetRequest;
import com.goldenlife.backend.modules.user.dto.request.AdminUserStatusUpdateRequest;
import com.goldenlife.backend.modules.user.dto.request.UserSearchFilterRequest;
import com.goldenlife.backend.modules.user.dto.response.AdminUserDetailResponse;
import com.goldenlife.backend.modules.user.dto.response.AdminUserSummaryResponse;
import com.goldenlife.backend.modules.user.dto.response.PagedResponse;
import com.goldenlife.backend.modules.user.dto.response.UserStatusResponse;
import com.goldenlife.backend.modules.user.entity.User;
import com.goldenlife.backend.modules.user.entity.UserStatus;
import com.goldenlife.backend.modules.user.service.AdminUserManagementService;
import com.goldenlife.backend.modules.user.service.AuthenticatedUserService;
import com.goldenlife.backend.modules.user.service.UserAccountService;
import com.goldenlife.backend.modules.user.service.UserQueryService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/admin/users")
public class AdminUserController {

    private final AuthenticatedUserService authenticatedUserService;
    private final UserQueryService userQueryService;
    private final UserAccountService userAccountService;
    private final AdminUserManagementService adminUserManagementService;

    public AdminUserController(
            AuthenticatedUserService authenticatedUserService,
            UserQueryService userQueryService,
            UserAccountService userAccountService,
            AdminUserManagementService adminUserManagementService
    ) {
        this.authenticatedUserService = authenticatedUserService;
        this.userQueryService = userQueryService;
        this.userAccountService = userAccountService;
        this.adminUserManagementService = adminUserManagementService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','CUSTOMER_SUPPORT','AUDITOR') or hasAuthority('USER_VIEW')")
    public ResponseEntity<ApiResponse<PagedResponse<AdminUserSummaryResponse>>> searchUsers(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) UserStatus accountStatus,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate registeredFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate registeredTo,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable,
            Authentication authentication
    ) {
        authenticatedUserService.requireAdminUserViewAccess(authentication);
        UserSearchFilterRequest filter = new UserSearchFilterRequest(
                keyword,
                accountStatus,
                registeredFrom,
                registeredTo
        );
        PagedResponse<AdminUserSummaryResponse> result = userQueryService.searchUsers(filter, pageable);
        return ResponseEntity.ok(ApiResponse.success("Users retrieved successfully", result));
    }

    @GetMapping("/{userId:\\d+}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','CUSTOMER_SUPPORT','AUDITOR') or hasAuthority('USER_VIEW')")
    public ResponseEntity<ApiResponse<AdminUserDetailResponse>> getUserDetail(
            @PathVariable Long userId,
            Authentication authentication
    ) {
        authenticatedUserService.requireAdminUserViewAccess(authentication);
        AdminUserDetailResponse detail = userQueryService.getAdminUserDetail(userId);
        return ResponseEntity.ok(ApiResponse.success("User detail retrieved successfully", detail));
    }

    @PatchMapping("/{userId:\\d+}/status")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasAnyAuthority('USER_UPDATE','USER_BLOCK')")
    public ResponseEntity<ApiResponse<UserStatusResponse>> updateUserStatus(
            @PathVariable Long userId,
            @Valid @RequestBody AdminUserStatusUpdateRequest request,
            Authentication authentication
    ) {
        authenticatedUserService.requireAdminUserManageAccess(authentication);
        User actor = authenticatedUserService.requireActiveAuthenticatedUser(authentication);
        UserStatusResponse updated = userAccountService.updateAccountStatusByAdmin(
                actor.getUserId(),
                userId,
                request
        );
        return ResponseEntity.ok(ApiResponse.success("User account status updated successfully", updated));
    }

    @PostMapping("/admins")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<AdminUserDetailResponse>> createAdminUser(
            @Valid @RequestBody AdminCreateRequest request,
            Authentication authentication
    ) {
        User actor = authenticatedUserService.requireActiveAuthenticatedUser(authentication);
        AdminUserDetailResponse created = adminUserManagementService.createAdminUser(actor.getUserId(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Admin user created successfully", created));
    }

    @PostMapping("/{userId:\\d+}/password-reset")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> resetUserPassword(
            @PathVariable Long userId,
            @Valid @RequestBody AdminPasswordResetRequest request,
            Authentication authentication
    ) {
        User actor = authenticatedUserService.requireActiveAuthenticatedUser(authentication);
        adminUserManagementService.resetUserPasswordByAdmin(actor.getUserId(), userId, request);
        return ResponseEntity.ok(ApiResponse.success("User password reset successfully", null));
    }
}
