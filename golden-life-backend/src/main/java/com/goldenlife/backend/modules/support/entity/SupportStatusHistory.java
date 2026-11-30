package com.goldenlife.backend.modules.support.entity;

import com.goldenlife.backend.modules.support.enums.TicketStatus;
import com.goldenlife.backend.modules.user.entity.User;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "support_status_history")
public class SupportStatusHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "support_status_history_id")
    private Long supportStatusHistoryId;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "support_ticket_id", nullable = false)
    private SupportTicket ticket;
    @Enumerated(EnumType.STRING)
    @Column(name = "previous_status")
    private TicketStatus previousStatus;
    @Enumerated(EnumType.STRING)
    @Column(name = "new_status", nullable = false)
    private TicketStatus newStatus;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "changed_by")
    private User changedBy;
    @Column(name = "change_reason", length = 1000)
    private String changeReason;
    @Column(name = "changed_at", nullable = false)
    private LocalDateTime changedAt;

    public SupportTicket getTicket() {
        return ticket;
    }

    public void setTicket(SupportTicket v) {
        ticket = v;
    }

    public TicketStatus getPreviousStatus() {
        return previousStatus;
    }

    public void setPreviousStatus(TicketStatus v) {
        previousStatus = v;
    }

    public TicketStatus getNewStatus() {
        return newStatus;
    }

    public void setNewStatus(TicketStatus v) {
        newStatus = v;
    }

    public User getChangedBy() {
        return changedBy;
    }

    public void setChangedBy(User v) {
        changedBy = v;
    }

    public String getChangeReason() {
        return changeReason;
    }

    public void setChangeReason(String v) {
        changeReason = v;
    }

    public LocalDateTime getChangedAt() {
        return changedAt;
    }

    public void setChangedAt(LocalDateTime v) {
        changedAt = v;
    }

    public Long getSupportStatusHistoryId() {
        return supportStatusHistoryId;
    }
}
