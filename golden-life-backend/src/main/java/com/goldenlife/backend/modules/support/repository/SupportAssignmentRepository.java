package com.goldenlife.backend.modules.support.repository;

import com.goldenlife.backend.modules.support.entity.SupportAssignment;
import com.goldenlife.backend.modules.support.enums.AssignmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.*;
import java.util.*;

public interface SupportAssignmentRepository extends JpaRepository<SupportAssignment, Long> {
    List<SupportAssignment> findByTicket_SupportTicketIdOrderByAssignedAtDesc(Long ticketId);

    Page<SupportAssignment> findByAssignedTo_UserIdAndAssignmentStatusIn(Long agentId,
            Collection<AssignmentStatus> statuses, Pageable pageable);

    List<SupportAssignment> findByAssignedTo_UserIdAndAssignmentStatusIn(Long agentId,
            Collection<AssignmentStatus> statuses);
}
