package com.goldenlife.backend.modules.support.repository;

import com.goldenlife.backend.modules.support.entity.SupportInternalNote;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SupportInternalNoteRepository extends JpaRepository<SupportInternalNote, Long> {
    Page<SupportInternalNote> findByTicket_SupportTicketIdOrderByCreatedAtDesc(Long ticketId, Pageable pageable);
}
