package com.goldenlife.backend.modules.membership.mapper;

import com.goldenlife.backend.modules.membership.dto.response.BenefitUsageResponse;
import com.goldenlife.backend.modules.membership.dto.response.MembershipApplicationResponse;
import com.goldenlife.backend.modules.membership.dto.response.MembershipBenefitResponse;
import com.goldenlife.backend.modules.membership.dto.response.MembershipKitItemResponse;
import com.goldenlife.backend.modules.membership.dto.response.MembershipKitResponse;
import com.goldenlife.backend.modules.membership.dto.response.MembershipPaymentResponse;
import com.goldenlife.backend.modules.membership.dto.response.MembershipPlanResponse;
import com.goldenlife.backend.modules.membership.dto.response.MembershipRenewalResponse;
import com.goldenlife.backend.modules.membership.dto.response.MembershipResponse;
import com.goldenlife.backend.modules.membership.dto.response.MembershipStatusHistoryResponse;
import com.goldenlife.backend.modules.membership.entity.CustomerMembership;
import com.goldenlife.backend.modules.membership.entity.MembershipApplication;
import com.goldenlife.backend.modules.membership.entity.MembershipBenefit;
import com.goldenlife.backend.modules.membership.entity.MembershipBenefitUsage;
import com.goldenlife.backend.modules.membership.entity.MembershipKit;
import com.goldenlife.backend.modules.membership.entity.MembershipKitItem;
import com.goldenlife.backend.modules.membership.entity.MembershipPayment;
import com.goldenlife.backend.modules.membership.entity.MembershipPlan;
import com.goldenlife.backend.modules.membership.entity.MembershipPlanBenefit;
import com.goldenlife.backend.modules.membership.entity.MembershipRenewal;
import com.goldenlife.backend.modules.membership.entity.MembershipStatusHistory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Component
public class MembershipMapper {

    public MembershipBenefitResponse toBenefitResponse(MembershipPlanBenefit pb) {
        MembershipBenefit b = pb.getMembershipBenefit();
        return new MembershipBenefitResponse(
                pb.getPlanBenefitId(),
                b.getMembershipBenefitId(),
                b.getBenefitCode(),
                b.getBenefitName(),
                b.getBenefitCategory(),
                b.getBenefitDescription(),
                b.getBenefitType(),
                b.getBenefitValue(),
                b.getCurrencyCode(),
                pb.getBenefitLimit(),
                pb.getBenefitLimitPeriod(),
                pb.isMandatory(),
                pb.isActive() && b.isActive(),
                b.getTermsAndConditions()
        );
    }

    public MembershipBenefitResponse toStandaloneBenefitResponse(MembershipBenefit b) {
        return new MembershipBenefitResponse(
                null,
                b.getMembershipBenefitId(),
                b.getBenefitCode(),
                b.getBenefitName(),
                b.getBenefitCategory(),
                b.getBenefitDescription(),
                b.getBenefitType(),
                b.getBenefitValue(),
                b.getCurrencyCode(),
                null,
                null,
                false,
                b.isActive(),
                b.getTermsAndConditions()
        );
    }

    public MembershipPlanResponse toPlanResponse(MembershipPlan plan, List<MembershipPlanBenefit> benefits) {
        return new MembershipPlanResponse(
                plan.getMembershipPlanId(),
                plan.getPlanCode(),
                plan.getPlanName(),
                plan.getPlanDescription(),
                plan.getMembershipFee(),
                plan.getCurrencyCode(),
                plan.getValidityDays(),
                plan.getMembershipType(),
                plan.isRenewable(),
                plan.isActive(),
                plan.getDisplayOrder(),
                benefits.stream().map(this::toBenefitResponse).toList(),
                plan.getCreatedAt(),
                plan.getUpdatedAt()
        );
    }

    public MembershipApplicationResponse toApplicationResponse(
            MembershipApplication app,
            Long provisionedMembershipId
    ) {
        MembershipPlan plan = app.getMembershipPlan();
        return new MembershipApplicationResponse(
                app.getApplicationId(),
                app.getApplicationNumber(),
                app.getUser().getUserId(),
                plan.getMembershipPlanId(),
                plan.getPlanCode(),
                plan.getPlanName(),
                plan.getMembershipFee(),
                plan.getCurrencyCode(),
                app.getApplicationStatus(),
                app.getApplicantNotes(),
                app.getRejectionReason(),
                app.getReviewedBy() != null ? app.getReviewedBy().getUserId() : null,
                app.getSubmittedAt(),
                app.getReviewedAt(),
                app.getCompletedAt(),
                provisionedMembershipId
        );
    }

