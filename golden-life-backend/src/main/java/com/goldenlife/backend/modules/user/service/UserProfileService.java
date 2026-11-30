package com.goldenlife.backend.modules.user.service;

import com.goldenlife.backend.modules.user.dto.request.CustomerProfileUpdateRequest;
import com.goldenlife.backend.modules.user.dto.response.CustomerProfileResponse;

/**
 * Service contract for customer profile retrieval and partial updates.
 */
public interface UserProfileService {

    CustomerProfileResponse getCustomerProfile(Long userId);

    CustomerProfileResponse updateCustomerProfile(Long userId, CustomerProfileUpdateRequest request);
}
