package com.goldenlife.backend.modules.catalog.controller;

import com.goldenlife.backend.common.response.ApiResponse;
import com.goldenlife.backend.modules.catalog.dto.request.ProductReviewRequest;
import com.goldenlife.backend.modules.catalog.dto.response.CatalogPagedResponse;
import com.goldenlife.backend.modules.catalog.dto.response.ProductReviewResponse;
import com.goldenlife.backend.modules.catalog.service.ProductReviewService;
import com.goldenlife.backend.modules.security.service.SecurityContextUserResolver;
import com.goldenlife.backend.modules.user.entity.User;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/catalog")
public class CatalogCustomerReviewController {

    private final ProductReviewService reviewService;
    private final SecurityContextUserResolver userResolver;

    public CatalogCustomerReviewController(
            ProductReviewService reviewService,
            SecurityContextUserResolver userResolver
    ) {
        this.reviewService = reviewService;
        this.userResolver = userResolver;
    }

    @PostMapping("/products/{productId:\\d+}/reviews")
    public ResponseEntity<ApiResponse<ProductReviewResponse>> submitReview(
            @PathVariable Long productId,
            @Valid @RequestBody ProductReviewRequest request,
            Authentication authentication
    ) {
        User currentUser = userResolver.requireActiveAuthenticatedUser(authentication);
        ProductReviewResponse created = reviewService.submitReview(currentUser.getUserId(), productId, request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Review submitted for moderation", created));
    }

    @PatchMapping("/products/{productId:\\d+}/reviews/{reviewId:\\d+}")
    public ResponseEntity<ApiResponse<ProductReviewResponse>> updateOwnReview(
            @PathVariable Long productId,
            @PathVariable Long reviewId,
            @Valid @RequestBody ProductReviewRequest request,
            Authentication authentication
    ) {
        User currentUser = userResolver.requireActiveAuthenticatedUser(authentication);
        ProductReviewResponse updated = reviewService.updateOwnReview(currentUser.getUserId(), productId, reviewId, request);
        return ResponseEntity.ok(ApiResponse.success("Review updated and pending moderation", updated));
    }

    @DeleteMapping("/products/{productId:\\d+}/reviews/{reviewId:\\d+}")
    public ResponseEntity<Void> deleteOwnReview(
            @PathVariable Long productId,
            @PathVariable Long reviewId,
            Authentication authentication
    ) {
        User currentUser = userResolver.requireActiveAuthenticatedUser(authentication);
        reviewService.deleteOwnReview(currentUser.getUserId(), productId, reviewId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/reviews/me")
    public ResponseEntity<ApiResponse<CatalogPagedResponse<ProductReviewResponse>>> getMyReviews(
            @PageableDefault(size = 20) Pageable pageable,
            Authentication authentication
    ) {
        User currentUser = userResolver.requireActiveAuthenticatedUser(authentication);
        return ResponseEntity.ok(ApiResponse.success(
                "Customer reviews retrieved",
                reviewService.getCustomerReviews(currentUser.getUserId(), pageable)
        ));
    }
}
