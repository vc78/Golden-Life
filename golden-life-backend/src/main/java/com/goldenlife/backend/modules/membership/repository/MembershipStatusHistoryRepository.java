package com.goldenlife.backend.modules.membership.repository;

import com.goldenlife.backend.modules.membership.entity.MembershipStatusHistory;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MembershipStatusHistoryRepository extends JpaRepository<MembershipStatusHistory, Long> {

    @EntityGraph(attributePaths = {"changedBy"})
    List<MembershipStatusHistory> findByCustomerMembership_MembershipIdOrderByStatusHistoryIdAsc(Long membershipId);
}
