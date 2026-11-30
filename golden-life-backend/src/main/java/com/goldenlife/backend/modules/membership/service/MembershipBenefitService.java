package com.goldenlife.backend.modules.membership.service;

import com.goldenlife.backend.modules.membership.dto.request.BenefitUsageRequest;
import com.goldenlife.backend.modules.membership.dto.response.BenefitUsageResponse;
import com.goldenlife.backend.modules.membership.dto.response.MembershipBenefitResponse;

import java.util.List;

public interface MembershipBenefitService {

    List<MembershipBenefitResponse> getMyActiveBenefits(Long authenticatedUserId);

    BenefitUsageResponse recordBenefitUsage(Long authenticatedUserId, BenefitUsageRequest request);

    List<BenefitUsageResponse> getMyBenefitUsageHistory(Long authenticatedUserId);
}
