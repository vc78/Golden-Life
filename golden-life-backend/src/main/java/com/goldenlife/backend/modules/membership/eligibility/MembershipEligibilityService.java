package com.goldenlife.backend.modules.membership.eligibility;

import com.goldenlife.backend.modules.membership.entity.CustomerMembership;
import com.goldenlife.backend.modules.membership.entity.MembershipApplication;
import com.goldenlife.backend.modules.membership.entity.MembershipPlan;
import com.goldenlife.backend.modules.membership.entity.MembershipPlanBenefit;
import com.goldenlife.backend.modules.membership.enums.BenefitLimitPeriod;
import com.goldenlife.backend.modules.membership.enums.MembershipApplicationStatus;
import com.goldenlife.backend.modules.membership.enums.MembershipPaymentStatus;
import com.goldenlife.backend.modules.membership.enums.MembershipStatus;
import com.goldenlife.backend.modules.membership.exception.BenefitUsageLimitExceededException;
import com.goldenlife.backend.modules.membership.exception.MembershipAlreadyExistsException;
import com.goldenlife.backend.modules.membership.exception.MembershipBenefitUnavailableException;
import com.goldenlife.backend.modules.membership.exception.MembershipNotEligibleException;
import com.goldenlife.backend.modules.membership.exception.MembershipPaymentRequiredException;
import com.goldenlife.backend.modules.membership.repository.CustomerMembershipRepository;
import com.goldenlife.backend.modules.membership.repository.MembershipApplicationRepository;
import com.goldenlife.backend.modules.membership.repository.MembershipBenefitUsageRepository;
import com.goldenlife.backend.modules.membership.repository.MembershipPaymentRepository;
import com.goldenlife.backend.modules.user.entity.User;
import com.goldenlife.backend.modules.user.entity.UserStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Centralized Membership eligibility engine evaluating account, application, payment, activation, and benefit usage rules.
 */
@Service
public class MembershipEligibilityService {

    private final CustomerMembershipRepository membershipRepository;
    private final MembershipApplicationRepository applicationRepository;
    private final MembershipPaymentRepository membershipPaymentRepository;
    private final MembershipBenefitUsageRepository usageRepository;

    public MembershipEligibilityService(
            CustomerMembershipRepository membershipRepository,
            MembershipApplicationRepository applicationRepository,
            MembershipPaymentRepository membershipPaymentRepository,
            MembershipBenefitUsageRepository usageRepository
    ) {
        this.membershipRepository = membershipRepository;
        this.applicationRepository = applicationRepository;
        this.membershipPaymentRepository = membershipPaymentRepository;
        this.usageRepository = usageRepository;
    }

    @Transactional(readOnly = true)
    public void validateApplicationEligibility(User applicant, MembershipPlan plan) {
        if (applicant.getAccountStatus() != UserStatus.ACTIVE) {
            throw new MembershipNotEligibleException("Only ACTIVE customer accounts can apply for membership");
        }
        if (!plan.isActive()) {
            throw new MembershipNotEligibleException("Selected membership plan is inactive: " + plan.getPlanCode());
        }
        boolean hasExistingMembership = membershipRepository.existsByUser_UserIdAndMembershipStatusIn(
                applicant.getUserId(),
                List.of(MembershipStatus.ACTIVE, MembershipStatus.PENDING_ACTIVATION, MembershipStatus.SUSPENDED)
        );
        if (hasExistingMembership) {
            throw new MembershipAlreadyExistsException("Customer already holds an active or pending membership");
        }
        boolean hasPendingApplication = applicationRepository.existsByUser_UserIdAndApplicationStatusIn(
                applicant.getUserId(),
                List.of(
                        MembershipApplicationStatus.SUBMITTED,
                        MembershipApplicationStatus.UNDER_REVIEW,
                        MembershipApplicationStatus.APPROVED,
                        MembershipApplicationStatus.PAYMENT_PENDING
                )
        );
        if (hasPendingApplication) {
            throw new MembershipAlreadyExistsException("An active membership application already exists for this customer");
        }
    }

    @Transactional(readOnly = true)
    public void validateActivationEligibility(CustomerMembership membership) {
        if (membership.getUser().getAccountStatus() != UserStatus.ACTIVE) {
            throw new MembershipNotEligibleException("Cannot activate membership for non-active user account");
        }
        if (!membership.getMembershipPlan().isActive()) {
            throw new MembershipNotEligibleException("Cannot activate membership under an inactive plan");
        }
        MembershipApplication application = membership.getApplication();
        if (application != null && application.getApplicationStatus() == MembershipApplicationStatus.REJECTED) {
            throw new MembershipNotEligibleException("Rejected membership application cannot be activated");
        }
        boolean verifiedPaid = membershipPaymentRepository.existsByCustomerMembership_MembershipIdAndPaymentStatus(
                membership.getMembershipId(),
                MembershipPaymentStatus.SUCCESS
        );
        if (!verifiedPaid) {
            throw new MembershipPaymentRequiredException(
                    "Verified membership payment is required before activating membership " + membership.getMembershipNumber()
            );
        }
    }

    @Transactional(readOnly = true)
    public void validateBenefitUsageEligibility(CustomerMembership membership, MembershipPlanBenefit planBenefit) {
        if (membership.getMembershipStatus() != MembershipStatus.ACTIVE) {
            throw new MembershipNotEligibleException("Membership must be ACTIVE to redeem benefits");
        }
        if (membership.getExpirationDate() != null && LocalDateTime.now().isAfter(membership.getExpirationDate())) {
            throw new MembershipNotEligibleException("Membership has expired");
        }
        if (!planBenefit.isActive() || !planBenefit.getMembershipBenefit().isActive()) {
            throw new MembershipBenefitUnavailableException("Requested benefit is currently unavailable");
        }
        Integer limit = planBenefit.getBenefitLimit();
        if (limit != null && planBenefit.getBenefitLimitPeriod() != BenefitLimitPeriod.UNLIMITED) {
            LocalDateTime windowStart = resolveWindowStart(planBenefit.getBenefitLimitPeriod());
            long used = usageRepository.countActiveUsageInWindow(
                    membership.getMembershipId(),
                    planBenefit.getMembershipBenefit().getMembershipBenefitId(),
                    windowStart
            );
            if (used >= limit) {
                throw new BenefitUsageLimitExceededException(
                        "Benefit usage limit (" + limit + " per " + planBenefit.getBenefitLimitPeriod() + ") exceeded"
                );
            }
        }
    }

    private LocalDateTime resolveWindowStart(BenefitLimitPeriod period) {
        LocalDateTime now = LocalDateTime.now();
        return switch (period) {
            case ONCE, UNLIMITED -> null;
            case DAILY -> now.toLocalDate().atStartOfDay();
            case MONTHLY -> now.withDayOfMonth(1).toLocalDate().atStartOfDay();
            case YEARLY -> now.withDayOfYear(1).toLocalDate().atStartOfDay();
        };
    }
}
