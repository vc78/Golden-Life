package com.goldenlife.backend.modules.user.entity;

import com.goldenlife.backend.modules.user.enums.ConsentActionType;
import com.goldenlife.backend.modules.user.enums.ConsentStatus;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "consent_audit_logs")
public class ConsentAuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "consent_audit_log_id")
    private Long consentAuditLogId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "consent_record_id", nullable = false)
    private UserConsentRecord consentRecord;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "action_type", nullable = false)
    private ConsentActionType actionType;

    @Enumerated(EnumType.STRING)
    @Column(name = "previous_status")
    private ConsentStatus previousStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "new_status", nullable = false)
    private ConsentStatus newStatus;

    @Column(name = "change_reason", length = 1000)
    private String changeReason;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "changed_by")
    private User changedBy;

    @Column(name = "change_source", length = 100)
    private String changeSource;

    @Column(name = "changed_at", insertable = false, updatable = false)
    private LocalDateTime changedAt;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    public ConsentAuditLog() {
    }

    public Long getConsentAuditLogId() {
        return consentAuditLogId;
    }

    public UserConsentRecord getConsentRecord() {
        return consentRecord;
    }

    public void setConsentRecord(UserConsentRecord consentRecord) {
        this.consentRecord = consentRecord;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public ConsentActionType getActionType() {
        return actionType;
    }

    public void setActionType(ConsentActionType actionType) {
        this.actionType = actionType;
    }

    public ConsentStatus getPreviousStatus() {
        return previousStatus;
    }

    public void setPreviousStatus(ConsentStatus previousStatus) {
        this.previousStatus = previousStatus;
    }

    public ConsentStatus getNewStatus() {
        return newStatus;
    }

    public void setNewStatus(ConsentStatus newStatus) {
        this.newStatus = newStatus;
    }

    public String getChangeReason() {
        return changeReason;
    }

    public void setChangeReason(String changeReason) {
        this.changeReason = changeReason;
    }

    public User getChangedBy() {
        return changedBy;
    }

    public void setChangedBy(User changedBy) {
        this.changedBy = changedBy;
    }

    public String getChangeSource() {
        return changeSource;
    }

    public void setChangeSource(String changeSource) {
        this.changeSource = changeSource;
    }

    public LocalDateTime getChangedAt() {
        return changedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
