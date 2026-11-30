package com.goldenlife.backend.modules.membership.repository;

import com.goldenlife.backend.modules.membership.entity.MembershipRenewal;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MembershipRenewalRepository extends JpaRepository<MembershipRenewal, Long> {

    @EntityGraph(attributePaths = {"customerMembership", "payment"})
    List<MembershipRenewal> findByCustomerMembership_MembershipIdOrderByRenewalIdDesc(Long membershipId);

    Optional<MembershipRenewal> findByPayment_PaymentId(Long paymentId);
}
