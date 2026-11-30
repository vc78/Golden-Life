package com.goldenlife.backend.modules.marketing.repository;

import com.goldenlife.backend.modules.marketing.entity.CampaignEvent;
import com.goldenlife.backend.modules.marketing.enums.CampaignEventType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public interface CampaignEventRepository extends JpaRepository<CampaignEvent, Long> {

    Page<CampaignEvent> findByCampaign_MarketingCampaignId(Long campaignId, Pageable pageable);

    @Query("SELECT COUNT(e) FROM CampaignEvent e WHERE e.campaign.marketingCampaignId = :campaignId AND e.eventType = :type")
    long countByCampaignAndEventType(@Param("campaignId") Long campaignId, @Param("type") CampaignEventType type);

    @Query("SELECT COUNT(DISTINCT e.user) FROM CampaignEvent e WHERE e.campaign.marketingCampaignId = :campaignId AND e.user IS NOT NULL")
    long countUniqueUsersByCampaign(@Param("campaignId") Long campaignId);

    @Query("SELECT COUNT(e) FROM CampaignEvent e WHERE e.campaign.marketingCampaignId = :campaignId AND e.eventTimestamp BETWEEN :from AND :to")
    long countByCampaignAndDateRange(@Param("campaignId") Long campaignId,
                                     @Param("from") LocalDateTime from,
                                     @Param("to") LocalDateTime to);
}
