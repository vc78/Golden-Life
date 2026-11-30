package com.goldenlife.backend.modules.membership.service.impl;

import com.goldenlife.backend.common.exception.DuplicateResourceException;
import com.goldenlife.backend.modules.membership.constants.MembershipConstants;
import com.goldenlife.backend.modules.membership.dto.request.MembershipBenefitRequest;
import com.goldenlife.backend.modules.membership.dto.request.MembershipPlanRequest;
import com.goldenlife.backend.modules.membership.dto.request.PlanBenefitAttachRequest;
import com.goldenlife.backend.modules.membership.dto.response.MembershipBenefitResponse;
import com.goldenlife.backend.modules.membership.dto.response.MembershipPlanResponse;
import com.goldenlife.backend.modules.membership.entity.MembershipBenefit;
import com.goldenlife.backend.modules.membership.entity.MembershipPlan;
import com.goldenlife.backend.modules.membership.entity.MembershipPlanBenefit;
import com.goldenlife.backend.modules.membership.enums.BenefitLimitPeriod;
import com.goldenlife.backend.modules.membership.enums.MembershipType;
import com.goldenlife.backend.modules.membership.exception.MembershipBenefitUnavailableException;
import com.goldenlife.backend.modules.membership.exception.MembershipNotEligibleException;
import com.goldenlife.backend.modules.membership.exception.MembershipPlanNotFoundException;
import com.goldenlife.backend.modules.membership.mapper.MembershipMapper;
import com.goldenlife.backend.modules.membership.repository.MembershipBenefitRepository;
import com.goldenlife.backend.modules.membership.repository.MembershipPlanBenefitRepository;
import com.goldenlife.backend.modules.membership.repository.MembershipPlanRepository;
import com.goldenlife.backend.modules.membership.service.MembershipPlanService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.RoundingMode;
import java.util.List;

@Service
public class MembershipPlanServiceImpl implements MembershipPlanService {

    private final MembershipPlanRepository planRepository;
    private final MembershipBenefitRepository benefitRepository;
    private final MembershipPlanBenefitRepository planBenefitRepository;
    private final MembershipMapper mapper;

