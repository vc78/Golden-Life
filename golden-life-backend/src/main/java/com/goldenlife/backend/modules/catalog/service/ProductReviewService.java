package com.goldenlife.backend.modules.catalog.service;

import com.goldenlife.backend.modules.catalog.dto.request.ProductReviewModerationRequest;
import com.goldenlife.backend.modules.catalog.dto.request.ProductReviewRequest;
import com.goldenlife.backend.modules.catalog.dto.response.CatalogPagedResponse;
import com.goldenlife.backend.modules.catalog.dto.response.ProductRatingSummaryResponse;
import com.goldenlife.backend.modules.catalog.dto.response.ProductReviewResponse;
import org.springframework.data.domain.Pageable;

public interface ProductReviewService {

    ProductReviewResponse submitReview(Long userId, Long productId, ProductReviewRequest request);

    ProductReviewResponse updateOwnReview(Long userId, Long productId, Long reviewId, ProductReviewRequest request);

    void deleteOwnReview(Long userId, Long productId, Long reviewId);

    ProductReviewResponse moderateReview(Long moderatorUserId, Long productId, Long reviewId, ProductReviewModerationRequest request);

    CatalogPagedResponse<ProductReviewResponse> getApprovedProductReviews(Long productId, Pageable pageable);

    CatalogPagedResponse<ProductReviewResponse> getCustomerReviews(Long userId, Pageable pageable);

    ProductRatingSummaryResponse getProductRatingSummary(Long productId);
}
