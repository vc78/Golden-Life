package com.goldenlife.backend.modules.membership.repository;

import com.goldenlife.backend.modules.membership.entity.CustomerMembership;
import com.goldenlife.backend.modules.membership.enums.MembershipStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface CustomerMembershipRepository extends JpaRepository<CustomerMembership, Long> {

    @EntityGraph(attributePaths = {"user", "membershipPlan", "application"})
    Optional<CustomerMembership> findWithDetailsByMembershipId(Long membershipId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT m FROM CustomerMembership m JOIN FETCH m.user JOIN FETCH m.membershipPlan LEFT JOIN FETCH m.application WHERE m.membershipId = :membershipId")
    Optional<CustomerMembership> findWithLockByMembershipId(@Param("membershipId") Long membershipId);

    @EntityGraph(attributePaths = {"user", "membershipPlan"})
    Optional<CustomerMembership> findByApplication_ApplicationId(Long applicationId);

    @EntityGraph(attributePaths = {"membershipPlan", "application"})
    Optional<CustomerMembership> findFirstByUser_UserIdAndMembershipStatusOrderByCreatedAtDesc(
            Long userId,
            MembershipStatus status
    );

    @EntityGraph(attributePaths = {"membershipPlan", "application"})
    Optional<CustomerMembership> findFirstByUser_UserIdOrderByCreatedAtDesc(Long userId);

    boolean existsByUser_UserIdAndMembershipStatusIn(Long userId, Collection<MembershipStatus> statuses);

    @EntityGraph(attributePaths = {"user", "membershipPlan"})
    Page<CustomerMembership> findByMembershipStatusOrderByCreatedAtDesc(MembershipStatus status, Pageable pageable);

    @EntityGraph(attributePaths = {"user", "membershipPlan"})
    Page<CustomerMembership> findAllByOrderByCreatedAtDesc(Pageable pageable);

    List<CustomerMembership> findByUser_UserIdOrderByCreatedAtDesc(Long userId);
}
