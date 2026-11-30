package com.goldenlife.backend.modules.marketing.repository;

import com.goldenlife.backend.modules.marketing.entity.Promotion;
import com.goldenlife.backend.modules.marketing.enums.PromotionStatus;
import com.goldenlife.backend.modules.marketing.enums.PromotionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface PromotionRepository extends JpaRepository<Promotion, Long> {

    Optional<Promotion> findByPromotionCode(String promotionCode);

    boolean existsByPromotionCode(String promotionCode);

    Page<Promotion> findByPromotionStatus(PromotionStatus status, Pageable pageable);

    Page<Promotion> findByPromotionType(PromotionType type, Pageable pageable);

    @Query("SELECT p FROM Promotion p WHERE p.promotionStatus = 'ACTIVE' AND p.startDate <= :now AND p.endDate >= :now")
    Page<Promotion> findActivePromotions(@Param("now") LocalDateTime now, Pageable pageable);

    @Query("SELECT COUNT(p) FROM Promotion p WHERE p.promotionStatus = :status")
    long countByStatus(@Param("status") PromotionStatus status);

    @Query("SELECT SUM(r.discountAmount) FROM CouponRedemption r WHERE r.promotion.promotionId = :promotionId AND r.redemptionStatus = 'APPLIED'")
    java.math.BigDecimal sumAppliedDiscountByPromotion(@Param("promotionId") Long promotionId);
}
