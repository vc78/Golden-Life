package com.goldenlife.backend.modules.membership.repository;

import com.goldenlife.backend.modules.membership.entity.MembershipApplication;
import com.goldenlife.backend.modules.membership.enums.MembershipApplicationStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface MembershipApplicationRepository extends JpaRepository<MembershipApplication, Long> {

    @EntityGraph(attributePaths = {"user", "membershipPlan", "reviewedBy"})
    Optional<MembershipApplication> findWithDetailsByApplicationId(Long applicationId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM MembershipApplication a JOIN FETCH a.user JOIN FETCH a.membershipPlan WHERE a.applicationId = :applicationId")
    Optional<MembershipApplication> findWithLockByApplicationId(@Param("applicationId") Long applicationId);

    @EntityGraph(attributePaths = {"membershipPlan", "reviewedBy"})
    List<MembershipApplication> findByUser_UserIdOrderBySubmittedAtDesc(Long userId);

    boolean existsByUser_UserIdAndApplicationStatusIn(Long userId, Collection<MembershipApplicationStatus> statuses);
}
