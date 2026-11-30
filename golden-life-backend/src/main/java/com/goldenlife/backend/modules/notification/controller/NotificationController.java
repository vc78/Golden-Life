package com.goldenlife.backend.modules.notification.controller;

import com.goldenlife.backend.common.response.ApiResponse;
import com.goldenlife.backend.modules.notification.dto.UserNotificationResponse;
import com.goldenlife.backend.modules.notification.service.NotificationService;
import com.goldenlife.backend.modules.user.service.AuthenticatedUserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController {

    private final NotificationService notificationService;
    private final AuthenticatedUserService authenticatedUserService;

    public NotificationController(
            NotificationService notificationService,
            AuthenticatedUserService authenticatedUserService
    ) {
        this.notificationService = notificationService;
        this.authenticatedUserService = authenticatedUserService;
    }

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<UserNotificationResponse>>> getMyNotifications(
            @PageableDefault(size = 20) Pageable pageable,
            Authentication authentication
    ) {
        Long userId = authenticatedUserService.requireActiveAuthenticatedUser(authentication).getUserId();
        return ResponseEntity.ok(ApiResponse.success(
                "Notifications retrieved",
                notificationService.getMyNotifications(userId, pageable)
        ));
    }

    @PatchMapping("/{recipientId:\\d+}/read")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<UserNotificationResponse>> markAsRead(
            @PathVariable Long recipientId,
            Authentication authentication
    ) {
        Long userId = authenticatedUserService.requireActiveAuthenticatedUser(authentication).getUserId();
        return ResponseEntity.ok(ApiResponse.success(
                "Notification marked as read",
                notificationService.markAsRead(userId, recipientId)
        ));
    }

    @PostMapping("/admin/process-queue")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Integer>> processQueue(
            @RequestParam(defaultValue = "50") int batchSize
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Notification queue processed",
                notificationService.processPendingQueue(batchSize)
        ));
    }
}
