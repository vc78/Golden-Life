package com.goldenlife.backend.modules.membership.repository;

import com.goldenlife.backend.modules.membership.entity.MembershipKitItem;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MembershipKitItemRepository extends JpaRepository<MembershipKitItem, Long> {

    @EntityGraph(attributePaths = {"variant"})
    List<MembershipKitItem> findByMembershipKit_MembershipKitIdOrderByMembershipKitItemIdAsc(Long kitId);

    Optional<MembershipKitItem> findByMembershipKitItemIdAndMembershipKit_MembershipKitId(Long itemId, Long kitId);

    Optional<MembershipKitItem> findByMembershipKit_MembershipKitIdAndVariant_VariantId(Long kitId, Long variantId);
}
