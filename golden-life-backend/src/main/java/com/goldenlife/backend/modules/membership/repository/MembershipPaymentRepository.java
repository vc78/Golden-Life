package com.goldenlife.backend.modules.membership.repository;

import com.goldenlife.backend.modules.membership.entity.MembershipPayment;
import com.goldenlife.backend.modules.membership.enums.MembershipPaymentStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MembershipPaymentRepository extends JpaRepository<MembershipPayment, Long> {

    @EntityGraph(attributePaths = {"customerMembership", "payment", "payment.order"})
    Optional<MembershipPayment> findByPayment_PaymentId(Long paymentId);

    @EntityGraph(attributePaths = {"customerMembership", "payment"})
    List<MembershipPayment> findByCustomerMembership_MembershipIdOrderByMembershipPaymentIdDesc(Long membershipId);

    boolean existsByCustomerMembership_MembershipIdAndPaymentStatus(Long membershipId, MembershipPaymentStatus status);
}
