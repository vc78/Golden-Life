package com.goldenlife.backend.modules.support.controller;

import com.goldenlife.backend.common.response.ApiResponse;
import com.goldenlife.backend.modules.security.service.SecurityContextUserResolver;
import com.goldenlife.backend.modules.support.dto.request.*;
import com.goldenlife.backend.modules.support.dto.response.*;
import com.goldenlife.backend.modules.support.enums.*;
import com.goldenlife.backend.modules.support.service.SupportService;
import com.goldenlife.backend.modules.user.entity.User;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/v1/support")
public class CustomerSupportController {
    private final SupportService service;
    private final SecurityContextUserResolver resolver;

    public CustomerSupportController(SupportService service, SecurityContextUserResolver resolver) {
        this.service = service;
        this.resolver = resolver;
    }

    private User user(Authentication a) {
        return resolver.requireActiveAuthenticatedUser(a);
    }

    @PostMapping("/tickets")
    public ResponseEntity<ApiResponse<SupportTicketResponse>> create(@Valid @RequestBody CreateTicketRequest r,
            Authentication a) {
        User u = user(a);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Support ticket created", service.createTicket(u.getUserId(), r)));
    }

    @GetMapping("/tickets")
    public ApiResponse<SupportPagedResponse<SupportTicketResponse>> list(
            @RequestParam(required = false) TicketStatus status,
            @RequestParam(required = false) TicketPriority priority, @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) LocalDateTime from, @RequestParam(required = false) LocalDateTime to,
            @PageableDefault(size = 20, sort = "createdAt") Pageable p, Authentication a) {
        User u = user(a);
        return ApiResponse.success("Support tickets retrieved",
                service.listCustomerTickets(u.getUserId(), status, priority, categoryId, from, to, p));
    }

    @GetMapping("/tickets/{ticketId:\\d+}")
    public ApiResponse<SupportTicketResponse> get(@PathVariable Long ticketId, Authentication a) {
        return ApiResponse.success("Support ticket retrieved",
                service.getCustomerTicket(user(a).getUserId(), ticketId));
    }

    @GetMapping("/tickets/{ticketId:\\d+}/messages")
    public ApiResponse<SupportPagedResponse<SupportMessageResponse>> messages(@PathVariable Long ticketId,
            @PageableDefault(size = 20, sort = "createdAt") Pageable p, Authentication a) {
        return ApiResponse.success("Messages retrieved", service.getCustomerMessages(user(a).getUserId(), ticketId, p));
    }

    @PostMapping("/tickets/{ticketId:\\d+}/messages")
    public ResponseEntity<ApiResponse<SupportMessageResponse>> addMessage(@PathVariable Long ticketId,
            @Valid @RequestBody CreateMessageRequest r, Authentication a) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Reply added", service.addCustomerMessage(user(a).getUserId(), ticketId, r)));
    }

    @PostMapping("/tickets/{ticketId:\\d+}/feedback")
    public ApiResponse<Object> feedback(@PathVariable Long ticketId, @Valid @RequestBody SurveyRequest r,
            Authentication a) {
        return ApiResponse.success("Feedback submitted", service.submitSurvey(user(a).getUserId(), ticketId, r));
    }
}
