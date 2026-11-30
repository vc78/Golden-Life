package com.goldenlife.backend.modules.membership.entity;

import com.goldenlife.backend.modules.membership.constants.MembershipConstants;
import com.goldenlife.backend.modules.membership.enums.BenefitCategory;
import com.goldenlife.backend.modules.membership.enums.BenefitType;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "membership_benefits")
public class MembershipBenefit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "membership_benefit_id")
    private Long membershipBenefitId;

    @Column(name = "benefit_code", nullable = false, length = 50, unique = true)
    private String benefitCode;

    @Column(name = "benefit_name", nullable = false, length = 150)
    private String benefitName;

    @Enumerated(EnumType.STRING)
    @Column(name = "benefit_category", nullable = false)
    private BenefitCategory benefitCategory;

    @Column(name = "benefit_description", columnDefinition = "text")
    private String benefitDescription;

    @Enumerated(EnumType.STRING)
    @Column(name = "benefit_type", nullable = false)
    private BenefitType benefitType;

    @Column(name = "benefit_value", precision = 12, scale = 2)
    private BigDecimal benefitValue;

    @Column(name = "currency_code", nullable = false, columnDefinition = "char(3)")
    private String currencyCode = MembershipConstants.DEFAULT_CURRENCY;

    @Column(name = "terms_and_conditions", columnDefinition = "text")
    private String termsAndConditions;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    public MembershipBenefit() {
    }

    public Long getMembershipBenefitId() {
        return membershipBenefitId;
    }

    public String getBenefitCode() {
        return benefitCode;
    }

    public void setBenefitCode(String benefitCode) {
        this.benefitCode = benefitCode;
    }

    public String getBenefitName() {
        return benefitName;
    }

    public void setBenefitName(String benefitName) {
        this.benefitName = benefitName;
    }

    public BenefitCategory getBenefitCategory() {
        return benefitCategory;
    }

    public void setBenefitCategory(BenefitCategory benefitCategory) {
        this.benefitCategory = benefitCategory;
    }

    public String getBenefitDescription() {
        return benefitDescription;
    }

    public void setBenefitDescription(String benefitDescription) {
        this.benefitDescription = benefitDescription;
    }

    public BenefitType getBenefitType() {
        return benefitType;
    }

    public void setBenefitType(BenefitType benefitType) {
        this.benefitType = benefitType;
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

    public String getTermsAndConditions() {
        return termsAndConditions;
    }

    public void setTermsAndConditions(String termsAndConditions) {
        this.termsAndConditions = termsAndConditions;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
