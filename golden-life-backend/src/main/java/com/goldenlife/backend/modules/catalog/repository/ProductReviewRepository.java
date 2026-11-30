package com.goldenlife.backend.modules.catalog.repository;

import com.goldenlife.backend.modules.catalog.entity.ProductReview;
import com.goldenlife.backend.modules.catalog.enums.ReviewStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ProductReviewRepository extends JpaRepository<ProductReview, Long> {

    Page<ProductReview> findByProduct_ProductIdAndReviewStatusOrderByCreatedAtDesc(
            Long productId,
            ReviewStatus status,
            Pageable pageable
    );

    Page<ProductReview> findByCustomerProfile_CustomerIdOrderByCreatedAtDesc(Long customerId, Pageable pageable);

    boolean existsByProduct_ProductIdAndCustomerProfile_CustomerId(Long productId, Long customerId);

    Optional<ProductReview> findByReviewIdAndProduct_ProductId(Long reviewId, Long productId);

    @Query("""
            SELECT COALESCE(AVG(r.rating), 0), COUNT(r)
            FROM ProductReview r
            WHERE r.product.productId = :productId
              AND r.reviewStatus = com.goldenlife.backend.modules.catalog.enums.ReviewStatus.APPROVED
            """)
    Object[] findApprovedRatingSummary(@Param("productId") Long productId);
}
