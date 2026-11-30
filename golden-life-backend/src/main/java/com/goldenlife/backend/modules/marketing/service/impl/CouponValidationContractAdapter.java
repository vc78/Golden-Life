package com.goldenlife.backend.modules.marketing.service.impl;

import com.goldenlife.backend.integration.contract.marketing.CouponValidationContract;
import com.goldenlife.backend.modules.marketing.eligibility.EligibilityContext;
import com.goldenlife.backend.modules.marketing.eligibility.EligibilityResult;
import com.goldenlife.backend.modules.marketing.eligibility.PromotionEligibilityEngine;
import com.goldenlife.backend.modules.marketing.entity.CouponCode;
import com.goldenlife.backend.modules.marketing.repository.CouponCodeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class CouponValidationContractAdapter implements CouponValidationContract {

    private final CouponCodeRepository couponCodeRepository;
    private final PromotionEligibilityEngine eligibilityEngine;

    public CouponValidationContractAdapter(
            CouponCodeRepository couponCodeRepository,
            PromotionEligibilityEngine eligibilityEngine
    ) {
        this.couponCodeRepository = couponCodeRepository;
        this.eligibilityEngine = eligibilityEngine;
    }

    @Override
    @Transactional(readOnly = true)
    public CouponValidationResult validate(CouponValidationRequest request) {
        Optional<CouponCode> couponOpt = couponCodeRepository.findById(request.couponId());
        if (couponOpt.isEmpty()) {
            return new CouponValidationResult(false, BigDecimal.ZERO, "COUPON_NOT_FOUND");
        }
        EligibilityContext ctx = new EligibilityContext(
                request.customerId(),
                request.subtotal(),
                List.of(),
                List.of(),
                false,
                false
        );
        EligibilityResult result = eligibilityEngine.evaluate(couponOpt.get(), ctx);
        if (!result.eligible()) {
            return new CouponValidationResult(false, BigDecimal.ZERO, result.rejectionReason());
        }
        return new CouponValidationResult(true, result.calculatedDiscountAmount(), null);
    }
}
