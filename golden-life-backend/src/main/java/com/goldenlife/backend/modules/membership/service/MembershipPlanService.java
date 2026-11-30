package com.goldenlife.backend.modules.membership.service;

import com.goldenlife.backend.modules.membership.dto.request.MembershipBenefitRequest;
import com.goldenlife.backend.modules.membership.dto.request.MembershipPlanRequest;
import com.goldenlife.backend.modules.membership.dto.request.PlanBenefitAttachRequest;
import com.goldenlife.backend.modules.membership.dto.response.MembershipBenefitResponse;
import com.goldenlife.backend.modules.membership.dto.response.MembershipPlanResponse;

import java.util.List;

public interface MembershipPlanService {

    List<MembershipPlanResponse> getActivePlans();

    MembershipPlanResponse getActivePlan(Long planId);

    List<MembershipPlanResponse> getAllPlansForAdmin();

    MembershipPlanResponse createPlan(MembershipPlanRequest request);

    MembershipPlanResponse updatePlan(Long planId, MembershipPlanRequest request);

    MembershipBenefitResponse createBenefit(MembershipBenefitRequest request);

    MembershipPlanResponse attachBenefitToPlan(Long planId, PlanBenefitAttachRequest request);
}
