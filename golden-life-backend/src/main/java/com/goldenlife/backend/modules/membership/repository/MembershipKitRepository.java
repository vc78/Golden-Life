package com.goldenlife.backend.modules.membership.repository;

import com.goldenlife.backend.modules.membership.entity.MembershipKit;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface MembershipKitRepository extends JpaRepository<MembershipKit, Long> {

    @EntityGraph(attributePaths = {"customerMembership", "customerMembership.user", "customerMembership.membershipPlan"})
    Optional<MembershipKit> findFirstByCustomerMembership_MembershipIdOrderByMembershipKitIdDesc(Long membershipId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT k FROM MembershipKit k JOIN FETCH k.customerMembership m JOIN FETCH m.user WHERE k.membershipKitId = :kitId")
    Optional<MembershipKit> findWithLockByMembershipKitId(@Param("kitId") Long kitId);
}
