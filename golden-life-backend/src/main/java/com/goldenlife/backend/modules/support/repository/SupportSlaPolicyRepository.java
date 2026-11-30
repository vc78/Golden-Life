package com.goldenlife.backend.modules.support.repository;

import com.goldenlife.backend.modules.support.entity.SupportSlaPolicy;
import com.goldenlife.backend.modules.support.enums.TicketPriority;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.Optional;

public interface SupportSlaPolicyRepository extends JpaRepository<SupportSlaPolicy, Long> {
    @Query("SELECT s FROM SupportSlaPolicy s WHERE s.priorityCode = :priority " +
            "AND s.active = true " +
            "AND s.effectiveFrom <= :from " +
            "AND (s.effectiveUntil IS NULL OR s.effectiveUntil >= :until) " +
            "ORDER BY s.effectiveFrom DESC")
    Optional<SupportSlaPolicy> findFirstByPriorityCodeAndActiveTrueAndEffectiveFromLessThanEqualAndEffectiveUntilIsNullOrEffectiveUntilGreaterThanEqualOrderByEffectiveFromDesc(
            TicketPriority priority, LocalDateTime from, LocalDateTime until);

    Optional<SupportSlaPolicy> findFirstByPriorityCodeAndActiveTrueOrderByEffectiveFromDesc(TicketPriority priority);

    @Query("SELECT s FROM SupportSlaPolicy s WHERE s.active = true " +
            "AND s.effectiveFrom <= :currentDateTime " +
            "AND (s.effectiveUntil IS NULL OR s.effectiveUntil >= :currentDateTime) " +
            "ORDER BY s.effectiveFrom DESC")
    Optional<SupportSlaPolicy> findFirstActivePolicy(LocalDateTime currentDateTime);

    @Query("SELECT s FROM SupportSlaPolicy s WHERE s.priorityCode = :priority " +
            "AND s.active = true " +
            "AND s.effectiveFrom <= :currentDateTime " +
            "AND (s.effectiveUntil IS NULL OR s.effectiveUntil >= :currentDateTime) " +
            "ORDER BY s.effectiveFrom DESC")
    Optional<SupportSlaPolicy> findFirstActivePolicyByPriority(TicketPriority priority, LocalDateTime currentDateTime);
}
