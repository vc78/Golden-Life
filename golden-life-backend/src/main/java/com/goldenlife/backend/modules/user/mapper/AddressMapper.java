package com.goldenlife.backend.modules.user.mapper;

import com.goldenlife.backend.modules.user.constants.UserConstants;
import com.goldenlife.backend.modules.user.dto.request.AddressCreateRequest;
import com.goldenlife.backend.modules.user.dto.response.AddressResponse;
import com.goldenlife.backend.modules.user.entity.CustomerAddress;
import com.goldenlife.backend.modules.user.entity.CustomerProfile;
import com.goldenlife.backend.modules.user.enums.AddressType;
import org.springframework.stereotype.Component;

@Component
public class AddressMapper {

    public CustomerAddress toEntity(AddressCreateRequest request, CustomerProfile profile, boolean isDefault) {
        CustomerAddress address = new CustomerAddress();
        address.setCustomerProfile(profile);
        address.setAddressType(request.addressType() != null ? request.addressType() : AddressType.HOME);
        address.setRecipientName(request.recipientName().trim());
        address.setMobileNumber(request.mobileNumber().trim());
        address.setAddressLine1(request.addressLine1().trim());
        address.setAddressLine2(trimOrNull(request.addressLine2()));
        address.setLandmark(trimOrNull(request.landmark()));
        address.setCity(request.city().trim());
        address.setDistrict(trimOrNull(request.district()));
        address.setState(request.state().trim());
        address.setCountry(request.country() != null && !request.country().isBlank()
                ? request.country().trim()
                : UserConstants.DEFAULT_COUNTRY);
        address.setPostalCode(request.postalCode().trim());
        address.setDefaultAddress(isDefault);
        return address;
    }

    public AddressResponse toResponse(CustomerAddress address) {
        return new AddressResponse(
                address.getAddressId(),
                address.getCustomerProfile().getCustomerId(),
                address.getAddressType(),
                address.getRecipientName(),
                address.getMobileNumber(),
                address.getAddressLine1(),
                address.getAddressLine2(),
                address.getLandmark(),
                address.getCity(),
                address.getDistrict(),
                address.getState(),
                address.getCountry(),
                address.getPostalCode(),
                address.isDefaultAddress(),
                address.getCreatedAt(),
                address.getUpdatedAt()
        );
    }

    private String trimOrNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
