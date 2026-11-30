package com.goldenlife.backend.modules.marketing.repository;

import com.goldenlife.backend.modules.marketing.entity.CampaignAudience;
import com.goldenlife.backend.modules.marketing.enums.AudienceStatus;
import com.goldenlife.backend.modules.marketing.enums.AudienceType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CampaignAudienceRepository extends JpaRepository<CampaignAudience, Long> {

    List<CampaignAudience> findByCampaign_MarketingCampaignId(Long campaignId);

    Page<CampaignAudience> findByCampaign_MarketingCampaignId(Long campaignId, Pageable pageable);

    boolean existsByCampaign_MarketingCampaignIdAndAudienceName(Long campaignId, String audienceName);

    List<CampaignAudience> findByCampaign_MarketingCampaignIdAndAudienceStatus(Long campaignId, AudienceStatus status);

    List<CampaignAudience> findByAudienceType(AudienceType audienceType);
}
