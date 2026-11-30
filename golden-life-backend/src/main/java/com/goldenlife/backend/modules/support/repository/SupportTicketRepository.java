package com.goldenlife.backend.modules.support.repository;

import com.goldenlife.backend.modules.support.entity.SupportTicket;
import com.goldenlife.backend.modules.support.enums.TicketStatus;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;
import java.util.*;

public interface SupportTicketRepository
        extends JpaRepository<SupportTicket, Long>, JpaSpecificationExecutor<SupportTicket> {
    Optional<SupportTicket> findBySupportTicketId(Long id);

    Page<SupportTicket> findByUser_UserId(Long userId, Pageable pageable);

    long countByStatus(TicketStatus status);

    @Query("select t.status, count(t) from SupportTicket t group by t.status")
    List<Object[]> countByStatusGrouped();

    @Query("select t.priority, count(t) from SupportTicket t group by t.priority")
    List<Object[]> countByPriorityGrouped();

    @Query("select t.category.supportCategoryId, count(t) from SupportTicket t group by t.category.supportCategoryId")
    List<Object[]> countByCategoryGrouped();

    @Query("select t from SupportTicket t where t.status not in :closed and (t.resolvedAt is null)")
    Page<SupportTicket> findOpenTickets(@Param("closed") Collection<TicketStatus> closed, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from SupportTicket t where t.supportTicketId = :id")
    Optional<SupportTicket> findWithLock(@Param("id") Long id);
}
