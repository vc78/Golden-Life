package com.goldenlife.backend.modules.support.repository;

import com.goldenlife.backend.modules.support.entity.SupportSatisfactionSurvey;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface SupportSatisfactionSurveyRepository extends JpaRepository<SupportSatisfactionSurvey, Long> {
    Optional<SupportSatisfactionSurvey> findByTicket_SupportTicketId(Long ticketId);
}
