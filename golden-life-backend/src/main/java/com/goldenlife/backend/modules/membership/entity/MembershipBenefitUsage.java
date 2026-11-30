package com.goldenlife.backend.modules.membership.entity;

import com.goldenlife.backend.modules.membership.constants.MembershipConstants;
import com.goldenlife.backend.modules.membership.enums.BenefitUsageStatus;
import com.goldenlife.backend.modules.user.entity.User;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "membership_benefit_usage")
public class MembershipBenefitUsage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "benefit_usage_id")
    private Long benefitUsageId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "membership_id", nullable = false)
    private CustomerMembership customerMembership;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "membership_benefit_id", nullable = false)
    private MembershipBenefit membershipBenefit;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "usage_reference", nullable = false, length = 100, unique = true)
    private String usageReference;

    @Enumerated(EnumType.STRING)
    @Column(name = "usage_status", nullable = false)
    private BenefitUsageStatus usageStatus = BenefitUsageStatus.REQUESTED;

    @Column(name = "service_description", columnDefinition = "text")
    private String serviceDescription;

    @Column(name = "benefit_value", precision = 12, scale = 2)
    private BigDecimal benefitValue;

    @Column(name = "currency_code", nullable = false, columnDefinition = "char(3)")
    private String currencyCode = MembershipConstants.DEFAULT_CURRENCY;

    @Column(name = "requested_at", nullable = false)
    private LocalDateTime requestedAt = LocalDateTime.now();

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "handled_by")
    private User handledBy;

    @Column(name = "service_notes", length = 2000)
    private String serviceNotes;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    public MembershipBenefitUsage() {
    }

    public Long getBenefitUsageId() {
        return benefitUsageId;
    }

    public CustomerMembership getCustomerMembership() {
        return customerMembership;
    }

    public void setCustomerMembership(CustomerMembership customerMembership) {
        this.customerMembership = customerMembership;
    }

    public MembershipBenefit getMembershipBenefit() {
        return membershipBenefit;
    }

    public void setMembershipBenefit(MembershipBenefit membershipBenefit) {
        this.membershipBenefit = membershipBenefit;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getUsageReference() {
        return usageReference;
    }

    public void setUsageReference(String usageReference) {
        this.usageReference = usageReference;
    }

    public BenefitUsageStatus getUsageStatus() {
        return usageStatus;
    }

    public void setUsageStatus(BenefitUsageStatus usageStatus) {
        this.usageStatus = usageStatus;
    }

    public String getServiceDescription() {
        return serviceDescription;
    }

    public void setServiceDescription(String serviceDescription) {
        this.serviceDescription = serviceDescription;
    }

    public BigDecimal getBenefitValue() {
        return benefitValue;
    }

    public void setBenefitValue(BigDecimal benefitValue) {
        this.benefitValue = benefitValue;
    }

    public String getCurrencyCode() {
        return currencyCode;
    }

    public void setCurrencyCode(String currencyCode) {
        this.currencyCode = currencyCode;
    }

    public LocalDateTime getRequestedAt() {
        return requestedAt;
    }

    public void setRequestedAt(LocalDateTime requestedAt) {
        this.requestedAt = requestedAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }

    public User getHandledBy() {
        return handledBy;
    }

    public void setHandledBy(User handledBy) {
        this.handledBy = handledBy;
    }

    public String getServiceNotes() {
        return serviceNotes;
    }

    public void setServiceNotes(String serviceNotes) {
        this.serviceNotes = serviceNotes;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
