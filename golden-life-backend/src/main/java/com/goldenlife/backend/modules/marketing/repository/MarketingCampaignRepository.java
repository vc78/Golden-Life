package com.goldenlife.backend.modules.marketing.repository;

import com.goldenlife.backend.modules.marketing.entity.MarketingCampaign;
import com.goldenlife.backend.modules.marketing.enums.CampaignStatus;
import com.goldenlife.backend.modules.marketing.enums.CampaignType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface MarketingCampaignRepository extends JpaRepository<MarketingCampaign, Long> {

    Optional<MarketingCampaign> findByCampaignCode(String campaignCode);

    boolean existsByCampaignCode(String campaignCode);

    Page<MarketingCampaign> findByCampaignStatus(CampaignStatus status, Pageable pageable);

    Page<MarketingCampaign> findByCampaignType(CampaignType type, Pageable pageable);

    @Query("SELECT c FROM MarketingCampaign c WHERE c.campaignStatus = 'ACTIVE' AND c.startDate <= :now AND (c.endDate IS NULL OR c.endDate >= :now)")
    Page<MarketingCampaign> findActiveCampaigns(@Param("now") LocalDateTime now, Pageable pageable);

    @Query("SELECT c FROM MarketingCampaign c WHERE c.campaignStatus = 'SCHEDULED' AND c.startDate > :now")
    Page<MarketingCampaign> findScheduledCampaigns(@Param("now") LocalDateTime now, Pageable pageable);

    @Query("SELECT c FROM MarketingCampaign c WHERE c.campaignStatus IN ('COMPLETED','CANCELLED') OR (c.endDate IS NOT NULL AND c.endDate < :now)")
    Page<MarketingCampaign> findExpiredOrCompletedCampaigns(@Param("now") LocalDateTime now, Pageable pageable);

    @Query("SELECT COUNT(c) FROM MarketingCampaign c WHERE c.campaignStatus = :status")
    long countByStatus(@Param("status") CampaignStatus status);
}