    public MembershipResponse toMembershipResponse(CustomerMembership m) {
        MembershipPlan plan = m.getMembershipPlan();
        return new MembershipResponse(
                m.getMembershipId(),
                m.getMembershipNumber(),
                m.getUser().getUserId(),
                plan.getMembershipPlanId(),
                plan.getPlanCode(),
                plan.getPlanName(),
                plan.getMembershipType(),
                plan.getMembershipFee(),
                plan.getCurrencyCode(),
                m.getApplication() != null ? m.getApplication().getApplicationId() : null,
                m.getMembershipStatus(),
                m.getMembershipStartDate(),
                m.getMembershipEndDate(),
                m.getActivationDate(),
                m.getExpirationDate(),
                m.isAutoRenew(),
                m.getCreatedAt()
        );
    }

    public MembershipKitItemResponse toKitItemResponse(MembershipKitItem item) {
        BigDecimal lineVal = item.getUnitPrice().multiply(item.getQuantity()).setScale(2, RoundingMode.HALF_UP);
        return new MembershipKitItemResponse(
                item.getMembershipKitItemId(),
                item.getVariant().getVariantId(),
                item.getProductNameSnapshot(),
                item.getSkuSnapshot(),
                item.getQuantity(),
                item.getUnitPrice(),
                lineVal,
                item.getItemStatus(),
                item.getCreatedAt()
        );
    }

    public MembershipKitResponse toKitResponse(MembershipKit kit, List<MembershipKitItem> items) {
        List<MembershipKitItemResponse> itemResponses = items.stream().map(this::toKitItemResponse).toList();
        BigDecimal totalValue = itemResponses.stream()
                .map(MembershipKitItemResponse::lineValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
        return new MembershipKitResponse(
                kit.getMembershipKitId(),
                kit.getKitNumber(),
                kit.getCustomerMembership().getMembershipId(),
                kit.getKitStatus(),
                kit.getTotalItems(),
                totalValue,
                kit.getDeliveryPartner(),
                kit.getTrackingNumber(),
                kit.getDeliveryNotes(),
                kit.getDispatchedAt(),
                kit.getDeliveredAt(),
                itemResponses
        );
    }

    public MembershipPaymentResponse toPaymentResponse(
            MembershipPayment mp,
            String providerOrderId,
            String checkoutKeyId
    ) {
        return new MembershipPaymentResponse(
                mp.getMembershipPaymentId(),
                mp.getCustomerMembership().getMembershipId(),
                mp.getPayment().getPaymentId(),
                mp.getPayment().getPaymentNumber(),
                mp.getPayment().getOrder().getOrderId(),
                providerOrderId,
                checkoutKeyId,
                mp.getPaymentPurpose(),
                mp.getAmount(),
                mp.getCurrencyCode(),
                mp.getPaymentStatus(),
                mp.getPaidAt(),
                mp.getCreatedAt()
        );
    }

    public MembershipStatusHistoryResponse toStatusHistoryResponse(MembershipStatusHistory history) {
        return new MembershipStatusHistoryResponse(
                history.getStatusHistoryId(),
                history.getPreviousStatus(),
                history.getNewStatus(),
                history.getChangedBy() != null ? history.getChangedBy().getUserId() : null,
                history.getChangeReason(),
                history.getChangedAt()
        );
    }

    public BenefitUsageResponse toUsageResponse(MembershipBenefitUsage usage) {
        return new BenefitUsageResponse(
                usage.getBenefitUsageId(),
                usage.getCustomerMembership().getMembershipId(),
                usage.getMembershipBenefit().getMembershipBenefitId(),
                usage.getMembershipBenefit().getBenefitCode(),
                usage.getMembershipBenefit().getBenefitName(),
                usage.getUsageReference(),
                usage.getUsageStatus(),
                usage.getServiceDescription(),
                usage.getBenefitValue(),
                usage.getCurrencyCode(),
                usage.getRequestedAt(),
                usage.getCompletedAt()
        );
    }

    public MembershipRenewalResponse toRenewalResponse(MembershipRenewal renewal) {
        return new MembershipRenewalResponse(
                renewal.getRenewalId(),
                renewal.getRenewalNumber(),
                renewal.getCustomerMembership().getMembershipId(),
                renewal.getPayment() != null ? renewal.getPayment().getPaymentId() : null,
                renewal.getRenewalStatus(),
                renewal.getPreviousExpiryDate(),
                renewal.getNewExpiryDate(),
                renewal.getRenewalAmount(),
                renewal.getCurrencyCode(),
                renewal.getInitiatedAt(),
                renewal.getConfirmedAt(),
                renewal.getRenewalNotes()
        );
    }
}
