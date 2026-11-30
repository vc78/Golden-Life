package com.goldenlife.backend.modules.marketing.repository;

import com.goldenlife.backend.modules.marketing.entity.CampaignChannel;
import com.goldenlife.backend.modules.marketing.enums.CampaignChannelStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CampaignChannelRepository extends JpaRepository<CampaignChannel, Long> {

    List<CampaignChannel> findByCampaign_MarketingCampaignId(Long campaignId);

    Optional<CampaignChannel> findByCampaign_MarketingCampaignIdAndChannel_MarketingChannelId(Long campaignId, Long channelId);

    boolean existsByCampaign_MarketingCampaignIdAndChannel_MarketingChannelId(Long campaignId, Long channelId);

    Page<CampaignChannel> findByCampaign_MarketingCampaignId(Long campaignId, Pageable pageable);

    List<CampaignChannel> findByChannelStatus(CampaignChannelStatus status);
}
