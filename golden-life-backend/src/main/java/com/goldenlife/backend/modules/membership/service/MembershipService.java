package com.goldenlife.backend.modules.membership.service;

import com.goldenlife.backend.modules.membership.dto.request.InitiateMembershipPaymentRequest;
import com.goldenlife.backend.modules.membership.dto.request.MembershipRenewalRequest;
import com.goldenlife.backend.modules.membership.dto.request.MembershipStatusUpdateRequest;
import com.goldenlife.backend.modules.membership.dto.response.MembershipPagedResponse;
import com.goldenlife.backend.modules.membership.dto.response.MembershipPaymentResponse;
import com.goldenlife.backend.modules.membership.dto.response.MembershipRenewalResponse;
import com.goldenlife.backend.modules.membership.dto.response.MembershipResponse;
import com.goldenlife.backend.modules.membership.dto.response.MembershipStatusHistoryResponse;
import com.goldenlife.backend.modules.membership.enums.MembershipStatus;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface MembershipService {

    MembershipResponse getCurrentMembership(Long authenticatedUserId);

    List<MembershipStatusHistoryResponse> getMyStatusHistory(Long authenticatedUserId);

    MembershipPaymentResponse initiateApplicationPayment(
            Long authenticatedUserId,
            Long applicationId,
            InitiateMembershipPaymentRequest request
    );

    MembershipRenewalResponse initiateRenewal(Long authenticatedUserId, MembershipRenewalRequest request);

    MembershipPagedResponse<MembershipResponse> listMembershipsForAdmin(MembershipStatus status, Pageable pageable);

    MembershipResponse getAdminMembership(Long membershipId);

    MembershipResponse updateMembershipStatusAsAdmin(
            Long adminUserId,
            Long membershipId,
            MembershipStatusUpdateRequest request
    );
}
