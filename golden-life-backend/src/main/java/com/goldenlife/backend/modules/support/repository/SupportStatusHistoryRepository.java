package com.goldenlife.backend.modules.support.repository;

import com.goldenlife.backend.modules.support.entity.SupportStatusHistory;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SupportStatusHistoryRepository extends JpaRepository<SupportStatusHistory, Long> {
    Page<SupportStatusHistory> findByTicket_SupportTicketIdOrderByChangedAtAsc(Long ticketId, Pageable pageable);
}
