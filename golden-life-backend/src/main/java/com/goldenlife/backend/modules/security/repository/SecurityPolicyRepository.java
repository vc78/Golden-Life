package com.goldenlife.backend.modules.security.repository;

import com.goldenlife.backend.modules.security.entity.SecurityPolicy;
import com.goldenlife.backend.modules.security.enums.PolicyCategory;
import com.goldenlife.backend.modules.security.enums.PolicyStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface SecurityPolicyRepository extends JpaRepository<SecurityPolicy, Long> {

    Optional<SecurityPolicy> findByPolicyCode(String policyCode);

    Page<SecurityPolicy> findByPolicyStatus(PolicyStatus policyStatus, Pageable pageable);

    Page<SecurityPolicy> findByPolicyCategory(PolicyCategory policyCategory, Pageable pageable);

    Page<SecurityPolicy> findByPolicyStatusAndPolicyCategory(
            PolicyStatus policyStatus,
            PolicyCategory policyCategory,
            Pageable pageable
    );

    @Query("""
            SELECT p FROM SecurityPolicy p
            WHERE p.policyStatus = com.goldenlife.backend.modules.security.enums.PolicyStatus.ACTIVE
              AND p.effectiveFrom <= :today
              AND (p.effectiveUntil IS NULL OR p.effectiveUntil >= :today)
            """)
    List<SecurityPolicy> findAllEffectiveActivePolicies(@Param("today") LocalDate today);
}
