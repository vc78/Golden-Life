package com.goldenlife.backend.modules.security.controller;

import com.goldenlife.backend.common.response.ApiResponse;
import com.goldenlife.backend.modules.auth.enums.SecurityActionStatus;
import com.goldenlife.backend.modules.auth.enums.SecurityActionType;
import com.goldenlife.backend.modules.security.dto.request.PolicyStatusUpdateRequest;
import com.goldenlife.backend.modules.security.dto.request.RoleAssignmentRequest;
import com.goldenlife.backend.modules.security.dto.response.PagedSecurityResponse;
import com.goldenlife.backend.modules.security.dto.response.PermissionResponse;
import com.goldenlife.backend.modules.security.dto.response.RoleResponse;
import com.goldenlife.backend.modules.security.dto.response.SecurityAuditResponse;
import com.goldenlife.backend.modules.security.dto.response.SecurityPolicyResponse;
import com.goldenlife.backend.modules.security.dto.response.UserPermissionResponse;
import com.goldenlife.backend.modules.security.dto.response.UserRoleResponse;
import com.goldenlife.backend.modules.security.enums.PolicyCategory;
import com.goldenlife.backend.modules.security.enums.PolicyStatus;
import com.goldenlife.backend.modules.security.service.AuthorizationEvaluationService;
import com.goldenlife.backend.modules.security.service.PermissionService;
import com.goldenlife.backend.modules.security.service.RoleAssignmentService;
import com.goldenlife.backend.modules.security.service.RoleService;
import com.goldenlife.backend.modules.security.service.SecurityAuditService;
import com.goldenlife.backend.modules.security.service.SecurityContextUserResolver;
import com.goldenlife.backend.modules.security.service.SecurityPolicyService;
import com.goldenlife.backend.modules.security.service.UserAuthorizationService;
import com.goldenlife.backend.modules.user.entity.User;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/security")
public class SecurityController {

    private final RoleService roleService;
    private final PermissionService permissionService;
    private final UserAuthorizationService userAuthorizationService;
    private final RoleAssignmentService roleAssignmentService;
    private final SecurityPolicyService securityPolicyService;
    private final SecurityAuditService securityAuditService;
    private final AuthorizationEvaluationService evaluationService;
    private final SecurityContextUserResolver userResolver;

    public SecurityController(
            RoleService roleService,
            PermissionService permissionService,
            UserAuthorizationService userAuthorizationService,
            RoleAssignmentService roleAssignmentService,
            SecurityPolicyService securityPolicyService,
            SecurityAuditService securityAuditService,
            AuthorizationEvaluationService evaluationService,
            SecurityContextUserResolver userResolver
    ) {
        this.roleService = roleService;
        this.permissionService = permissionService;
        this.userAuthorizationService = userAuthorizationService;
        this.roleAssignmentService = roleAssignmentService;
        this.securityPolicyService = securityPolicyService;
        this.securityAuditService = securityAuditService;
        this.evaluationService = evaluationService;
        this.userResolver = userResolver;
    }

    @GetMapping("/roles")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','AUDITOR') or hasAuthority('USER_VIEW')")
    public ResponseEntity<ApiResponse<List<RoleResponse>>> listRoles(Authentication authentication) {
        evaluationService.requireSecurityReadAccess(authentication);
        return ResponseEntity.ok(ApiResponse.success("Roles retrieved successfully", roleService.getAllRoles()));
    }

    @GetMapping("/roles/{roleId:\\d+}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','AUDITOR') or hasAuthority('USER_VIEW')")
    public ResponseEntity<ApiResponse<RoleResponse>> getRoleById(
            @PathVariable Long roleId,
            Authentication authentication
    ) {
        evaluationService.requireSecurityReadAccess(authentication);
        return ResponseEntity.ok(ApiResponse.success("Role retrieved successfully", roleService.getRoleById(roleId)));
    }

    @GetMapping("/roles/{roleId:\\d+}/permissions")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','AUDITOR') or hasAuthority('USER_VIEW')")
    public ResponseEntity<ApiResponse<List<PermissionResponse>>> getRolePermissions(
            @PathVariable Long roleId,
            Authentication authentication
    ) {
        evaluationService.requireSecurityReadAccess(authentication);
        return ResponseEntity.ok(ApiResponse.success(
                "Role permissions retrieved successfully",
                permissionService.getPermissionsByRoleId(roleId)
        ));
    }

