package com.goldenlife.backend.modules.membership.service;

import com.goldenlife.backend.modules.membership.dto.request.ApplicationDecisionRequest;
import com.goldenlife.backend.modules.membership.dto.request.MembershipApplicationRequest;
import com.goldenlife.backend.modules.membership.dto.response.MembershipApplicationResponse;

import java.util.List;

public interface MembershipApplicationService {

    MembershipApplicationResponse submitApplication(Long authenticatedUserId, MembershipApplicationRequest request);

    List<MembershipApplicationResponse> getCustomerApplications(Long authenticatedUserId);

    MembershipApplicationResponse getCustomerApplication(Long authenticatedUserId, Long applicationId);

    MembershipApplicationResponse finalizeApplicationForPayment(Long authenticatedUserId, Long applicationId);

    MembershipApplicationResponse approveApplication(Long adminUserId, Long applicationId, ApplicationDecisionRequest request);

    MembershipApplicationResponse rejectApplication(Long adminUserId, Long applicationId, ApplicationDecisionRequest request);
}
