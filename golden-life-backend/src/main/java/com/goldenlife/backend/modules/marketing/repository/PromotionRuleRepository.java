package com.goldenlife.backend.modules.marketing.repository;

import com.goldenlife.backend.modules.marketing.entity.PromotionRule;
import com.goldenlife.backend.modules.marketing.enums.PromotionRuleType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PromotionRuleRepository extends JpaRepository<PromotionRule, Long> {

    List<PromotionRule> findByPromotion_PromotionId(Long promotionId);

    List<PromotionRule> findByPromotion_PromotionIdAndIsActiveTrue(Long promotionId);

    List<PromotionRule> findByPromotion_PromotionIdAndRuleType(Long promotionId, PromotionRuleType ruleType);

    boolean existsByPromotion_PromotionIdAndRuleName(Long promotionId, String ruleName);
}
