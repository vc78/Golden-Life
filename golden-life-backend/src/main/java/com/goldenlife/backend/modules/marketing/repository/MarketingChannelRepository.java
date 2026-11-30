package com.goldenlife.backend.modules.marketing.repository;

import com.goldenlife.backend.modules.marketing.entity.MarketingChannel;
import com.goldenlife.backend.modules.marketing.enums.ChannelType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MarketingChannelRepository extends JpaRepository<MarketingChannel, Long> {

    Optional<MarketingChannel> findByChannelCode(String channelCode);

    boolean existsByChannelCode(String channelCode);
    boolean existsByChannelName(String channelName);

    List<MarketingChannel> findByIsActiveTrue();

    Page<MarketingChannel> findByChannelType(ChannelType channelType, Pageable pageable);
}
