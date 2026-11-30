package com.goldenlife.backend.modules.user.repository;

import com.goldenlife.backend.modules.user.entity.CustomerAddress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CustomerAddressRepository extends JpaRepository<CustomerAddress, Long> {

    List<CustomerAddress> findByCustomerProfile_CustomerIdOrderByDefaultAddressDescCreatedAtDesc(Long customerId);

    Optional<CustomerAddress> findByAddressIdAndCustomerProfile_CustomerId(Long addressId, Long customerId);

    Optional<CustomerAddress> findFirstByCustomerProfile_CustomerIdAndAddressIdNotOrderByCreatedAtDesc(Long customerId, Long excludedAddressId);

    long countByCustomerProfile_CustomerId(Long customerId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE CustomerAddress a SET a.defaultAddress = false WHERE a.customerProfile.customerId = :customerId AND a.defaultAddress = true")
    int clearDefaultAddressForCustomer(@Param("customerId") Long customerId);
}
