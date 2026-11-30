package com.goldenlife.backend.modules.support.repository;

import com.goldenlife.backend.modules.support.entity.SupportAttachment;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SupportAttachmentRepository extends JpaRepository<SupportAttachment, Long> {
    Page<SupportAttachment> findByTicket_SupportTicketIdOrderByUploadedAtDesc(Long ticketId, Pageable pageable);
}
