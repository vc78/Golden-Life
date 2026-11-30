package com.goldenlife.backend.modules.membership.repository;

import com.goldenlife.backend.modules.membership.entity.MembershipPlan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MembershipPlanRepository extends JpaRepository<MembershipPlan, Long> {

    List<MembershipPlan> findByActiveTrueOrderByDisplayOrderAscPlanNameAsc();

    List<MembershipPlan> findAllByOrderByDisplayOrderAscPlanNameAsc();

    Optional<MembershipPlan> findByPlanCodeIgnoreCase(String planCode);

    boolean existsByPlanCodeIgnoreCase(String planCode);

    boolean existsByPlanCodeIgnoreCaseAndMembershipPlanIdNot(String planCode, Long id);
}
