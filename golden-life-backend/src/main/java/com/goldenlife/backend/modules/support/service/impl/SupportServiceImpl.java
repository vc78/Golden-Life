package com.goldenlife.backend.modules.support.service.impl;

import com.goldenlife.backend.common.exception.ResourceNotFoundException;
import com.goldenlife.backend.modules.membership.entity.CustomerMembership;
import com.goldenlife.backend.modules.membership.repository.CustomerMembershipRepository;
import com.goldenlife.backend.modules.order.entity.OrderEntity;
import com.goldenlife.backend.modules.order.repository.OrderEntityRepository;
import com.goldenlife.backend.modules.support.dto.request.*;
import com.goldenlife.backend.modules.support.dto.response.*;
import com.goldenlife.backend.modules.support.entity.*;
import com.goldenlife.backend.modules.support.enums.*;
import com.goldenlife.backend.modules.support.exception.SupportException;
import com.goldenlife.backend.modules.support.repository.*;
import com.goldenlife.backend.modules.support.service.SupportService;
import com.goldenlife.backend.modules.support.specification.SupportTicketSpecifications;
import com.goldenlife.backend.modules.user.entity.User;
import com.goldenlife.backend.modules.user.repository.UserRepository;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
@Transactional
public class SupportServiceImpl implements SupportService {
    private final SupportTicketRepository ticketRepository;
    private final SupportCategoryRepository categoryRepository;
    private final SupportMessageRepository messageRepository;
    private final SupportAssignmentRepository assignmentRepository;
    private final SupportStatusHistoryRepository statusHistoryRepository;
    private final SupportEscalationRepository escalationRepository;
    private final SupportAttachmentRepository attachmentRepository;
    private final SupportInternalNoteRepository internalNoteRepository;
    private final SupportSatisfactionSurveyRepository surveyRepository;
    private final SupportSlaPolicyRepository slaRepository;
    private final UserRepository userRepository;
    private final OrderEntityRepository orderRepository;
    private final CustomerMembershipRepository membershipRepository;

    public SupportServiceImpl(SupportTicketRepository ticketRepository, SupportCategoryRepository categoryRepository,
            SupportMessageRepository messageRepository, SupportAssignmentRepository assignmentRepository,
            SupportStatusHistoryRepository statusHistoryRepository, SupportEscalationRepository escalationRepository,
            SupportAttachmentRepository attachmentRepository, SupportInternalNoteRepository internalNoteRepository,
            SupportSatisfactionSurveyRepository surveyRepository, SupportSlaPolicyRepository slaRepository,
            UserRepository userRepository, OrderEntityRepository orderRepository,
            CustomerMembershipRepository membershipRepository) {
        this.ticketRepository = ticketRepository;
        this.categoryRepository = categoryRepository;
        this.messageRepository = messageRepository;
        this.assignmentRepository = assignmentRepository;
        this.statusHistoryRepository = statusHistoryRepository;
        this.escalationRepository = escalationRepository;
        this.attachmentRepository = attachmentRepository;
        this.internalNoteRepository = internalNoteRepository;
        this.surveyRepository = surveyRepository;
        this.slaRepository = slaRepository;
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
        this.membershipRepository = membershipRepository;
    }