    public MembershipPlanServiceImpl(
            MembershipPlanRepository planRepository,
            MembershipBenefitRepository benefitRepository,
            MembershipPlanBenefitRepository planBenefitRepository,
            MembershipMapper mapper
    ) {
        this.planRepository = planRepository;
        this.benefitRepository = benefitRepository;
        this.planBenefitRepository = planBenefitRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<MembershipPlanResponse> getActivePlans() {
        return planRepository.findByActiveTrueOrderByDisplayOrderAscPlanNameAsc().stream()
                .map(p -> mapper.toPlanResponse(p, planBenefitRepository.findByMembershipPlan_MembershipPlanIdAndActiveTrue(p.getMembershipPlanId())))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public MembershipPlanResponse getActivePlan(Long planId) {
        MembershipPlan plan = planRepository.findById(planId)
                .orElseThrow(() -> new MembershipPlanNotFoundException("Membership plan not found with id: " + planId));
        if (!plan.isActive()) {
            throw new MembershipNotEligibleException("Membership plan is inactive: " + plan.getPlanCode());
        }
        return mapper.toPlanResponse(plan, planBenefitRepository.findByMembershipPlan_MembershipPlanIdAndActiveTrue(planId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<MembershipPlanResponse> getAllPlansForAdmin() {
        return planRepository.findAllByOrderByDisplayOrderAscPlanNameAsc().stream()
                .map(p -> mapper.toPlanResponse(p, planBenefitRepository.findByMembershipPlan_MembershipPlanId(p.getMembershipPlanId())))
                .toList();
    }

    @Override
    @Transactional
    public MembershipPlanResponse createPlan(MembershipPlanRequest request) {
        String code = request.planCode().trim().toUpperCase();
        if (planRepository.existsByPlanCodeIgnoreCase(code)) {
            throw new DuplicateResourceException("Membership plan code already exists: " + code);
        }
        validatePlanTypeAndValidity(request);

        MembershipPlan plan = new MembershipPlan();
        applyPlanFields(plan, code, request);
        MembershipPlan saved = planRepository.save(plan);
        return mapper.toPlanResponse(saved, List.of());
    }

    @Override
    @Transactional
    public MembershipPlanResponse updatePlan(Long planId, MembershipPlanRequest request) {
        MembershipPlan plan = planRepository.findById(planId)
                .orElseThrow(() -> new MembershipPlanNotFoundException("Membership plan not found with id: " + planId));
        String code = request.planCode().trim().toUpperCase();
        if (planRepository.existsByPlanCodeIgnoreCaseAndMembershipPlanIdNot(code, planId)) {
            throw new DuplicateResourceException("Membership plan code already exists: " + code);
        }
        validatePlanTypeAndValidity(request);

        applyPlanFields(plan, code, request);
        MembershipPlan saved = planRepository.save(plan);
        return mapper.toPlanResponse(saved, planBenefitRepository.findByMembershipPlan_MembershipPlanId(planId));
    }

    @Override
    @Transactional
    public MembershipBenefitResponse createBenefit(MembershipBenefitRequest request) {
        String code = request.benefitCode().trim().toUpperCase();
        if (benefitRepository.existsByBenefitCodeIgnoreCase(code)) {
            throw new DuplicateResourceException("Membership benefit code already exists: " + code);
        }
        MembershipBenefit benefit = new MembershipBenefit();
        benefit.setBenefitCode(code);
        benefit.setBenefitName(request.benefitName().trim());
        benefit.setBenefitCategory(request.benefitCategory());
        benefit.setBenefitDescription(trimToNull(request.benefitDescription()));
        benefit.setBenefitType(request.benefitType());
        benefit.setBenefitValue(request.benefitValue() != null ? request.benefitValue().setScale(2, RoundingMode.HALF_UP) : null);
        benefit.setCurrencyCode(request.currencyCode() != null ? request.currencyCode().trim().toUpperCase() : MembershipConstants.DEFAULT_CURRENCY);
        benefit.setTermsAndConditions(trimToNull(request.termsAndConditions()));
        benefit.setActive(request.active() == null || request.active());
        return mapper.toStandaloneBenefitResponse(benefitRepository.save(benefit));
    }

    @Override
    @Transactional
    public MembershipPlanResponse attachBenefitToPlan(Long planId, PlanBenefitAttachRequest request) {
        MembershipPlan plan = planRepository.findById(planId)
                .orElseThrow(() -> new MembershipPlanNotFoundException("Membership plan not found with id: " + planId));
        MembershipBenefit benefit = benefitRepository.findById(request.benefitId())
                .orElseThrow(() -> new MembershipBenefitUnavailableException("Membership benefit not found with id: " + request.benefitId()));

        MembershipPlanBenefit link = planBenefitRepository
                .findByMembershipPlan_MembershipPlanIdAndMembershipBenefit_MembershipBenefitId(planId, request.benefitId())
                .orElseGet(MembershipPlanBenefit::new);
        link.setMembershipPlan(plan);
        link.setMembershipBenefit(benefit);
        link.setBenefitLimit(request.benefitLimit());
        link.setBenefitLimitPeriod(request.benefitLimitPeriod() != null ? request.benefitLimitPeriod() : BenefitLimitPeriod.UNLIMITED);
        link.setMandatory(request.mandatory() == null || request.mandatory());
        link.setActive(request.active() == null || request.active());
        link.setEligibilityConditions(trimToNull(request.eligibilityConditions()));
        planBenefitRepository.save(link);

        return mapper.toPlanResponse(plan, planBenefitRepository.findByMembershipPlan_MembershipPlanId(planId));
    }

    private void validatePlanTypeAndValidity(MembershipPlanRequest request) {
        if (request.membershipType() == MembershipType.TIME_BASED && request.validityDays() == null) {
            throw new MembershipNotEligibleException("TIME_BASED membership plans require validityDays");
        }
        if (Boolean.TRUE.equals(request.renewable()) && request.membershipType() != MembershipType.TIME_BASED) {
            throw new MembershipNotEligibleException("Only TIME_BASED plans can be marked renewable");
        }
    }

    private void applyPlanFields(MembershipPlan plan, String code, MembershipPlanRequest request) {
        plan.setPlanCode(code);
        plan.setPlanName(request.planName().trim());
        plan.setPlanDescription(trimToNull(request.planDescription()));
        plan.setMembershipFee(request.membershipFee().setScale(2, RoundingMode.HALF_UP));
        plan.setCurrencyCode(request.currencyCode() != null ? request.currencyCode().trim().toUpperCase() : MembershipConstants.DEFAULT_CURRENCY);
        plan.setValidityDays(request.validityDays());
        plan.setMembershipType(request.membershipType());
        plan.setRenewable(Boolean.TRUE.equals(request.renewable()));
        plan.setActive(request.active() == null || request.active());
        plan.setDisplayOrder(request.displayOrder() != null ? request.displayOrder() : 0);
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
