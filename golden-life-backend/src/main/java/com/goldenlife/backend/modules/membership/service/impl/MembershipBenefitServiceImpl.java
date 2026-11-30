package com.goldenlife.backend.modules.membership.service.impl;

import com.goldenlife.backend.modules.membership.constants.MembershipConstants;
import com.goldenlife.backend.modules.membership.dto.request.BenefitUsageRequest;
import com.goldenlife.backend.modules.membership.dto.response.BenefitUsageResponse;
import com.goldenlife.backend.modules.membership.dto.response.MembershipBenefitResponse;
import com.goldenlife.backend.modules.membership.eligibility.MembershipEligibilityService;
import com.goldenlife.backend.modules.membership.entity.CustomerMembership;
import com.goldenlife.backend.modules.membership.entity.MembershipBenefitUsage;
import com.goldenlife.backend.modules.membership.entity.MembershipPlanBenefit;
import com.goldenlife.backend.modules.membership.enums.BenefitUsageStatus;
import com.goldenlife.backend.modules.membership.enums.MembershipStatus;
import com.goldenlife.backend.modules.membership.exception.MembershipBenefitUnavailableException;
import com.goldenlife.backend.modules.membership.exception.MembershipNotFoundException;
import com.goldenlife.backend.modules.membership.mapper.MembershipMapper;
import com.goldenlife.backend.modules.membership.repository.CustomerMembershipRepository;
import com.goldenlife.backend.modules.membership.repository.MembershipBenefitUsageRepository;
import com.goldenlife.backend.modules.membership.repository.MembershipPlanBenefitRepository;
import com.goldenlife.backend.modules.membership.service.MembershipBenefitService;
import com.goldenlife.backend.modules.membership.validation.MembershipReferenceGenerator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class MembershipBenefitServiceImpl implements MembershipBenefitService {

    private final CustomerMembershipRepository membershipRepository;
    private final MembershipPlanBenefitRepository planBenefitRepository;
    private final MembershipBenefitUsageRepository usageRepository;
    private final MembershipEligibilityService eligibilityService;
    private final MembershipMapper mapper;

    public MembershipBenefitServiceImpl(
            CustomerMembershipRepository membershipRepository,
            MembershipPlanBenefitRepository planBenefitRepository,
            MembershipBenefitUsageRepository usageRepository,
            MembershipEligibilityService eligibilityService,
            MembershipMapper mapper
    ) {
        this.membershipRepository = membershipRepository;
        this.planBenefitRepository = planBenefitRepository;
        this.usageRepository = usageRepository;
        this.eligibilityService = eligibilityService;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<MembershipBenefitResponse> getMyActiveBenefits(Long authenticatedUserId) {
        CustomerMembership membership = membershipRepository
                .findFirstByUser_UserIdAndMembershipStatusOrderByCreatedAtDesc(authenticatedUserId, MembershipStatus.ACTIVE)
                .orElseThrow(() -> new MembershipNotFoundException("No active membership found for customer"));
        return planBenefitRepository
                .findByMembershipPlan_MembershipPlanIdAndActiveTrue(membership.getMembershipPlan().getMembershipPlanId())
                .stream()
                .filter(pb -> pb.getMembershipBenefit().isActive())
                .map(mapper::toBenefitResponse)
                .toList();
    }

    @Override
    @Transactional
    public BenefitUsageResponse recordBenefitUsage(Long authenticatedUserId, BenefitUsageRequest request) {
        CustomerMembership membership = membershipRepository
                .findFirstByUser_UserIdAndMembershipStatusOrderByCreatedAtDesc(authenticatedUserId, MembershipStatus.ACTIVE)
                .orElseThrow(() -> new MembershipNotFoundException("No active membership found for customer"));
        membership = membershipRepository.findWithLockByMembershipId(membership.getMembershipId())
                .orElseThrow(() -> new MembershipNotFoundException("Membership not found"));

        MembershipPlanBenefit planBenefit = planBenefitRepository
                .findByMembershipPlan_MembershipPlanIdAndMembershipBenefit_MembershipBenefitId(
                        membership.getMembershipPlan().getMembershipPlanId(),
                        request.benefitId()
                )
                .orElseThrow(() -> new MembershipBenefitUnavailableException(
                        "Requested benefit is not part of your membership plan"
                ));

        eligibilityService.validateBenefitUsageEligibility(membership, planBenefit);

        MembershipBenefitUsage usage = new MembershipBenefitUsage();
        usage.setCustomerMembership(membership);
        usage.setMembershipBenefit(planBenefit.getMembershipBenefit());
        usage.setUser(membership.getUser());
        usage.setUsageReference(MembershipReferenceGenerator.generate("GL-USE"));
        usage.setUsageStatus(BenefitUsageStatus.REQUESTED);
        usage.setServiceDescription(request.serviceDescription() != null ? request.serviceDescription().trim() : null);
        usage.setBenefitValue(request.benefitValue() != null ? request.benefitValue().setScale(2, RoundingMode.HALF_UP) : null);
        usage.setCurrencyCode(MembershipConstants.DEFAULT_CURRENCY);
        usage.setServiceNotes(request.serviceNotes() != null ? request.serviceNotes().trim() : null);
        usage.setRequestedAt(LocalDateTime.now());

        return mapper.toUsageResponse(usageRepository.save(usage));
    }

    @Override
    @Transactional(readOnly = true)
    public List<BenefitUsageResponse> getMyBenefitUsageHistory(Long authenticatedUserId) {
        CustomerMembership membership = membershipRepository.findFirstByUser_UserIdOrderByCreatedAtDesc(authenticatedUserId)
                .orElseThrow(() -> new MembershipNotFoundException("No membership found for customer"));
        return usageRepository.findByCustomerMembership_MembershipIdOrderByRequestedAtDesc(membership.getMembershipId())
                .stream()
                .map(mapper::toUsageResponse)
                .toList();
    }
}
