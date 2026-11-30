package com.goldenlife.backend.modules.marketing.repository;

import com.goldenlife.backend.modules.marketing.entity.CouponRedemption;
import com.goldenlife.backend.modules.marketing.enums.RedemptionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Optional;

@Repository
public interface CouponRedemptionRepository extends JpaRepository<CouponRedemption, Long> {

    Optional<CouponRedemption> findByIdempotencyKey(String idempotencyKey);

    boolean existsByIdempotencyKey(String idempotencyKey);

    @Query("SELECT COUNT(r) FROM CouponRedemption r WHERE r.couponCode.couponCodeId = :couponId AND r.redemptionStatus = 'APPLIED'")
    long countAppliedRedemptionsByCoupon(@Param("couponId") Long couponId);

    @Query("SELECT COUNT(r) FROM CouponRedemption r WHERE r.couponCode.couponCodeId = :couponId AND r.user.userId = :userId AND r.redemptionStatus = 'APPLIED'")
    long countAppliedRedemptionsByCouponAndUser(@Param("couponId") Long couponId, @Param("userId") Long userId);

    @Query("SELECT COUNT(r) FROM CouponRedemption r WHERE r.promotion.promotionId = :promotionId AND r.user.userId = :userId AND r.redemptionStatus = 'APPLIED'")
    long countAppliedRedemptionsByPromotionAndUser(@Param("promotionId") Long promotionId, @Param("userId") Long userId);

    Optional<CouponRedemption> findByCouponCode_CouponCodeIdAndOrder_OrderId(Long couponId, Long orderId);

    Page<CouponRedemption> findByUser_UserId(Long userId, Pageable pageable);

    Page<CouponRedemption> findByPromotion_PromotionId(Long promotionId, Pageable pageable);

    Page<CouponRedemption> findByCouponCode_CouponCodeId(Long couponCodeId, Pageable pageable);

    @Query("SELECT SUM(r.discountAmount) FROM CouponRedemption r WHERE r.promotion.promotionId = :promotionId AND r.redemptionStatus = 'APPLIED'")
    BigDecimal sumDiscountByPromotion(@Param("promotionId") Long promotionId);

    @Query("SELECT COUNT(r) FROM CouponRedemption r WHERE r.promotion.promotionId = :promotionId AND r.redemptionStatus = 'APPLIED'")
    long countAppliedByPromotion(@Param("promotionId") Long promotionId);

    @Query("SELECT COUNT(DISTINCT r.order.orderId) FROM CouponRedemption r WHERE r.couponCode.couponCodeId = :couponId AND r.redemptionStatus NOT IN ('PENDING','FAILED')")
    long countPendingOrActiveByCoupon(@Param("couponId") Long couponId);

    Page<CouponRedemption> findByRedemptionStatus(RedemptionStatus status, Pageable pageable);
}
