package com.goldenlife.backend.modules.user.service;

import com.goldenlife.backend.modules.user.dto.CustomerRegistrationRequest;
import com.goldenlife.backend.modules.user.dto.CustomerRegistrationResponse;
import com.goldenlife.backend.modules.user.dto.response.CustomerProfileResponse;
import com.goldenlife.backend.modules.user.dto.response.UserStatusResponse;

/**
 * Core user registration and lookup contract.
 */
public interface UserService {

    CustomerRegistrationResponse registerCustomer(CustomerRegistrationRequest request);

    CustomerProfileResponse getUserById(Long userId);

    CustomerProfileResponse getUserByMobileNumber(String mobileNumber);

    CustomerProfileResponse getUserByEmail(String email);

    boolean existsByMobileNumber(String mobileNumber);

    boolean existsByEmail(String email);

    UserStatusResponse getAccountStatus(Long userId);
}
