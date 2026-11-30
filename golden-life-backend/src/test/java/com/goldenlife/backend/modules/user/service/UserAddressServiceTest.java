package com.goldenlife.backend.modules.user.service;

import com.goldenlife.backend.modules.user.dto.request.AddressCreateRequest;
import com.goldenlife.backend.modules.user.dto.request.AddressUpdateRequest;
import com.goldenlife.backend.modules.user.dto.response.AddressResponse;
import com.goldenlife.backend.modules.user.entity.CustomerAddress;
import com.goldenlife.backend.modules.user.entity.CustomerProfile;
import com.goldenlife.backend.modules.user.entity.User;
import com.goldenlife.backend.modules.user.entity.UserStatus;
import com.goldenlife.backend.modules.user.enums.AddressType;
import com.goldenlife.backend.modules.user.exception.InvalidUserOperationException;
import com.goldenlife.backend.modules.user.exception.UserAccessDeniedException;
import com.goldenlife.backend.modules.user.mapper.AddressMapper;
import com.goldenlife.backend.modules.user.repository.CustomerAddressRepository;
import com.goldenlife.backend.modules.user.repository.CustomerProfileRepository;
import com.goldenlife.backend.modules.user.repository.UserRepository;
import com.goldenlife.backend.modules.user.service.impl.UserAddressServiceImpl;
import com.goldenlife.backend.modules.user.service.impl.UserValidationServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserAddressServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private CustomerProfileRepository customerProfileRepository;

    @Mock
    private CustomerAddressRepository addressRepository;

    @Mock
    private UserAuditService auditService;

    private UserAddressServiceImpl addressService;
    private User ownerUser;
    private CustomerProfile ownerProfile;
    private CustomerProfile otherProfile;

    @BeforeEach
    void setUp() {
        addressService = new UserAddressServiceImpl(
                userRepository,
                customerProfileRepository,
                addressRepository,
                new AddressMapper(),
                new UserValidationServiceImpl(userRepository),
                auditService
        );

        ownerUser = new User();
        ReflectionTestUtils.setField(ownerUser, "userId", 10L);
        ownerUser.setAccountStatus(UserStatus.ACTIVE);

        ownerProfile = new CustomerProfile(ownerUser);
        ReflectionTestUtils.setField(ownerProfile, "customerId", 100L);

        User otherUser = new User();
        ReflectionTestUtils.setField(otherUser, "userId", 20L);
        otherProfile = new CustomerProfile(otherUser);
        ReflectionTestUtils.setField(otherProfile, "customerId", 200L);
    }

    @Test
    @DisplayName("First added address automatically becomes default")
    void addFirstAddress_BecomesDefault() {
        AddressCreateRequest request = new AddressCreateRequest(
                AddressType.HOME,
                "Venkat",
                "9876543210",
                "12-34 MG Road",
                null,
                "Near Clock Tower",
                "Vijayawada",
                "NTR",
                "Andhra Pradesh",
                "India",
                "520001",
                false
        );

        when(userRepository.findById(10L)).thenReturn(Optional.of(ownerUser));
        when(customerProfileRepository.findByUser_UserId(10L)).thenReturn(Optional.of(ownerProfile));
        when(addressRepository.countByCustomerProfile_CustomerId(100L)).thenReturn(0L);
        when(addressRepository.save(any(CustomerAddress.class))).thenAnswer(inv -> {
            CustomerAddress a = inv.getArgument(0);
            ReflectionTestUtils.setField(a, "addressId", 500L);
            return a;
        });

        AddressResponse response = addressService.addAddress(10L, request);

        assertThat(response.defaultAddress()).isTrue();
        assertThat(response.postalCode()).isEqualTo("520001");
        verify(addressRepository, never()).clearDefaultAddressForCustomer(anyLong());
    }

    @Test
    @DisplayName("Prevents accessing or modifying another customer's address")
    void getAddressById_NotOwner_ThrowsAccessDenied() {
        CustomerAddress foreignAddress = new CustomerAddress();
        ReflectionTestUtils.setField(foreignAddress, "addressId", 999L);
        foreignAddress.setCustomerProfile(otherProfile);

        when(userRepository.existsById(10L)).thenReturn(true);
        when(customerProfileRepository.findByUser_UserId(10L)).thenReturn(Optional.of(ownerProfile));
        when(addressRepository.findById(999L)).thenReturn(Optional.of(foreignAddress));

        assertThatThrownBy(() -> addressService.getAddressById(10L, 999L))
                .isInstanceOf(UserAccessDeniedException.class);
    }

    @Test
    @DisplayName("Setting default address clears previous default atomically")
    void setDefaultAddress_ClearsOldDefaultAndSetsNew() {
        CustomerAddress target = new CustomerAddress();
        ReflectionTestUtils.setField(target, "addressId", 502L);
        target.setCustomerProfile(ownerProfile);
        target.setDefaultAddress(false);

        when(userRepository.findById(10L)).thenReturn(Optional.of(ownerUser));
        when(userRepository.existsById(10L)).thenReturn(true);
        when(customerProfileRepository.findByUser_UserId(10L)).thenReturn(Optional.of(ownerProfile));
        when(addressRepository.findById(502L)).thenReturn(Optional.of(target));
        when(addressRepository.save(target)).thenReturn(target);

        AddressResponse response = addressService.setDefaultAddress(10L, 502L);

        assertThat(response.defaultAddress()).isTrue();
        verify(addressRepository).clearDefaultAddressForCustomer(100L);
    }

    @Test
    @DisplayName("Cannot unset active default address directly during update")
    void updateAddress_UnsetDefaultDirectly_ThrowsInvalidOperation() {
        CustomerAddress activeDefault = new CustomerAddress();
        ReflectionTestUtils.setField(activeDefault, "addressId", 501L);
        activeDefault.setCustomerProfile(ownerProfile);
        activeDefault.setDefaultAddress(true);

        AddressUpdateRequest update = new AddressUpdateRequest(
                null, null, null, null, null, null, null, null, null, null, null, false
        );

        when(userRepository.findById(10L)).thenReturn(Optional.of(ownerUser));
        when(userRepository.existsById(10L)).thenReturn(true);
        when(customerProfileRepository.findByUser_UserId(10L)).thenReturn(Optional.of(ownerProfile));
        when(addressRepository.findById(501L)).thenReturn(Optional.of(activeDefault));

        assertThatThrownBy(() -> addressService.updateAddress(10L, 501L, update))
                .isInstanceOf(InvalidUserOperationException.class);
    }
}
