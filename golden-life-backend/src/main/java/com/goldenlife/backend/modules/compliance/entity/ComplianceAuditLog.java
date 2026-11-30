package com.goldenlife.backend.modules.compliance.entity;

import com.goldenlife.backend.modules.compliance.enums.ComplianceAuditActionType;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "compliance_audit_logs")
public class ComplianceAuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "compliance_audit_log_id")
    private Long complianceAuditLogId;

    @Column(name = "audit_reference", nullable = false, length = 100, unique = true)
    private String auditReference;

    @Enumerated(EnumType.STRING)
    @Column(name = "action_type", nullable = false)
    private ComplianceAuditActionType actionType;

    @Column(name = "action_description", columnDefinition = "text")
    private String actionDescription;

    @Column(name = "performed_by")
    private Long performedBy;

    @Column(name = "occurred_at", nullable = false)
    private LocalDateTime occurredAt;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    public Long getComplianceAuditLogId() { return complianceAuditLogId; }
    public String getAuditReference() { return auditReference; }
    public void setAuditReference(String auditReference) { this.auditReference = auditReference; }
    public ComplianceAuditActionType getActionType() { return actionType; }
    public void setActionType(ComplianceAuditActionType actionType) { this.actionType = actionType; }
    public String getActionDescription() { return actionDescription; }
    public void setActionDescription(String actionDescription) { this.actionDescription = actionDescription; }
    public Long getPerformedBy() { return performedBy; }
    public void setPerformedBy(Long performedBy) { this.performedBy = performedBy; }
    public LocalDateTime getOccurredAt() { return occurredAt; }
    public void setOccurredAt(LocalDateTime occurredAt) { this.occurredAt = occurredAt; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
