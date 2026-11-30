package com.goldenlife.backend.modules.support.controller;

import com.goldenlife.backend.common.response.ApiResponse;
import com.goldenlife.backend.modules.security.service.*;
import com.goldenlife.backend.modules.support.constants.SupportConstants;
import com.goldenlife.backend.modules.support.dto.request.*;
import com.goldenlife.backend.modules.support.dto.response.*;
import com.goldenlife.backend.modules.support.service.SupportService;
import com.goldenlife.backend.modules.user.entity.User;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/support/agent")
@PreAuthorize("hasAnyRole('SUPER_ADMIN','CUSTOMER_SUPPORT')")
public class AgentSupportController {
    private final SupportService service;
    private final SecurityContextUserResolver resolver;
    private final AuthorizationEvaluationService authorization;

    public AgentSupportController(SupportService service, SecurityContextUserResolver resolver,
            AuthorizationEvaluationService authorization) {
        this.service = service;
        this.resolver = resolver;
        this.authorization = authorization;
    }

    private User agent(Authentication a) {
        authorization.requireRole(a, SupportConstants.ROLE_SUPER_ADMIN, SupportConstants.ROLE_CUSTOMER_SUPPORT);
        return resolver.requireActiveAuthenticatedUser(a);
    }

    @GetMapping("/tickets")
    public ApiResponse<SupportPagedResponse<SupportTicketResponse>> queue(
            @PageableDefault(size = 20, sort = "createdAt") Pageable p, Authentication a) {
        User u = agent(a);
        return ApiResponse.success("Assigned tickets retrieved", service.listAgentTickets(u.getUserId(), p));
    }

    @PostMapping("/tickets/{ticketId:\\d+}/messages")
    public ResponseEntity<ApiResponse<SupportMessageResponse>> respond(@PathVariable Long ticketId,
            @Valid @RequestBody CreateMessageRequest r, Authentication a) {
        User u = agent(a);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Agent response added",
                service.addAgentMessage(u.getUserId(), ticketId, r, false)));
    }

    @PostMapping("/tickets/{ticketId:\\d+}/internal-notes")
    public ApiResponse<Object> note(@PathVariable Long ticketId, @Valid @RequestBody InternalNoteRequest r,
            Authentication a) {
        User u = agent(a);
        return ApiResponse.success("Internal note added", service.addInternalNote(u.getUserId(), ticketId, r));
    }

    @PatchMapping("/tickets/{ticketId:\\d+}/status")
    public ApiResponse<SupportTicketResponse> status(@PathVariable Long ticketId,
            @Valid @RequestBody StatusUpdateRequest r, Authentication a) {
        User u = agent(a);
        return ApiResponse.success("Ticket status updated", service.updateStatus(u.getUserId(), ticketId, r));
    }

    @PostMapping("/tickets/{ticketId:\\d+}/attachments")
    public ResponseEntity<ApiResponse<Object>> attachment(@PathVariable Long ticketId,
            @Valid @RequestBody AttachmentMetadataRequest r, Authentication a) {
        User u = agent(a);
        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.success("Attachment metadata recorded", service.addAttachment(u.getUserId(), ticketId, r)));
    }

    @PostMapping("/tickets/{ticketId:\\d+}/escalations")
    public ResponseEntity<ApiResponse<Object>> escalation(@PathVariable Long ticketId,
            @Valid @RequestBody EscalationRequest r, Authentication a) {
        User u = agent(a);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Ticket escalated", service.escalateTicket(u.getUserId(), ticketId, r)));
    }
}
