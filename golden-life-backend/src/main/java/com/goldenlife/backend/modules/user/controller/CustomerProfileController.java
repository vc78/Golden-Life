package com.goldenlife.backend.modules.user.controller;

import com.goldenlife.backend.common.response.ApiResponse;
import com.goldenlife.backend.modules.user.dto.request.CustomerProfileUpdateRequest;
import com.goldenlife.backend.modules.user.dto.response.CustomerProfileResponse;
import com.goldenlife.backend.modules.user.dto.response.UserRolesPermissionsResponse;
import com.goldenlife.backend.modules.user.dto.response.UserStatusResponse;
import com.goldenlife.backend.modules.user.entity.User;
import com.goldenlife.backend.modules.user.service.AuthenticatedUserService;
import com.goldenlife.backend.modules.user.service.UserAccountService;
import com.goldenlife.backend.modules.user.service.UserProfileService;
import com.goldenlife.backend.modules.user.service.UserRolePermissionService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/customers")
public class CustomerProfileController {

    private final AuthenticatedUserService authenticatedUserService;
    private final UserProfileService userProfileService;
    private final UserAccountService userAccountService;
    private final UserRolePermissionService rolePermissionService;

    public CustomerProfileController(
            AuthenticatedUserService authenticatedUserService,
            UserProfileService userProfileService,
            UserAccountService userAccountService,
            UserRolePermissionService rolePermissionService
    ) {
        this.authenticatedUserService = authenticatedUserService;
        this.userProfileService = userProfileService;
        this.userAccountService = userAccountService;
        this.rolePermissionService = rolePermissionService;
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<CustomerProfileResponse>> getMyProfile(Authentication authentication) {
        User currentUser = authenticatedUserService.requireAuthenticatedUser(authentication);
        CustomerProfileResponse response = userProfileService.getCustomerProfile(currentUser.getUserId());
        return ResponseEntity.ok(ApiResponse.success("Customer profile retrieved successfully", response));
    }

    @GetMapping("/{userId:\\d+}")
    public ResponseEntity<ApiResponse<CustomerProfileResponse>> getCustomerById(
            @PathVariable Long userId,
            Authentication authentication
    ) {
        authenticatedUserService.requireSelfOrAdmin(authentication, userId);
        CustomerProfileResponse response = userProfileService.getCustomerProfile(userId);
        return ResponseEntity.ok(ApiResponse.success("Customer retrieved successfully", response));
    }

    @PatchMapping("/me")
    public ResponseEntity<ApiResponse<CustomerProfileResponse>> updateMyProfile(
            @Valid @RequestBody CustomerProfileUpdateRequest request,
            Authentication authentication
    ) {
        User currentUser = authenticatedUserService.requireActiveAuthenticatedUser(authentication);
        CustomerProfileResponse response = userProfileService.updateCustomerProfile(currentUser.getUserId(), request);
        return ResponseEntity.ok(ApiResponse.success("Customer profile updated successfully", response));
    }

    @GetMapping("/me/status")
    public ResponseEntity<ApiResponse<UserStatusResponse>> getMyAccountStatus(Authentication authentication) {
        User currentUser = authenticatedUserService.requireAuthenticatedUser(authentication);
        UserStatusResponse response = userAccountService.getAccountStatus(currentUser.getUserId());
        return ResponseEntity.ok(ApiResponse.success("Account status retrieved successfully", response));
    }

    @PostMapping("/me/deactivate")
    public ResponseEntity<ApiResponse<UserStatusResponse>> deactivateMyAccount(
            @RequestParam(required = false) String reason,
            Authentication authentication
    ) {
        User currentUser = authenticatedUserService.requireActiveAuthenticatedUser(authentication);
        UserStatusResponse response = userAccountService.deactivateCustomerAccount(currentUser.getUserId(), reason);
        return ResponseEntity.ok(ApiResponse.success("Account deactivated successfully", response));
    }

    @GetMapping("/me/roles")
    public ResponseEntity<ApiResponse<UserRolesPermissionsResponse>> getMyRolesAndPermissions(
            Authentication authentication
    ) {
        User currentUser = authenticatedUserService.requireAuthenticatedUser(authentication);
        UserRolesPermissionsResponse response = rolePermissionService.getUserRolesAndPermissions(currentUser.getUserId());
        return ResponseEntity.ok(ApiResponse.success("User roles and permissions retrieved successfully", response));
    }
}
