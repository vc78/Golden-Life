package com.goldenlife.backend.modules.membership.entity;

import com.goldenlife.backend.modules.membership.enums.MembershipStatus;
import com.goldenlife.backend.modules.user.entity.User;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "membership_status_history")
public class MembershipStatusHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "status_history_id")
    private Long statusHistoryId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "membership_id", nullable = false)
    private CustomerMembership customerMembership;

    @Enumerated(EnumType.STRING)
    @Column(name = "previous_status")
    private MembershipStatus previousStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "new_status", nullable = false)
    private MembershipStatus newStatus;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "changed_by")
    private User changedBy;

    @Column(name = "change_reason", length = 1000)
    private String changeReason;

    @Column(name = "changed_at", insertable = false, updatable = false)
    private LocalDateTime changedAt;

    public MembershipStatusHistory() {
    }

    public Long getStatusHistoryId() {
        return statusHistoryId;
    }

    public CustomerMembership getCustomerMembership() {
        return customerMembership;
    }

    public void setCustomerMembership(CustomerMembership customerMembership) {
        this.customerMembership = customerMembership;
    }

    public MembershipStatus getPreviousStatus() {
        return previousStatus;
    }

    public void setPreviousStatus(MembershipStatus previousStatus) {
        this.previousStatus = previousStatus;
    }

    public MembershipStatus getNewStatus() {
        return newStatus;
    }

    public void setNewStatus(MembershipStatus newStatus) {
        this.newStatus = newStatus;
    }

    public User getChangedBy() {
        return changedBy;
    }

    public void setChangedBy(User changedBy) {
        this.changedBy = changedBy;
    }

    public String getChangeReason() {
        return changeReason;
    }

    public void setChangeReason(String changeReason) {
        this.changeReason = changeReason;
    }

    public LocalDateTime getChangedAt() {
        return changedAt;
    }
}
