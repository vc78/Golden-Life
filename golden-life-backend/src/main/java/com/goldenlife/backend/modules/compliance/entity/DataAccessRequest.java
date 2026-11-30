package com.goldenlife.backend.modules.compliance.entity;

import com.goldenlife.backend.modules.compliance.enums.DataAccessRequestStatus;
import com.goldenlife.backend.modules.compliance.enums.DataAccessRequestType;
import com.goldenlife.backend.modules.compliance.enums.VerificationStatus;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "data_access_requests")
public class DataAccessRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "data_access_request_id")
    private Long dataAccessRequestId;

    @Column(name = "request_reference", nullable = false, length = 100, unique = true)
    private String requestReference;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Enumerated(EnumType.STRING)
    @Column(name = "request_type", nullable = false)
    private DataAccessRequestType requestType;

    @Column(name = "request_description", columnDefinition = "text")
    private String requestDescription;

    @Enumerated(EnumType.STRING)
    @Column(name = "verification_status", nullable = false)
    private VerificationStatus verificationStatus = VerificationStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(name = "request_status", nullable = false)
    private DataAccessRequestStatus requestStatus = DataAccessRequestStatus.SUBMITTED;

    @Column(name = "reviewed_by")
    private Long reviewedBy;

    @Column(name = "submitted_at", nullable = false)
    private LocalDateTime submittedAt;

    @Column(name = "reviewed_at")
    private LocalDateTime reviewedAt;

    @Column(name = "completion_due_date")
    private LocalDate completionDueDate;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "rejection_reason", length = 1000)
    private String rejectionReason;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    public Long getDataAccessRequestId() { return dataAccessRequestId; }
    public String getRequestReference() { return requestReference; }
    public void setRequestReference(String requestReference) { this.requestReference = requestReference; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public DataAccessRequestType getRequestType() { return requestType; }
    public void setRequestType(DataAccessRequestType requestType) { this.requestType = requestType; }
    public String getRequestDescription() { return requestDescription; }
    public void setRequestDescription(String requestDescription) { this.requestDescription = requestDescription; }
    public VerificationStatus getVerificationStatus() { return verificationStatus; }
    public void setVerificationStatus(VerificationStatus verificationStatus) { this.verificationStatus = verificationStatus; }
    public DataAccessRequestStatus getRequestStatus() { return requestStatus; }
    public void setRequestStatus(DataAccessRequestStatus requestStatus) { this.requestStatus = requestStatus; }
    public Long getReviewedBy() { return reviewedBy; }
    public void setReviewedBy(Long reviewedBy) { this.reviewedBy = reviewedBy; }
    public LocalDateTime getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(LocalDateTime submittedAt) { this.submittedAt = submittedAt; }
    public LocalDateTime getReviewedAt() { return reviewedAt; }
    public void setReviewedAt(LocalDateTime reviewedAt) { this.reviewedAt = reviewedAt; }
    public LocalDate getCompletionDueDate() { return completionDueDate; }
    public void setCompletionDueDate(LocalDate completionDueDate) { this.completionDueDate = completionDueDate; }
    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }
    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
