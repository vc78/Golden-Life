package com.goldenlife.backend.modules.order.entity;

import com.goldenlife.backend.modules.order.enums.CancellationCategory;
import com.goldenlife.backend.modules.order.enums.CancellationStatus;
import com.goldenlife.backend.modules.user.entity.User;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "order_cancellations")
public class OrderCancellation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "cancellation_id")
    private Long cancellationId;

    @Column(name = "cancellation_reference", nullable = false, length = 60, unique = true)
    private String cancellationReference;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private OrderEntity order;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "requested_by", nullable = false)
    private User requestedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approved_by")
    private User approvedBy;

    @Column(name = "cancellation_reason", nullable = false, length = 500)
    private String cancellationReason;

    @Enumerated(EnumType.STRING)
    @Column(name = "cancellation_category", nullable = false)
    private CancellationCategory cancellationCategory = CancellationCategory.CUSTOMER_REQUEST;

    @Enumerated(EnumType.STRING)
    @Column(name = "cancellation_status", nullable = false)
    private CancellationStatus cancellationStatus = CancellationStatus.REQUESTED;

    @Column(name = "refund_required", nullable = false)
    private boolean refundRequired = false;

    @Column(name = "requested_at", nullable = false)
    private LocalDateTime requestedAt = LocalDateTime.now();

    @Column(name = "reviewed_at")
    private LocalDateTime reviewedAt;

    @Column(name = "processed_at")
    private LocalDateTime processedAt;

    @Column(name = "admin_notes", length = 1000)
    private String adminNotes;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    public OrderCancellation() {
    }

    public Long getCancellationId() {
        return cancellationId;
    }

    public String getCancellationReference() {
        return cancellationReference;
    }

    public void setCancellationReference(String cancellationReference) {
        this.cancellationReference = cancellationReference;
    }

    public OrderEntity getOrder() {
        return order;
    }

    public void setOrder(OrderEntity order) {
        this.order = order;
    }

    public User getRequestedBy() {
        return requestedBy;
    }

    public void setRequestedBy(User requestedBy) {
        this.requestedBy = requestedBy;
    }

    public User getApprovedBy() {
        return approvedBy;
    }

    public void setApprovedBy(User approvedBy) {
        this.approvedBy = approvedBy;
    }

    public String getCancellationReason() {
        return cancellationReason;
    }

    public void setCancellationReason(String cancellationReason) {
        this.cancellationReason = cancellationReason;
    }

    public CancellationCategory getCancellationCategory() {
        return cancellationCategory;
    }

    public void setCancellationCategory(CancellationCategory cancellationCategory) {
        this.cancellationCategory = cancellationCategory;
    }

    public CancellationStatus getCancellationStatus() {
        return cancellationStatus;
    }

    public void setCancellationStatus(CancellationStatus cancellationStatus) {
        this.cancellationStatus = cancellationStatus;
    }

    public boolean isRefundRequired() {
        return refundRequired;
    }

    public void setRefundRequired(boolean refundRequired) {
        this.refundRequired = refundRequired;
    }

    public LocalDateTime getRequestedAt() {
        return requestedAt;
    }

    public void setRequestedAt(LocalDateTime requestedAt) {
        this.requestedAt = requestedAt;
    }

    public LocalDateTime getReviewedAt() {
        return reviewedAt;
    }

    public void setReviewedAt(LocalDateTime reviewedAt) {
        this.reviewedAt = reviewedAt;
    }

    public LocalDateTime getProcessedAt() {
        return processedAt;
    }

    public void setProcessedAt(LocalDateTime processedAt) {
        this.processedAt = processedAt;
    }

    public String getAdminNotes() {
        return adminNotes;
    }

    public void setAdminNotes(String adminNotes) {
        this.adminNotes = adminNotes;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
