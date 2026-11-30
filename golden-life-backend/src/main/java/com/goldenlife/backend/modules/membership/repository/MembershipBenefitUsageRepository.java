package com.goldenlife.backend.modules.membership.repository;

import com.goldenlife.backend.modules.membership.entity.MembershipBenefitUsage;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface MembershipBenefitUsageRepository extends JpaRepository<MembershipBenefitUsage, Long> {

    @EntityGraph(attributePaths = {"membershipBenefit"})
    List<MembershipBenefitUsage> findByCustomerMembership_MembershipIdOrderByRequestedAtDesc(Long membershipId);

    @Query("""
            SELECT COUNT(u)
            FROM MembershipBenefitUsage u
            WHERE u.customerMembership.membershipId = :membershipId
              AND u.membershipBenefit.membershipBenefitId = :benefitId
              AND u.usageStatus NOT IN ('REJECTED', 'CANCELLED')
              AND (:since IS NULL OR u.requestedAt >= :since)
            """)
    long countActiveUsageInWindow(
            @Param("membershipId") Long membershipId,
            @Param("benefitId") Long benefitId,
            @Param("since") LocalDateTime since
    );
}
