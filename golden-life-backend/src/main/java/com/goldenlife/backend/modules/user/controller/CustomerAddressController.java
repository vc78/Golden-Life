package com.goldenlife.backend.modules.user.controller;

import com.goldenlife.backend.common.response.ApiResponse;
import com.goldenlife.backend.modules.user.dto.request.AddressCreateRequest;
import com.goldenlife.backend.modules.user.dto.request.AddressUpdateRequest;
import com.goldenlife.backend.modules.user.dto.response.AddressResponse;
import com.goldenlife.backend.modules.user.entity.User;
import com.goldenlife.backend.modules.user.service.AuthenticatedUserService;
import com.goldenlife.backend.modules.user.service.UserAddressService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/customers/me/addresses")
public class CustomerAddressController {

    private final AuthenticatedUserService authenticatedUserService;
    private final UserAddressService userAddressService;

    public CustomerAddressController(
            AuthenticatedUserService authenticatedUserService,
            UserAddressService userAddressService
    ) {
        this.authenticatedUserService = authenticatedUserService;
        this.userAddressService = userAddressService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<AddressResponse>>> listMyAddresses(Authentication authentication) {
        User currentUser = authenticatedUserService.requireAuthenticatedUser(authentication);
        List<AddressResponse> addresses = userAddressService.getCustomerAddresses(currentUser.getUserId());
        return ResponseEntity.ok(ApiResponse.success("Addresses retrieved successfully", addresses));
    }

    @GetMapping("/{addressId:\\d+}")
    public ResponseEntity<ApiResponse<AddressResponse>> getMyAddress(
            @PathVariable Long addressId,
            Authentication authentication
    ) {
        User currentUser = authenticatedUserService.requireAuthenticatedUser(authentication);
        AddressResponse address = userAddressService.getAddressById(currentUser.getUserId(), addressId);
        return ResponseEntity.ok(ApiResponse.success("Address retrieved successfully", address));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<AddressResponse>> addAddress(
            @Valid @RequestBody AddressCreateRequest request,
            Authentication authentication
    ) {
        User currentUser = authenticatedUserService.requireActiveAuthenticatedUser(authentication);
        AddressResponse created = userAddressService.addAddress(currentUser.getUserId(), request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Address added successfully", created));
    }

    @PatchMapping("/{addressId:\\d+}")
    public ResponseEntity<ApiResponse<AddressResponse>> updateAddress(
            @PathVariable Long addressId,
            @Valid @RequestBody AddressUpdateRequest request,
            Authentication authentication
    ) {
        User currentUser = authenticatedUserService.requireActiveAuthenticatedUser(authentication);
        AddressResponse updated = userAddressService.updateAddress(currentUser.getUserId(), addressId, request);
        return ResponseEntity.ok(ApiResponse.success("Address updated successfully", updated));
    }

    @DeleteMapping("/{addressId:\\d+}")
    public ResponseEntity<Void> deleteAddress(
            @PathVariable Long addressId,
            Authentication authentication
    ) {
        User currentUser = authenticatedUserService.requireActiveAuthenticatedUser(authentication);
        userAddressService.deleteAddress(currentUser.getUserId(), addressId);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{addressId:\\d+}/default")
    public ResponseEntity<ApiResponse<AddressResponse>> setDefaultAddress(
            @PathVariable Long addressId,
            Authentication authentication
    ) {
        User currentUser = authenticatedUserService.requireActiveAuthenticatedUser(authentication);
        AddressResponse updated = userAddressService.setDefaultAddress(currentUser.getUserId(), addressId);
        return ResponseEntity.ok(ApiResponse.success("Default address updated successfully", updated));
    }
}