    @Override
    public SupportTicketResponse createTicket(Long customerId, CreateTicketRequest r) {
        User customer = userRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        SupportCategory category = categoryRepository.findBySupportCategoryIdAndActiveTrue(r.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Active support category not found"));
        OrderEntity order = null;
        if (r.orderId() != null) {
            order = orderRepository.findWithUserByOrderId(r.orderId())
                    .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
            if (!order.getUser().getUserId().equals(customerId))
                throw new SupportException("Order does not belong to the authenticated customer");
        }
        CustomerMembership membership = null;
        if (r.membershipId() != null) {
            membership = membershipRepository.findWithDetailsByMembershipId(r.membershipId())
                    .orElseThrow(() -> new ResourceNotFoundException("Membership not found"));
            if (!membership.getUser().getUserId().equals(customerId))
                throw new SupportException("Membership does not belong to the authenticated customer");
        }
        SupportTicket t = new SupportTicket();
        t.setTicketNumber("GLT-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase());
        t.setUser(customer);
        t.setCategory(category);
        t.setOrder(order);
        t.setMembership(membership);
        t.setSubject(r.subject().trim());
        t.setDescription(r.description().trim());
        t.setPriority(r.priority() != null ? r.priority() : category.getDefaultPriority());
        t.setSource(r.source() != null ? r.source() : TicketSource.WEBSITE);
        t.setCustomerEmail(r.customerEmail());
        t.setCustomerPhone(r.customerPhone());
        t.setStatus(TicketStatus.OPEN);
        ticketRepository.save(t);
        return mapTicket(t);
    }

    @Override
    @Transactional(readOnly = true)
    public SupportTicketResponse getCustomerTicket(Long customerId, Long ticketId) {
        SupportTicket t = requireTicket(ticketId);
        requireOwner(t, customerId);
        return mapTicket(t);
    }

    @Override
    @Transactional(readOnly = true)
    public SupportPagedResponse<SupportTicketResponse> listCustomerTickets(Long customerId, TicketStatus status,
            TicketPriority priority, Long categoryId, LocalDateTime from, LocalDateTime to, Pageable pageable) {
        Specification<SupportTicket> spec = Specification.where(SupportTicketSpecifications.ownedBy(customerId))
                .and(SupportTicketSpecifications.status(status)).and(SupportTicketSpecifications.priority(priority))
                .and(SupportTicketSpecifications.category(categoryId))
                .and(SupportTicketSpecifications.createdFrom(from)).and(SupportTicketSpecifications.createdTo(to));
        Page<SupportTicket> p = ticketRepository.findAll(spec, pageable);
        return paged(p.map(this::mapTicket));
    }

    @Override
    @Transactional(readOnly = true)
    public SupportPagedResponse<SupportMessageResponse> getCustomerMessages(Long customerId, Long ticketId,
            Pageable pageable) {
        SupportTicket t = requireTicket(ticketId);
        requireOwner(t, customerId);
        return paged(
                messageRepository.findByTicket_SupportTicketIdAndInternalFalseOrderByCreatedAtAsc(ticketId, pageable)
                        .map(this::mapMessage));
    }

    @Override
    public SupportMessageResponse addCustomerMessage(Long customerId, Long ticketId, CreateMessageRequest r) {
        SupportTicket t = requireTicket(ticketId);
        requireOwner(t, customerId);
        if (t.getStatus() == TicketStatus.CLOSED || t.getStatus() == TicketStatus.CANCELLED)
            throw new SupportException("Messages cannot be added to a closed or cancelled ticket");
        return addMessage(t, r.content(), t.getUser(), SenderType.CUSTOMER, false);
    }

    @Override
    public SupportTicketResponse assignTicket(Long actorId, Long ticketId, AssignmentRequest r) {
        SupportTicket t = requireLocked(ticketId);
        User agent = userRepository.findById(r.agentUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Agent user not found"));
        for (SupportAssignment old : assignmentRepository.findByTicket_SupportTicketIdOrderByAssignedAtDesc(ticketId)) {
            if (old.getAssignmentStatus() == AssignmentStatus.ASSIGNED
                    || old.getAssignmentStatus() == AssignmentStatus.ACCEPTED
                    || old.getAssignmentStatus() == AssignmentStatus.IN_PROGRESS) {
                old.setAssignmentStatus(AssignmentStatus.REASSIGNED);
                old.setCompletedAt(LocalDateTime.now());
            }
        }
        SupportAssignment a = new SupportAssignment();
        a.setTicket(t);
        a.setAssignedTo(agent);
        a.setAssignedBy(userRepository.findById(actorId).orElse(null));
        a.setAssignmentNotes(r.notes());
        a.setAssignedAt(LocalDateTime.now());
        a.setAssignmentStatus(AssignmentStatus.ASSIGNED);
        assignmentRepository.save(a);
        TicketStatus previousStatus = t.getStatus(); // Capture the prior status
        t.setStatus(TicketStatus.ASSIGNED);
        statusHistoryRepository.save(history(t, previousStatus, TicketStatus.ASSIGNED,
                userRepository.findById(actorId).orElse(null), r.notes()));
        return mapTicket(t);
    }

    @Override
    @Transactional(readOnly = true)
    public SupportPagedResponse<SupportTicketResponse> listAgentTickets(Long agentId, Pageable pageable) {
        Collection<AssignmentStatus> active = List.of(AssignmentStatus.ASSIGNED, AssignmentStatus.ACCEPTED,
                AssignmentStatus.IN_PROGRESS);
        Page<SupportAssignment> p = assignmentRepository.findByAssignedTo_UserIdAndAssignmentStatusIn(agentId, active,
                pageable);
        Page<SupportTicket> tp = p.map(SupportAssignment::getTicket);
        return paged(tp.map(this::mapTicket));
    }

    @Override
    @Transactional(readOnly = true)
    public SupportPagedResponse<SupportTicketResponse> listAdminTickets(TicketStatus status, TicketPriority priority,
            Long categoryId, LocalDateTime from, LocalDateTime to, Pageable pageable) {
        Specification<SupportTicket> spec = Specification.where(SupportTicketSpecifications.status(status))
                .and(SupportTicketSpecifications.priority(priority))
                .and(SupportTicketSpecifications.category(categoryId))
                .and(SupportTicketSpecifications.createdFrom(from)).and(SupportTicketSpecifications.createdTo(to));
        return paged(ticketRepository.findAll(spec, pageable).map(this::mapTicket));
    }

    @Override
    public SupportTicketResponse updateStatus(Long actorId, Long ticketId, StatusUpdateRequest r) {
        SupportTicket t = requireLocked(ticketId);
        TicketStatus previous = t.getStatus();
        validateTransition(previous, r.status());
        t.setStatus(r.status());
        if (r.status() == TicketStatus.RESOLVED) {
            t.setResolvedAt(LocalDateTime.now());
        }
        if (r.status() == TicketStatus.CLOSED) {
            t.setClosedAt(LocalDateTime.now());
        }
        if (r.status() == TicketStatus.REOPENED) {
            t.setResolvedAt(null);
            t.setClosedAt(null);
        }
        statusHistoryRepository
                .save(history(t, previous, r.status(), userRepository.findById(actorId).orElse(null), r.reason()));
        return mapTicket(ticketRepository.save(t));
    }

    @Override
    public SupportMessageResponse addAgentMessage(Long actorId, Long ticketId, CreateMessageRequest r,
            boolean internal) {
        SupportTicket t = requireTicket(ticketId);
        requireAgentOrAssignment(actorId, t);
        if (internal)
            throw new SupportException("Use the internal notes endpoint for private notes");
        return addMessage(t, r.content(), userRepository.findById(actorId).orElse(null), SenderType.SUPPORT_AGENT,
                false);
    }

    @Override
    public Object addInternalNote(Long actorId, Long ticketId, InternalNoteRequest r) {
        SupportTicket t = requireTicket(ticketId);
        requireAgentOrAssignment(actorId, t);
        SupportInternalNote n = new SupportInternalNote();
        n.setTicket(t);
        n.setCreatedBy(userRepository.findById(actorId).orElseThrow());
        n.setNoteType(r.noteType());
        n.setNoteContent(r.content().trim());
        n.setImportant(r.important());
        internalNoteRepository.save(n);
        return mapInternalNote(n);
    }

    @Override
    public Object addAttachment(Long actorId, Long ticketId, AttachmentMetadataRequest r) {
        SupportTicket t = requireTicket(ticketId);
        requireOwnerOrAssignedAgent(actorId, t);
        if (r.fileSizeBytes() == null || r.fileSizeBytes() > 25L * 1024 * 1024)
            throw new SupportException("Attachment size must be greater than zero and at most 25 MB");
        if (r.mimeType().startsWith("application/x-msdownload") || r.mimeType().startsWith("application/octet-stream"))
            throw new SupportException("Unsupported attachment MIME type");
        SupportAttachment a = new SupportAttachment();
        a.setTicket(t);
        a.setUploadedBy(userRepository.findById(actorId).orElse(null));
        a.setAttachmentType(r.attachmentType());
        a.setOriginalFileName(r.originalFileName());
        a.setStorageObjectKey(r.storageObjectKey());
        a.setMimeType(r.mimeType());
        a.setFileSizeBytes(r.fileSizeBytes());
        a.setDescription(r.description());
        if (r.messageId() != null) {
            messageRepository.findById(r.messageId()).ifPresent(m -> {
                if (!m.getTicket().getSupportTicketId().equals(ticketId))
                    throw new SupportException("Message does not belong to ticket");
                a.setMessage(m);
            });
        }
        return mapAttachment(attachmentRepository.save(a));
    }

    @Override
    @Transactional(readOnly = true)
    public Object getAttachmentMetadata(Long ticketId, Pageable pageable) {
        requireTicket(ticketId);
        return paged(attachmentRepository.findByTicket_SupportTicketIdOrderByUploadedAtDesc(ticketId, pageable));
    }

    @Override
    public Object escalateTicket(Long actorId, Long ticketId, EscalationRequest r) {
        SupportTicket t = requireTicket(ticketId);
        requireAgentOrAssignment(actorId, t);
        User to = userRepository.findById(r.escalatedToUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Escalation recipient not found"));
        SupportEscalation e = new SupportEscalation();
        e.setTicket(t);
        e.setEscalatedBy(userRepository.findById(actorId).orElse(null));
        e.setEscalatedTo(to);
        e.setEscalationLevel(r.level().byteValue());
        e.setEscalationReason(r.reason());
        e.setEscalationStatus(EscalationStatus.PENDING);
        e.setEscalatedAt(LocalDateTime.now());
        escalationRepository.save(e);
        return mapEscalation(e);
    }

    @Override
    @Transactional(readOnly = true)
    public Object listEscalations(Long ticketId, Pageable pageable) {
        requireTicket(ticketId);
        return paged(escalationRepository.findByTicket_SupportTicketIdOrderByEscalatedAtDesc(ticketId, pageable));
    }

    @Override
    public SupportSurveyResponse submitSurvey(Long customerId, Long ticketId, SurveyRequest r) {
        SupportTicket t = requireTicket(ticketId);
        requireOwner(t, customerId);
        if (t.getStatus() != TicketStatus.RESOLVED && t.getStatus() != TicketStatus.CLOSED)
            throw new SupportException("Feedback is only available for resolved or closed tickets");
        if (surveyRepository.findByTicket_SupportTicketId(ticketId).isPresent())
            throw new SupportException("Feedback has already been submitted");
        SupportSatisfactionSurvey s = new SupportSatisfactionSurvey();
        s.setTicket(t);
        s.setUser(t.getUser());
        s.setOverallRating(r.overallRating() == null ? null : r.overallRating().byteValue());
        s.setAgentSatisfactionRating(r.agentSatisfactionRating() == null ? null : r.agentSatisfactionRating().byteValue());
        s.setResolutionSatisfactionRating(r.resolutionSatisfactionRating() == null ? null : r.resolutionSatisfactionRating().byteValue());
        s.setResponseTimeRating(r.responseTimeRating() == null ? null : r.responseTimeRating().byteValue());
        s.setCustomerFeedback(r.customerFeedback());
        s.setWouldRecommend(r.wouldRecommend());
        surveyRepository.save(s);
        return mapSurvey(s);
    }

    @Override
    @Transactional(readOnly = true)
    public SupportReportResponse report() {
        Map<String, Long> status = new LinkedHashMap<>(), category = new LinkedHashMap<>(),
                priority = new LinkedHashMap<>();
        ticketRepository.countByStatusGrouped()
                .forEach(row -> status.put(String.valueOf(row[0]), ((Number) row[1]).longValue()));
        ticketRepository.countByCategoryGrouped()
                .forEach(row -> category.put(String.valueOf(row[0]), ((Number) row[1]).longValue()));
        ticketRepository.countByPriorityGrouped()
                .forEach(row -> priority.put(String.valueOf(row[0]), ((Number) row[1]).longValue()));
        long open = ticketRepository.countByStatus(TicketStatus.OPEN)
                + ticketRepository.countByStatus(TicketStatus.ASSIGNED)
                + ticketRepository.countByStatus(TicketStatus.IN_PROGRESS)
                + ticketRepository.countByStatus(TicketStatus.WAITING_FOR_CUSTOMER)
                + ticketRepository.countByStatus(TicketStatus.WAITING_FOR_INTERNAL_TEAM)
                + ticketRepository.countByStatus(TicketStatus.REOPENED);
        long overdue = 0;
        for (SupportTicket t : ticketRepository.findAll()) {
            if (isOverdue(t))
                overdue++;
        }
        long resolved = ticketRepository.countByStatus(TicketStatus.RESOLVED)
                + ticketRepository.countByStatus(TicketStatus.CLOSED);
        return new SupportReportResponse(ticketRepository.count(), status, category, priority, open, overdue, resolved);
    }

    @Override
    @Transactional(readOnly = true)
    public SupportSlaStatusResponse slaStatus(Long ticketId) {
        SupportTicket t = requireTicket(ticketId);
        SupportSlaPolicy p = slaRepository.findFirstActivePolicyByPriority(t.getPriority(), LocalDateTime.now())
                .orElse(null);
        if (p == null)
            return new SupportSlaStatusResponse(false, null, null, false, false, isOverdue(t));
        LocalDateTime responseDeadline = t.getCreatedAt().plusMinutes(p.getFirstResponseTimeMinutes());
        LocalDateTime resolutionDeadline = t.getCreatedAt().plusMinutes(p.getResolutionTimeMinutes());
        boolean responseMet = t.getFirstResponseAt() != null
                && t.getFirstResponseAt().isBefore(responseDeadline.plusNanos(1));
        boolean resolutionMet = t.getResolvedAt() != null
                && t.getResolvedAt().isBefore(resolutionDeadline.plusNanos(1));
        return new SupportSlaStatusResponse(true, responseDeadline, resolutionDeadline,
                responseMet, resolutionMet, isOverdue(t));
    }

    private SupportMessageResponse addMessage(SupportTicket t, String content, User sender, SenderType type,
            boolean internal) {
        SupportMessage m = new SupportMessage();
        m.setTicket(t);
        m.setSender(sender);
        m.setSenderType(type);
        m.setMessageType(MessageType.TEXT);
        m.setContent(content.trim());
        m.setInternal(internal);
        if (type == SenderType.SUPPORT_AGENT && t.getFirstResponseAt() == null)
            t.setFirstResponseAt(LocalDateTime.now());
        messageRepository.save(m);
        if (type == SenderType.SUPPORT_AGENT && t.getStatus() == TicketStatus.ASSIGNED)
            t.setStatus(TicketStatus.IN_PROGRESS);
        ticketRepository.save(t);
        return mapMessage(m);
    }

    private SupportTicket requireTicket(Long id) {
        return ticketRepository.findBySupportTicketId(id)
                .orElseThrow(() -> new ResourceNotFoundException("Support ticket not found"));
    }

    private SupportTicket requireLocked(Long id) {
        return ticketRepository.findWithLock(id)
                .orElseThrow(() -> new ResourceNotFoundException("Support ticket not found"));
    }

    private void requireOwner(SupportTicket t, Long userId) {
        if (!t.getUser().getUserId().equals(userId))
            throw new SupportException("Access denied: ticket belongs to another customer");
    }

    private void requireAgentOrAssignment(Long actorId, SupportTicket t) {
        Collection<AssignmentStatus> active = List.of(AssignmentStatus.ASSIGNED, AssignmentStatus.ACCEPTED,
                AssignmentStatus.IN_PROGRESS);
        boolean assigned = assignmentRepository.findByAssignedTo_UserIdAndAssignmentStatusIn(actorId, active).stream()
                .anyMatch(a -> a.getTicket().getSupportTicketId().equals(t.getSupportTicketId()));
        if (!assigned)
            throw new SupportException("Access denied: ticket is not assigned to this agent");
    }

    private void requireOwnerOrAssignedAgent(Long actorId, SupportTicket t) {
        if (t.getUser().getUserId().equals(actorId))
            return;
        requireAgentOrAssignment(actorId, t);
    }

    private void validateTransition(TicketStatus old, TicketStatus next) {
        if (old == next)
            return;
        if (old == TicketStatus.CLOSED && next != TicketStatus.REOPENED)
            throw new SupportException("A closed ticket can only be reopened");
        if (old == TicketStatus.CANCELLED)
            throw new SupportException("A cancelled ticket cannot be changed");
        if (next == TicketStatus.REOPENED && (old != TicketStatus.RESOLVED && old != TicketStatus.CLOSED))
            throw new SupportException("Only resolved or closed tickets can be reopened");
    }

    private boolean isOverdue(SupportTicket t) {
        if (t.getStatus() == TicketStatus.RESOLVED || t.getStatus() == TicketStatus.CLOSED
                || t.getStatus() == TicketStatus.CANCELLED)
            return false;
        SupportSlaPolicy p = slaRepository.findFirstActivePolicyByPriority(t.getPriority(), LocalDateTime.now())
                .orElse(null);
        if (p == null)
            return false;
        if (t.getResolvedAt() == null)
            return t.getCreatedAt().plusMinutes(p.getResolutionTimeMinutes()).isBefore(LocalDateTime.now());
        return t.getResolvedAt().isAfter(t.getCreatedAt().plusMinutes(p.getResolutionTimeMinutes()));
    }

    private SupportStatusHistory history(SupportTicket t, TicketStatus previous, TicketStatus next, User actor,
            String reason) {
        SupportStatusHistory h = new SupportStatusHistory();
        h.setTicket(t);
        h.setPreviousStatus(previous);
        h.setNewStatus(next);
        h.setChangedBy(actor);
        h.setChangeReason(reason);
        h.setChangedAt(LocalDateTime.now());
        return h;
    }

    private SupportTicketResponse mapTicket(SupportTicket t) {
        return new SupportTicketResponse(t.getSupportTicketId(), t.getTicketNumber(),
                t.getUser().getUserId(),
                t.getCategory().getSupportCategoryId(), t.getCategory().getCategoryName(),
                t.getOrder() == null ? null : t.getOrder().getOrderId(),
                t.getMembership() == null ? null : t.getMembership().getMembershipId(), t.getSubject(),
                t.getDescription(), t.getStatus(), t.getPriority(), t.getSource(), t.getFirstResponseAt(),
                t.getResolvedAt(), t.getClosedAt(), t.getCreatedAt(), t.getUpdatedAt());
    }

    private SupportMessageResponse mapMessage(SupportMessage m) {
        String name = m.getSender() == null ? "System" : m.getSender().getFullName();
        return new SupportMessageResponse(m.getSupportMessageId(), m.getSenderType(), name, m.getMessageType(),
                m.getContent(), m.isInternal(), m.isRead(), m.getCreatedAt());
    }

    private SupportInternalNoteResponse mapInternalNote(SupportInternalNote n) {
        return new SupportInternalNoteResponse(n.getSupportInternalNoteId(), n.getNoteType(), n.getNoteContent(),
                n.isImportant(), n.getCreatedBy().getUserId(), n.getCreatedAt());
    }

    private SupportEscalationResponse mapEscalation(SupportEscalation e) {
        return new SupportEscalationResponse(e.getSupportEscalationId(),
                e.getEscalatedTo() == null ? null : e.getEscalatedTo().getUserId(),
                e.getEscalationLevel() == null ? null : e.getEscalationLevel().shortValue(), e.getEscalationReason(),
                e.getEscalationStatus(),
                e.getEscalatedAt(), e.getResolvedAt());
    }

    private SupportSurveyResponse mapSurvey(SupportSatisfactionSurvey s) {
        return new SupportSurveyResponse(s.getSupportSurveyId(),
                s.getOverallRating() == null ? null : s.getOverallRating().shortValue(),
                s.getAgentSatisfactionRating() == null ? null : s.getAgentSatisfactionRating().shortValue(),
                s.getResolutionSatisfactionRating() == null ? null : s.getResolutionSatisfactionRating().shortValue(),
                s.getResponseTimeRating() == null ? null : s.getResponseTimeRating().shortValue(),
                s.getCustomerFeedback(), s.getWouldRecommend(), s.getSubmittedAt());
    }

    private SupportAttachmentResponse mapAttachment(SupportAttachment a) {
        return new SupportAttachmentResponse(a.getSupportAttachmentId(), a.getAttachmentType(),
                a.getOriginalFileName(), a.getStorageObjectKey(), a.getMimeType(), a.getFileSizeBytes(),
                a.getDescription(), a.getUploadedAt());
    }

    private <T> SupportPagedResponse<T> paged(Page<T> p) {
        return new SupportPagedResponse<>(p.getContent(), p.getNumber(), p.getSize(), p.getTotalElements(),
                p.getTotalPages(), p.hasNext());
    }
}
