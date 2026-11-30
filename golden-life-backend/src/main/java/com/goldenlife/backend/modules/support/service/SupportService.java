package com.goldenlife.backend.modules.support.service;

import com.goldenlife.backend.modules.support.dto.request.*;
import com.goldenlife.backend.modules.support.dto.response.*;
import com.goldenlife.backend.modules.support.enums.*;
import org.springframework.data.domain.Pageable;
import java.time.LocalDateTime;

public interface SupportService {
    SupportTicketResponse createTicket(Long customerId, CreateTicketRequest request);

    SupportTicketResponse getCustomerTicket(Long customerId, Long ticketId);

    SupportPagedResponse<SupportTicketResponse> listCustomerTickets(Long customerId, TicketStatus status,
            TicketPriority priority, Long categoryId, LocalDateTime from, LocalDateTime to, Pageable pageable);

    SupportPagedResponse<SupportMessageResponse> getCustomerMessages(Long customerId, Long ticketId, Pageable pageable);

    SupportMessageResponse addCustomerMessage(Long customerId, Long ticketId, CreateMessageRequest request);

    SupportTicketResponse assignTicket(Long actorId, Long ticketId, AssignmentRequest request);

    SupportPagedResponse<SupportTicketResponse> listAgentTickets(Long agentId, Pageable pageable);

    SupportPagedResponse<SupportTicketResponse> listAdminTickets(TicketStatus status, TicketPriority priority,
            Long categoryId, LocalDateTime from, LocalDateTime to, Pageable pageable);

    SupportTicketResponse updateStatus(Long actorId, Long ticketId, StatusUpdateRequest request);

    SupportMessageResponse addAgentMessage(Long actorId, Long ticketId, CreateMessageRequest request, boolean internal);

    Object addInternalNote(Long actorId, Long ticketId, InternalNoteRequest request);

    Object addAttachment(Long actorId, Long ticketId, AttachmentMetadataRequest request);

    Object getAttachmentMetadata(Long ticketId, Pageable pageable);

    Object escalateTicket(Long actorId, Long ticketId, EscalationRequest request);

    Object listEscalations(Long ticketId, Pageable pageable);

    Object submitSurvey(Long customerId, Long ticketId, SurveyRequest request);

    SupportReportResponse report();

    Object slaStatus(Long ticketId);
}
