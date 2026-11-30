package com.goldenlife.backend.modules.marketing.dto.response;

import com.goldenlife.backend.modules.marketing.enums.PromotionRuleType;
import com.goldenlife.backend.modules.marketing.enums.ComparisonOperator;

import java.time.LocalDateTime;
import java.util.Map;

public record PromotionRuleResponse(
        Long ruleId,
        Long promotionId,
        String ruleName,
        PromotionRuleType ruleType,
        ComparisonOperator comparisonOperator,
        Map<String, Object> ruleValue,
        boolean isMandatory,
        boolean isActive,
        LocalDateTime createdAt
) {}
