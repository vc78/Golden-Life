package com.goldenlife.backend.modules.membership.repository;

import com.goldenlife.backend.modules.membership.entity.MembershipBenefit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MembershipBenefitRepository extends JpaRepository<MembershipBenefit, Long> {

    List<MembershipBenefit> findByActiveTrueOrderByBenefitNameAsc();

    Optional<MembershipBenefit> findByBenefitCodeIgnoreCase(String benefitCode);

    boolean existsByBenefitCodeIgnoreCase(String benefitCode);
}
