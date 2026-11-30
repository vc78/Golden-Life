package com.goldenlife.backend.modules.membership.repository;

import com.goldenlife.backend.modules.membership.entity.MembershipPlanBenefit;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MembershipPlanBenefitRepository extends JpaRepository<MembershipPlanBenefit, Long> {

    @EntityGraph(attributePaths = {"membershipBenefit"})
    List<MembershipPlanBenefit> findByMembershipPlan_MembershipPlanIdAndActiveTrue(Long planId);

    @EntityGraph(attributePaths = {"membershipBenefit"})
    List<MembershipPlanBenefit> findByMembershipPlan_MembershipPlanId(Long planId);

    Optional<MembershipPlanBenefit> findByMembershipPlan_MembershipPlanIdAndMembershipBenefit_MembershipBenefitId(
            Long planId,
            Long benefitId
    );
}
