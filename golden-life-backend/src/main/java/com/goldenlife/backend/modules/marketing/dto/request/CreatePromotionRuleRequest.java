package com.goldenlife.backend.modules.marketing.dto.request;

import com.goldenlife.backend.modules.marketing.enums.PromotionRuleType;
import com.goldenlife.backend.modules.marketing.enums.ComparisonOperator;
import jakarta.validation.constraints.*;

import java.util.Map;

public record CreatePromotionRuleRequest(
        @NotNull Long promotionId,
        @NotBlank @Size(max = 150) String ruleName,
        @NotNull PromotionRuleType ruleType,
        @NotNull ComparisonOperator comparisonOperator,
        @NotNull Map<String, Object> ruleValue,
        boolean isMandatory
) {}
