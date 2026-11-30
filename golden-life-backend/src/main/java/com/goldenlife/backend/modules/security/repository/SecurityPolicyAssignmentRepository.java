package com.goldenlife.backend.modules.security.repository;

import com.goldenlife.backend.modules.security.entity.SecurityPolicyAssignment;
import com.goldenlife.backend.modules.security.enums.PolicyAssignmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

public interface SecurityPolicyAssignmentRepository extends JpaRepository<SecurityPolicyAssignment, Long> {

    @Query("""
            SELECT a FROM SecurityPolicyAssignment a
            JOIN FETCH a.securityPolicy p
            WHERE a.assignmentStatus = com.goldenlife.backend.modules.security.enums.PolicyAssignmentStatus.ACTIVE
              AND p.policyStatus = com.goldenlife.backend.modules.security.enums.PolicyStatus.ACTIVE
              AND p.effectiveFrom <= :today
              AND (p.effectiveUntil IS NULL OR p.effectiveUntil >= :today)
              AND (
                    a.assignmentType = com.goldenlife.backend.modules.security.enums.PolicyAssignmentType.GLOBAL
                    OR (a.assignmentType = com.goldenlife.backend.modules.security.enums.PolicyAssignmentType.USER AND a.user.userId = :userId)
                    OR (a.assignmentType = com.goldenlife.backend.modules.security.enums.PolicyAssignmentType.ROLE AND a.role.roleId IN :roleIds)
              )
            """)
    List<SecurityPolicyAssignment> findApplicableActiveAssignments(
            @Param("userId") Long userId,
            @Param("roleIds") Collection<Long> roleIds,
            @Param("today") LocalDate today
    );

    @Query("""
            SELECT a FROM SecurityPolicyAssignment a
            JOIN FETCH a.securityPolicy p
            WHERE a.assignmentStatus = :status
              AND a.assignmentType = com.goldenlife.backend.modules.security.enums.PolicyAssignmentType.GLOBAL
              AND p.policyStatus = com.goldenlife.backend.modules.security.enums.PolicyStatus.ACTIVE
              AND p.effectiveFrom <= :today
              AND (p.effectiveUntil IS NULL OR p.effectiveUntil >= :today)
            """)
    List<SecurityPolicyAssignment> findActiveGlobalAssignments(
            @Param("status") PolicyAssignmentStatus status,
            @Param("today") LocalDate today
    );
}
