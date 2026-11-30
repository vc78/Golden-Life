package com.goldenlife.backend.modules.support.controller;

import com.goldenlife.backend.common.response.ApiResponse;
import com.goldenlife.backend.modules.security.service.*;
import com.goldenlife.backend.modules.support.constants.SupportConstants;
import com.goldenlife.backend.modules.support.dto.request.AssignmentRequest;
import com.goldenlife.backend.modules.support.dto.response.*;
import com.goldenlife.backend.modules.support.enums.*;
import com.goldenlife.backend.modules.support.service.SupportService;
import com.goldenlife.backend.modules.user.entity.User;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/v1/support/admin")
@PreAuthorize("hasAnyRole('SUPER_ADMIN','CUSTOMER_SUPPORT')")
public class AdminSupportController {
    private final SupportService service;
    private final SecurityContextUserResolver resolver;
    private final AuthorizationEvaluationService authorization;

    public AdminSupportController(SupportService service, SecurityContextUserResolver resolver,
            AuthorizationEvaluationService authorization) {
        this.service = service;
        this.resolver = resolver;
        this.authorization = authorization;
    }

    private User admin(Authentication a) {
        authorization.requireRole(a, SupportConstants.ROLE_SUPER_ADMIN, SupportConstants.ROLE_CUSTOMER_SUPPORT);
        return resolver.requireActiveAuthenticatedUser(a);
    }

    @PostMapping("/tickets/{ticketId:\\d+}/assignments")
    public ApiResponse<SupportTicketResponse> assign(@PathVariable Long ticketId,
            @Valid @RequestBody AssignmentRequest r, Authentication a) {
        User u = admin(a);
        return ApiResponse.success("Ticket assigned", service.assignTicket(u.getUserId(), ticketId, r));
    }

    @GetMapping("/tickets")
    public ApiResponse<SupportPagedResponse<SupportTicketResponse>> list(
            @RequestParam(required = false) TicketStatus status,
            @RequestParam(required = false) TicketPriority priority, @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) LocalDateTime from, @RequestParam(required = false) LocalDateTime to,
            @PageableDefault(size = 20, sort = "createdAt") Pageable p, Authentication a) {
        admin(a);
        return ApiResponse.success("Support tickets retrieved",
                service.listAdminTickets(status, priority, categoryId, from, to, p));
    }

    @GetMapping("/tickets/{ticketId:\\d+}/attachments")
    public ApiResponse<Object> attachments(@PathVariable Long ticketId, @PageableDefault(size = 20) Pageable p,
            Authentication a) {
        admin(a);
        return ApiResponse.success("Attachment metadata retrieved", service.getAttachmentMetadata(ticketId, p));
    }

    @GetMapping("/tickets/{ticketId:\\d+}/escalations")
    public ApiResponse<Object> escalations(@PathVariable Long ticketId, @PageableDefault(size = 20) Pageable p,
            Authentication a) {
        admin(a);
        return ApiResponse.success("Escalations retrieved", service.listEscalations(ticketId, p));
    }

    @GetMapping("/tickets/{ticketId:\\d+}/sla")
    public ApiResponse<Object> sla(@PathVariable Long ticketId, Authentication a) {
        admin(a);
        return ApiResponse.success("SLA status retrieved", service.slaStatus(ticketId));
    }

    @GetMapping("/reports")
    public ApiResponse<SupportReportResponse> report(Authentication a) {
        admin(a);
        return ApiResponse.success("Support report retrieved", service.report());
    }
}
