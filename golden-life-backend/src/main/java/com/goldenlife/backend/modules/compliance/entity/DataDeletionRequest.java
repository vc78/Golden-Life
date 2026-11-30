package com.goldenlife.backend.modules.compliance.entity;

import com.goldenlife.backend.modules.compliance.enums.DataDeletionRequestType;
import com.goldenlife.backend.modules.compliance.enums.DeletionRequestStatus;
import com.goldenlife.backend.modules.compliance.enums.VerificationStatus;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "data_deletion_requests")
public class DataDeletionRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "deletion_request_id")
    private Long deletionRequestId;

    @Column(name = "request_reference", nullable = false, length = 100, unique = true)
    private String requestReference;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Enumerated(EnumType.STRING)
    @Column(name = "request_type", nullable = false)
    private DataDeletionRequestType requestType;

    @Column(name = "request_reason", columnDefinition = "text")
    private String requestReason;

    @Enumerated(EnumType.STRING)
    @Column(name = "verification_status", nullable = false)
    private VerificationStatus verificationStatus = VerificationStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(name = "request_status", nullable = false)
    private DeletionRequestStatus requestStatus = DeletionRequestStatus.SUBMITTED;

    @Column(name = "legal_hold_applied", nullable = false)
    private boolean legalHoldApplied;

    @Column(name = "reviewed_by")
    private Long reviewedBy;

    @Column(name = "submitted_at", nullable = false)
    private LocalDateTime submittedAt;

    @Column(name = "reviewed_at")
    private LocalDateTime reviewedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "completion_notes", columnDefinition = "text")
    private String completionNotes;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    public Long getDeletionRequestId() { return deletionRequestId; }
    public String getRequestReference() { return requestReference; }
    public void setRequestReference(String requestReference) { this.requestReference = requestReference; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public DataDeletionRequestType getRequestType() { return requestType; }
    public void setRequestType(DataDeletionRequestType requestType) { this.requestType = requestType; }
    public String getRequestReason() { return requestReason; }
    public void setRequestReason(String requestReason) { this.requestReason = requestReason; }
    public VerificationStatus getVerificationStatus() { return verificationStatus; }
    public void setVerificationStatus(VerificationStatus verificationStatus) { this.verificationStatus = verificationStatus; }
    public DeletionRequestStatus getRequestStatus() { return requestStatus; }
    public void setRequestStatus(DeletionRequestStatus requestStatus) { this.requestStatus = requestStatus; }
    public boolean isLegalHoldApplied() { return legalHoldApplied; }
    public void setLegalHoldApplied(boolean legalHoldApplied) { this.legalHoldApplied = legalHoldApplied; }
    public Long getReviewedBy() { return reviewedBy; }
    public void setReviewedBy(Long reviewedBy) { this.reviewedBy = reviewedBy; }
    public LocalDateTime getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(LocalDateTime submittedAt) { this.submittedAt = submittedAt; }
    public LocalDateTime getReviewedAt() { return reviewedAt; }
    public void setReviewedAt(LocalDateTime reviewedAt) { this.reviewedAt = reviewedAt; }
    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }
    public String getCompletionNotes() { return completionNotes; }
    public void setCompletionNotes(String completionNotes) { this.completionNotes = completionNotes; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
