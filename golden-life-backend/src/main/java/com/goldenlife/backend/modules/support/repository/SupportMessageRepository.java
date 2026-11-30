package com.goldenlife.backend.modules.support.repository;

import com.goldenlife.backend.modules.support.entity.SupportMessage;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SupportMessageRepository extends JpaRepository<SupportMessage, Long> {
    Page<SupportMessage> findByTicket_SupportTicketIdAndInternalFalseOrderByCreatedAtAsc(Long ticketId,
            Pageable pageable);

    Page<SupportMessage> findByTicket_SupportTicketIdOrderByCreatedAtAsc(Long ticketId, Pageable pageable);
}
