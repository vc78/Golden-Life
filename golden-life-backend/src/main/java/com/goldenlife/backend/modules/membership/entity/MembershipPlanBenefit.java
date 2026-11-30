package com.goldenlife.backend.modules.membership.entity;

import com.goldenlife.backend.modules.membership.enums.BenefitLimitPeriod;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "membership_plan_benefits")
public class MembershipPlanBenefit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "plan_benefit_id")
    private Long planBenefitId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "membership_plan_id", nullable = false)
    private MembershipPlan membershipPlan;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "membership_benefit_id", nullable = false)
    private MembershipBenefit membershipBenefit;

    @Column(name = "benefit_limit")
    private Integer benefitLimit;

    @Enumerated(EnumType.STRING)
    @Column(name = "benefit_limit_period", nullable = false)
    private BenefitLimitPeriod benefitLimitPeriod = BenefitLimitPeriod.UNLIMITED;

    @Column(name = "is_mandatory", nullable = false)
    private boolean mandatory = true;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    @Column(name = "eligibility_conditions", columnDefinition = "json")
    private String eligibilityConditions;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    public MembershipPlanBenefit() {
    }

    public Long getPlanBenefitId() {
        return planBenefitId;
    }

    public MembershipPlan getMembershipPlan() {
        return membershipPlan;
    }

    public void setMembershipPlan(MembershipPlan membershipPlan) {
        this.membershipPlan = membershipPlan;
    }

    public MembershipBenefit getMembershipBenefit() {
        return membershipBenefit;
    }

    public void setMembershipBenefit(MembershipBenefit membershipBenefit) {
        this.membershipBenefit = membershipBenefit;
    }

    public Integer getBenefitLimit() {
        return benefitLimit;
    }

    public void setBenefitLimit(Integer benefitLimit) {
        this.benefitLimit = benefitLimit;
    }

    public BenefitLimitPeriod getBenefitLimitPeriod() {
        return benefitLimitPeriod;
    }

    public void setBenefitLimitPeriod(BenefitLimitPeriod benefitLimitPeriod) {
        this.benefitLimitPeriod = benefitLimitPeriod;
    }

    public boolean isMandatory() {
        return mandatory;
    }

    public void setMandatory(boolean mandatory) {
        this.mandatory = mandatory;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public String getEligibilityConditions() {
        return eligibilityConditions;
    }

    public void setEligibilityConditions(String eligibilityConditions) {
        this.eligibilityConditions = eligibilityConditions;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
