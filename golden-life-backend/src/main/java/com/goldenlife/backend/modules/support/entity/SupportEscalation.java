package com.goldenlife.backend.modules.support.entity;

import com.goldenlife.backend.modules.support.enums.EscalationStatus;
import com.goldenlife.backend.modules.user.entity.User;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "support_escalations")
public class SupportEscalation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "support_escalation_id")
    private Long supportEscalationId;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "support_ticket_id", nullable = false)
    private SupportTicket ticket;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "escalated_by")
    private User escalatedBy;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "escalated_to", nullable = false)
    private User escalatedTo;
    @Column(name = "escalation_level", nullable = false)
    private Byte escalationLevel = 1;
    @Column(name = "escalation_reason", nullable = false, length = 1000)
    private String escalationReason;
    @Enumerated(EnumType.STRING)
    @Column(name = "escalation_status", nullable = false)
    private EscalationStatus escalationStatus = EscalationStatus.PENDING;
    @Column(name = "escalated_at", nullable = false)
    private LocalDateTime escalatedAt;
    @Column(name = "acknowledged_at")
    private LocalDateTime acknowledgedAt;
    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;
    @Column(name = "resolution_notes", length = 2000)
    private String resolutionNotes;
    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    public Long getSupportEscalationId() {
        return supportEscalationId;
    }

    public SupportTicket getTicket() {
        return ticket;
    }

    public void setTicket(SupportTicket v) {
        ticket = v;
    }

    public User getEscalatedBy() {
        return escalatedBy;
    }

    public void setEscalatedBy(User v) {
        escalatedBy = v;
    }

    public User getEscalatedTo() {
        return escalatedTo;
    }

    public void setEscalatedTo(User v) {
        escalatedTo = v;
    }

    public Byte getEscalationLevel() {
        return escalationLevel;
    }

    public void setEscalationLevel(Byte v) {
        escalationLevel = v;
    }

    public String getEscalationReason() {
        return escalationReason;
    }

    public void setEscalationReason(String v) {
        escalationReason = v;
    }

    public EscalationStatus getEscalationStatus() {
        return escalationStatus;
    }

    public void setEscalationStatus(EscalationStatus v) {
        escalationStatus = v;
    }

    public LocalDateTime getEscalatedAt() {
        return escalatedAt;
    }

    public void setEscalatedAt(LocalDateTime v) {
        escalatedAt = v;
    }

    public LocalDateTime getResolvedAt() {
        return resolvedAt;
    }

    public void setResolvedAt(LocalDateTime v) {
        resolvedAt = v;
    }

    public String getResolutionNotes() {
        return resolutionNotes;
    }

    public void setResolutionNotes(String v) {
        resolutionNotes = v;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