    @GetMapping("/permissions")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','AUDITOR') or hasAuthority('USER_VIEW')")
    public ResponseEntity<ApiResponse<List<PermissionResponse>>> listAllPermissions(Authentication authentication) {
        evaluationService.requireSecurityReadAccess(authentication);
        return ResponseEntity.ok(ApiResponse.success("Permissions retrieved successfully", permissionService.getAllPermissions()));
    }

    @GetMapping("/users/{userId:\\d+}/roles")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','AUDITOR') or hasAuthority('USER_VIEW')")
    public ResponseEntity<ApiResponse<UserRoleResponse>> getUserRoles(
            @PathVariable Long userId,
            Authentication authentication
    ) {
        evaluationService.requireSecurityReadAccess(authentication);
        return ResponseEntity.ok(ApiResponse.success(
                "User roles retrieved successfully",
                userAuthorizationService.getUserRoles(userId)
        ));
    }

    @PostMapping("/users/{userId:\\d+}/roles/{roleId:\\d+}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<UserRoleResponse>> assignRole(
            @PathVariable Long userId,
            @PathVariable Long roleId,
            @Valid @RequestBody(required = false) RoleAssignmentRequest request,
            Authentication authentication
    ) {
        UserRoleResponse updated = roleAssignmentService.assignRoleToUser(authentication, userId, roleId, request);
        return ResponseEntity.ok(ApiResponse.success("Role assigned successfully", updated));
    }

    @DeleteMapping("/users/{userId:\\d+}/roles/{roleId:\\d+}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<UserRoleResponse>> removeRole(
            @PathVariable Long userId,
            @PathVariable Long roleId,
            @RequestParam(required = false) String reason,
            Authentication authentication
    ) {
        UserRoleResponse updated = roleAssignmentService.removeRoleFromUser(authentication, userId, roleId, reason);
        return ResponseEntity.ok(ApiResponse.success("Role removed successfully", updated));
    }

    @GetMapping("/users/{userId:\\d+}/permissions")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','AUDITOR') or hasAuthority('USER_VIEW')")
    public ResponseEntity<ApiResponse<UserPermissionResponse>> getUserPermissions(
            @PathVariable Long userId,
            Authentication authentication
    ) {
        evaluationService.requireSecurityReadAccess(authentication);
        return ResponseEntity.ok(ApiResponse.success(
                "Effective user permissions retrieved successfully",
                userAuthorizationService.getUserEffectivePermissions(userId)
        ));
    }

    @GetMapping("/me/permissions")
    public ResponseEntity<ApiResponse<UserPermissionResponse>> getMyPermissions(Authentication authentication) {
        User currentUser = userResolver.requireActiveAuthenticatedUser(authentication);
        return ResponseEntity.ok(ApiResponse.success(
                "Current user permissions retrieved successfully",
                userAuthorizationService.getUserEffectivePermissions(currentUser.getUserId())
        ));
    }

    @GetMapping("/policies")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','AUDITOR') or hasAuthority('USER_VIEW')")
    public ResponseEntity<ApiResponse<PagedSecurityResponse<SecurityPolicyResponse>>> getPolicies(
            @RequestParam(required = false) PolicyStatus status,
            @RequestParam(required = false) PolicyCategory category,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable,
            Authentication authentication
    ) {
        evaluationService.requireSecurityReadAccess(authentication);
        return ResponseEntity.ok(ApiResponse.success(
                "Security policies retrieved successfully",
                securityPolicyService.getPolicies(status, category, pageable)
        ));
    }

    @PatchMapping("/policies/{policyId:\\d+}/status")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<SecurityPolicyResponse>> updatePolicyStatus(
            @PathVariable Long policyId,
            @Valid @RequestBody PolicyStatusUpdateRequest request,
            Authentication authentication
    ) {
        evaluationService.requirePolicyManagementAccess(authentication);
        return ResponseEntity.ok(ApiResponse.success(
                "Security policy status updated successfully",
                securityPolicyService.updatePolicyStatus(authentication, policyId, request)
        ));
    }

    @GetMapping("/audit")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','AUDITOR')")
    public ResponseEntity<ApiResponse<PagedSecurityResponse<SecurityAuditResponse>>> getAuditLogs(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) SecurityActionType actionType,
            @RequestParam(required = false) SecurityActionStatus actionStatus,
            @PageableDefault(size = 20) Pageable pageable,
            Authentication authentication
    ) {
        evaluationService.requireAdminAuditAccess(authentication);
        return ResponseEntity.ok(ApiResponse.success(
                "Security audit logs retrieved successfully",
                securityAuditService.getAuditLogs(userId, actionType, actionStatus, pageable)
        ));
    }
}
