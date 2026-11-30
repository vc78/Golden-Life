package com.goldenlife.backend.modules.user.service;

import com.goldenlife.backend.modules.user.dto.request.AddressCreateRequest;
import com.goldenlife.backend.modules.user.dto.request.AddressUpdateRequest;
import com.goldenlife.backend.modules.user.dto.response.AddressResponse;

import java.util.List;

/**
 * Service contract for managing customer delivery addresses and default address invariants.
 */
public interface UserAddressService {

    AddressResponse addAddress(Long userId, AddressCreateRequest request);

    List<AddressResponse> getCustomerAddresses(Long userId);

    AddressResponse getAddressById(Long userId, Long addressId);

    AddressResponse updateAddress(Long userId, Long addressId, AddressUpdateRequest request);

    void deleteAddress(Long userId, Long addressId);

    AddressResponse setDefaultAddress(Long userId, Long addressId);
}
