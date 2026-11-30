package com.goldenlife.backend.modules.marketing.entity;

import com.goldenlife.backend.modules.marketing.enums.ComparisonOperator;
import com.goldenlife.backend.modules.marketing.enums.PromotionRuleType;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.Map;

@Entity
@Table(name = "promotion_rules")
public class PromotionRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "promotion_rule_id")
    private Long promotionRuleId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "promotion_id", nullable = false)
    private Promotion promotion;

    @Column(name = "rule_name", nullable = false, length = 150)
    private String ruleName;

    @Enumerated(EnumType.STRING)
    @Column(name = "rule_type", nullable = false)
    private PromotionRuleType ruleType;

    @Enumerated(EnumType.STRING)
    @Column(name = "comparison_operator", nullable = false)
    private ComparisonOperator comparisonOperator = ComparisonOperator.EQUALS;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "rule_value", nullable = false, columnDefinition = "json")
    private Map<String, Object> ruleValue;

    @Column(name = "is_mandatory", nullable = false)
    private boolean isMandatory = true;

    @Column(name = "is_active", nullable = false)
    private boolean isActive = true;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    public PromotionRule() {}

    public Long getPromotionRuleId() { return promotionRuleId; }

    public Promotion getPromotion() { return promotion; }
    public void setPromotion(Promotion promotion) { this.promotion = promotion; }

    public String getRuleName() { return ruleName; }
    public void setRuleName(String ruleName) { this.ruleName = ruleName; }

    public PromotionRuleType getRuleType() { return ruleType; }
    public void setRuleType(PromotionRuleType ruleType) { this.ruleType = ruleType; }

    public ComparisonOperator getComparisonOperator() { return comparisonOperator; }
    public void setComparisonOperator(ComparisonOperator comparisonOperator) { this.comparisonOperator = comparisonOperator; }

    public Map<String, Object> getRuleValue() { return ruleValue; }
    public void setRuleValue(Map<String, Object> ruleValue) { this.ruleValue = ruleValue; }

    public boolean isMandatory() { return isMandatory; }
    public void setMandatory(boolean mandatory) { isMandatory = mandatory; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
