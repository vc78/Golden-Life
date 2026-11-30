package com.goldenlife.backend.modules.user.service.impl;

import com.goldenlife.backend.modules.user.constants.UserConstants;
import com.goldenlife.backend.modules.user.dto.request.AddressCreateRequest;
import com.goldenlife.backend.modules.user.dto.request.AddressUpdateRequest;
import com.goldenlife.backend.modules.user.dto.response.AddressResponse;
import com.goldenlife.backend.modules.user.entity.CustomerAddress;
import com.goldenlife.backend.modules.user.entity.CustomerProfile;
import com.goldenlife.backend.modules.user.entity.User;
import com.goldenlife.backend.modules.user.exception.AddressNotFoundException;
import com.goldenlife.backend.modules.user.exception.InvalidUserOperationException;
import com.goldenlife.backend.modules.user.exception.UserNotFoundException;
import com.goldenlife.backend.modules.user.mapper.AddressMapper;
import com.goldenlife.backend.modules.user.repository.CustomerAddressRepository;
import com.goldenlife.backend.modules.user.repository.CustomerProfileRepository;
import com.goldenlife.backend.modules.user.repository.UserRepository;
import com.goldenlife.backend.modules.user.service.UserAddressService;
import com.goldenlife.backend.modules.user.service.UserAuditService;
import com.goldenlife.backend.modules.user.service.UserValidationService;
import com.goldenlife.backend.modules.user.validation.UserInputNormalizer;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserAddressServiceImpl implements UserAddressService {

    private final UserRepository userRepository;
    private final CustomerProfileRepository customerProfileRepository;
    private final CustomerAddressRepository addressRepository;
    private final AddressMapper addressMapper;
    private final UserValidationService validationService;
    private final UserAuditService auditService;

    public UserAddressServiceImpl(
            UserRepository userRepository,
            CustomerProfileRepository customerProfileRepository,
            CustomerAddressRepository addressRepository,
            AddressMapper addressMapper,
            UserValidationService validationService,
            UserAuditService auditService
    ) {
        this.userRepository = userRepository;
        this.customerProfileRepository = customerProfileRepository;
        this.addressRepository = addressRepository;
        this.addressMapper = addressMapper;
        this.validationService = validationService;
        this.auditService = auditService;
    }

    @Override
    @Transactional
    public AddressResponse addAddress(Long userId, AddressCreateRequest request) {
        User user = getNonBlockedUser(userId);
        CustomerProfile profile = getOrCreateCustomerProfile(user);

        long existingCount = addressRepository.countByCustomerProfile_CustomerId(profile.getCustomerId());
        if (existingCount >= UserConstants.MAX_ADDRESSES_PER_CUSTOMER) {
            throw new InvalidUserOperationException(
                    "Maximum limit of " + UserConstants.MAX_ADDRESSES_PER_CUSTOMER + " addresses reached"
            );
        }

        boolean shouldBeDefault = existingCount == 0 || Boolean.TRUE.equals(request.defaultAddress());
        if (shouldBeDefault && existingCount > 0) {
            addressRepository.clearDefaultAddressForCustomer(profile.getCustomerId());
        }

        String normalizedMobile = validationService.normalizeAndValidateMobile(request.mobileNumber());
        AddressCreateRequest normalizedRequest = new AddressCreateRequest(
                request.addressType(),
                request.recipientName(),
                normalizedMobile,
                request.addressLine1(),
                request.addressLine2(),
                request.landmark(),
                request.city(),
                request.district(),
                request.state(),
                request.country(),
                request.postalCode().trim(),
                shouldBeDefault
        );

        CustomerAddress saved = addressRepository.save(addressMapper.toEntity(normalizedRequest, profile, shouldBeDefault));

        auditService.recordEvent(
                user,
                UserConstants.ACTIVITY_ADDRESS_ADDED,
                "Customer delivery address added",
                "CUSTOMER_ADDRESS",
                saved.getAddressId().toString()
        );

        return addressMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AddressResponse> getCustomerAddresses(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new UserNotFoundException("User not found with id: " + userId);
        }
        return customerProfileRepository.findByUser_UserId(userId)
                .map(profile -> addressRepository
                        .findByCustomerProfile_CustomerIdOrderByDefaultAddressDescCreatedAtDesc(profile.getCustomerId())
                        .stream()
                        .map(addressMapper::toResponse)
                        .toList())
                .orElse(List.of());
    }

    @Override
    @Transactional(readOnly = true)
    public AddressResponse getAddressById(Long userId, Long addressId) {
        CustomerProfile profile = requireCustomerProfile(userId);
        CustomerAddress address = findOwnedAddress(addressId, profile.getCustomerId());
        return addressMapper.toResponse(address);
    }

    @Override
    @Transactional
    public AddressResponse updateAddress(Long userId, Long addressId, AddressUpdateRequest request) {
        User user = getNonBlockedUser(userId);
        CustomerProfile profile = requireCustomerProfile(userId);
        CustomerAddress address = findOwnedAddress(addressId, profile.getCustomerId());

        if (request.addressType() != null) {
            address.setAddressType(request.addressType());
        }
        if (request.recipientName() != null) {
            String name = UserInputNormalizer.trimToNull(request.recipientName());
            if (name == null) {
                throw new InvalidUserOperationException("Recipient name cannot be blank");
            }
            address.setRecipientName(name);
        }
        if (request.mobileNumber() != null) {
            address.setMobileNumber(validationService.normalizeAndValidateMobile(request.mobileNumber()));
        }
        if (request.addressLine1() != null) {
            String line1 = UserInputNormalizer.trimToNull(request.addressLine1());
            if (line1 == null) {
                throw new InvalidUserOperationException("Address line 1 cannot be blank");
            }
            address.setAddressLine1(line1);
        }
        if (request.addressLine2() != null) {
            address.setAddressLine2(UserInputNormalizer.trimToNull(request.addressLine2()));
        }
        if (request.landmark() != null) {
            address.setLandmark(UserInputNormalizer.trimToNull(request.landmark()));
        }
        if (request.city() != null) {
            String city = UserInputNormalizer.trimToNull(request.city());
            if (city == null) {
                throw new InvalidUserOperationException("City cannot be blank");
            }
            address.setCity(city);
        }
        if (request.district() != null) {
            address.setDistrict(UserInputNormalizer.trimToNull(request.district()));
        }
        if (request.state() != null) {
            String state = UserInputNormalizer.trimToNull(request.state());
            if (state == null) {
                throw new InvalidUserOperationException("State cannot be blank");
            }
            address.setState(state);
        }
        if (request.country() != null) {
            String country = UserInputNormalizer.trimToNull(request.country());
            if (country == null) {
                throw new InvalidUserOperationException("Country cannot be blank");
            }
            address.setCountry(country);
        }
        if (request.postalCode() != null) {
            address.setPostalCode(request.postalCode().trim());
        }

        if (Boolean.TRUE.equals(request.defaultAddress()) && !address.isDefaultAddress()) {
            addressRepository.clearDefaultAddressForCustomer(profile.getCustomerId());
            address = addressRepository.findById(addressId)
                    .orElseThrow(() -> new AddressNotFoundException("Address not found with id: " + addressId));
            // Re-apply updated fields if persistence context was cleared
            applyFieldsFromRequest(address, request);
            address.setDefaultAddress(true);
        } else if (Boolean.FALSE.equals(request.defaultAddress()) && address.isDefaultAddress()) {
            throw new InvalidUserOperationException(
                    "Cannot unset the active default address directly; set another address as default instead"
            );
        }

        CustomerAddress saved = addressRepository.save(address);
        auditService.recordEvent(
                user,
                UserConstants.ACTIVITY_ADDRESS_UPDATED,
                "Customer delivery address updated",
                "CUSTOMER_ADDRESS",
                saved.getAddressId().toString()
        );
        return addressMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void deleteAddress(Long userId, Long addressId) {
        User user = getNonBlockedUser(userId);
        CustomerProfile profile = requireCustomerProfile(userId);
        CustomerAddress address = findOwnedAddress(addressId, profile.getCustomerId());

        boolean wasDefault = address.isDefaultAddress();
        addressRepository.delete(address);

        if (wasDefault) {
            addressRepository
                    .findFirstByCustomerProfile_CustomerIdAndAddressIdNotOrderByCreatedAtDesc(
                            profile.getCustomerId(),
                            addressId
                    )
                    .ifPresent(nextDefault -> {
                        nextDefault.setDefaultAddress(true);
                        addressRepository.save(nextDefault);
                    });
        }

        auditService.recordEvent(
                user,
                UserConstants.ACTIVITY_ADDRESS_DELETED,
                "Customer delivery address deleted",
                "CUSTOMER_ADDRESS",
                addressId.toString()
        );
    }

    @Override
    @Transactional
    public AddressResponse setDefaultAddress(Long userId, Long addressId) {
        User user = getNonBlockedUser(userId);
        CustomerProfile profile = requireCustomerProfile(userId);
        CustomerAddress address = findOwnedAddress(addressId, profile.getCustomerId());

        if (!address.isDefaultAddress()) {
            addressRepository.clearDefaultAddressForCustomer(profile.getCustomerId());
            address = findOwnedAddress(addressId, profile.getCustomerId());
            address.setDefaultAddress(true);
            address = addressRepository.save(address);

            auditService.recordEvent(
                    user,
                    UserConstants.ACTIVITY_DEFAULT_ADDRESS_CHANGED,
                    "Default delivery address changed",
                    "CUSTOMER_ADDRESS",
                    addressId.toString()
            );
        }

        return addressMapper.toResponse(address);
    }

    private User getNonBlockedUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));
        validationService.validateUserNotBlocked(user);
        return user;
    }

    private CustomerProfile getOrCreateCustomerProfile(User user) {
        return customerProfileRepository.findByUser_UserId(user.getUserId())
                .orElseGet(() -> customerProfileRepository.save(new CustomerProfile(user)));
    }

    private CustomerProfile requireCustomerProfile(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new UserNotFoundException("User not found with id: " + userId);
        }
        return customerProfileRepository.findByUser_UserId(userId)
                .orElseThrow(() -> new AddressNotFoundException("No addresses found for customer"));
    }

    private CustomerAddress findOwnedAddress(Long addressId, Long customerId) {
        CustomerAddress address = addressRepository.findById(addressId)
                .orElseThrow(() -> new AddressNotFoundException("Address not found with id: " + addressId));
        validationService.validateAddressOwnership(address, customerId);
        return address;
    }

    private void applyFieldsFromRequest(CustomerAddress address, AddressUpdateRequest request) {
        if (request.addressType() != null) {
            address.setAddressType(request.addressType());
        }
        if (request.recipientName() != null) {
            address.setRecipientName(request.recipientName().trim());
        }
        if (request.mobileNumber() != null) {
            address.setMobileNumber(validationService.normalizeAndValidateMobile(request.mobileNumber()));
        }
        if (request.addressLine1() != null) {
            address.setAddressLine1(request.addressLine1().trim());
        }
        if (request.addressLine2() != null) {
            address.setAddressLine2(UserInputNormalizer.trimToNull(request.addressLine2()));
        }
        if (request.landmark() != null) {
            address.setLandmark(UserInputNormalizer.trimToNull(request.landmark()));
        }
        if (request.city() != null) {
            address.setCity(request.city().trim());
        }
        if (request.district() != null) {
            address.setDistrict(UserInputNormalizer.trimToNull(request.district()));
        }
        if (request.state() != null) {
            address.setState(request.state().trim());
        }
        if (request.country() != null) {
            address.setCountry(request.country().trim());
        }
        if (request.postalCode() != null) {
            address.setPostalCode(request.postalCode().trim());
        }
    }
}
