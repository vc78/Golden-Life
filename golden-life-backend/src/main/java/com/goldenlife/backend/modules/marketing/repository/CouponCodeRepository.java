package com.goldenlife.backend.modules.marketing.repository;

import com.goldenlife.backend.modules.marketing.entity.CouponCode;
import com.goldenlife.backend.modules.marketing.enums.CouponStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface CouponCodeRepository extends JpaRepository<CouponCode, Long> {

    Optional<CouponCode> findByCouponCode(String couponCode);

    boolean existsByCouponCode(String couponCode);

    Page<CouponCode> findByPromotion_PromotionId(Long promotionId, Pageable pageable);

    Page<CouponCode> findByCouponStatus(CouponStatus status, Pageable pageable);

    @Query("SELECT c FROM CouponCode c WHERE c.couponCode = :code AND c.couponStatus = 'ACTIVE' AND c.validFrom <= :now AND c.validUntil >= :now")
    Optional<CouponCode> findValidActiveCoupon(@Param("code") String code, @Param("now") LocalDateTime now);

    @Query("SELECT COUNT(c) FROM CouponCode c WHERE c.promotion.promotionId = :promotionId AND c.couponStatus = 'ACTIVE'")
    long countActiveCouponsByPromotion(@Param("promotionId") Long promotionId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM CouponCode c WHERE c.couponCode = :code")
    Optional<CouponCode> findByCouponCodeForUpdate(@Param("code") String code);
}
