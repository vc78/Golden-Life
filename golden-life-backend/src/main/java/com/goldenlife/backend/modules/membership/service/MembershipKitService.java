package com.goldenlife.backend.modules.membership.service;

import com.goldenlife.backend.modules.membership.dto.request.MembershipKitItemQuantityRequest;
import com.goldenlife.backend.modules.membership.dto.request.MembershipKitItemRequest;
import com.goldenlife.backend.modules.membership.dto.request.MembershipKitRequest;
import com.goldenlife.backend.modules.membership.dto.response.MembershipKitResponse;

public interface MembershipKitService {

    MembershipKitResponse createOrUpdateKit(Long authenticatedUserId, Long applicationId, MembershipKitRequest request);

    MembershipKitResponse getKitByApplication(Long authenticatedUserId, Long applicationId);

    MembershipKitResponse addKitItem(Long authenticatedUserId, Long applicationId, MembershipKitItemRequest request);

    MembershipKitResponse updateKitItemQuantity(Long authenticatedUserId, Long applicationId, Long itemId, MembershipKitItemQuantityRequest request);

    MembershipKitResponse removeKitItem(Long authenticatedUserId, Long applicationId, Long itemId);
}
