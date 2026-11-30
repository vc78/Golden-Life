package com.goldenlife.backend.modules.support.repository;

import com.goldenlife.backend.modules.support.entity.SupportEscalation;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SupportEscalationRepository extends JpaRepository<SupportEscalation, Long> {
    Page<SupportEscalation> findByTicket_SupportTicketIdOrderByEscalatedAtDesc(Long ticketId, Pageable pageable);
}
