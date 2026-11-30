package com.goldenlife.backend.modules.catalog.service.impl;

import com.goldenlife.backend.modules.catalog.constants.CatalogConstants;
import com.goldenlife.backend.modules.catalog.dto.request.ProductReviewModerationRequest;
import com.goldenlife.backend.modules.catalog.dto.request.ProductReviewRequest;
import com.goldenlife.backend.modules.catalog.dto.response.CatalogPagedResponse;
import com.goldenlife.backend.modules.catalog.dto.response.ProductRatingSummaryResponse;
import com.goldenlife.backend.modules.catalog.dto.response.ProductReviewResponse;
import com.goldenlife.backend.modules.catalog.entity.Product;
import com.goldenlife.backend.modules.catalog.entity.ProductReview;
import com.goldenlife.backend.modules.catalog.entity.ProductVariant;
import com.goldenlife.backend.modules.catalog.enums.ProductStatus;
import com.goldenlife.backend.modules.catalog.enums.ReviewStatus;
import com.goldenlife.backend.modules.catalog.exception.DuplicateProductException;
import com.goldenlife.backend.modules.catalog.exception.ProductNotAvailableException;
import com.goldenlife.backend.modules.catalog.exception.ProductNotFoundException;
import com.goldenlife.backend.modules.catalog.exception.ProductReviewNotFoundException;
import com.goldenlife.backend.modules.catalog.exception.ProductValidationException;
import com.goldenlife.backend.modules.catalog.exception.ProductVariantNotFoundException;
import com.goldenlife.backend.modules.catalog.integration.OrderPurchaseVerificationPort;
import com.goldenlife.backend.modules.catalog.mapper.CatalogMapper;
import com.goldenlife.backend.modules.catalog.repository.ProductRepository;
import com.goldenlife.backend.modules.catalog.repository.ProductReviewRepository;
import com.goldenlife.backend.modules.catalog.repository.ProductVariantRepository;
import com.goldenlife.backend.modules.catalog.service.ProductReviewService;
import com.goldenlife.backend.modules.catalog.validation.CatalogSlugHelper;
import com.goldenlife.backend.modules.security.exception.ResourceOwnershipViolationException;
import com.goldenlife.backend.modules.user.entity.CustomerProfile;
import com.goldenlife.backend.modules.user.entity.User;
import com.goldenlife.backend.modules.user.exception.UserNotFoundException;
import com.goldenlife.backend.modules.user.repository.CustomerProfileRepository;
import com.goldenlife.backend.modules.user.repository.UserRepository;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

@Service
public class ProductReviewServiceImpl implements ProductReviewService {

    private final ProductRepository productRepository;
    private final ProductVariantRepository variantRepository;
    private final ProductReviewRepository reviewRepository;
    private final CustomerProfileRepository customerProfileRepository;
    private final UserRepository userRepository;
    private final CatalogMapper catalogMapper;
    private final ObjectProvider<OrderPurchaseVerificationPort> orderPurchaseVerificationProvider;

    public ProductReviewServiceImpl(
            ProductRepository productRepository,
            ProductVariantRepository variantRepository,
            ProductReviewRepository reviewRepository,
            CustomerProfileRepository customerProfileRepository,
            UserRepository userRepository,
            CatalogMapper catalogMapper,
            ObjectProvider<OrderPurchaseVerificationPort> orderPurchaseVerificationProvider
    ) {
        this.productRepository = productRepository;
        this.variantRepository = variantRepository;
        this.reviewRepository = reviewRepository;
        this.customerProfileRepository = customerProfileRepository;
        this.userRepository = userRepository;
        this.catalogMapper = catalogMapper;
        this.orderPurchaseVerificationProvider = orderPurchaseVerificationProvider;
    }

    @Override
    @Transactional
    public ProductReviewResponse submitReview(Long userId, Long productId, ProductReviewRequest request) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with id: " + productId));
        if (product.getProductStatus() != ProductStatus.ACTIVE) {
            throw new ProductNotAvailableException("Reviews can only be submitted for active products");
        }

        CustomerProfile customerProfile = getOrCreateCustomerProfile(userId);
        if (reviewRepository.existsByProduct_ProductIdAndCustomerProfile_CustomerId(productId, customerProfile.getCustomerId())) {
            throw new DuplicateProductException("You have already reviewed this product");
        }

        ProductVariant variant = resolveOwnedVariant(productId, request.variantId());

        OrderPurchaseVerificationPort purchasePort = orderPurchaseVerificationProvider.getIfAvailable();
        boolean verifiedPurchase = purchasePort != null && purchasePort.hasCustomerPurchasedProduct(userId, productId);

        ProductReview review = new ProductReview();
        review.setProduct(product);
        review.setVariant(variant);
        review.setCustomerProfile(customerProfile);
        review.setRating(request.rating().byteValue());
        review.setReviewTitle(CatalogSlugHelper.trimToNull(request.reviewTitle()));
        review.setReviewComment(CatalogSlugHelper.trimToNull(request.reviewComment()));
        review.setVerifiedPurchase(verifiedPurchase);
        review.setReviewStatus(ReviewStatus.PENDING);

        return catalogMapper.toReviewResponse(reviewRepository.save(review));
    }

    @Override
    @Transactional
    public ProductReviewResponse updateOwnReview(
            Long userId,
            Long productId,
            Long reviewId,
            ProductReviewRequest request
    ) {
        CustomerProfile customerProfile = getOrCreateCustomerProfile(userId);
        ProductReview review = reviewRepository.findByReviewIdAndProduct_ProductId(reviewId, productId)
                .orElseThrow(() -> new ProductReviewNotFoundException("Product review not found with id: " + reviewId));

        if (!review.getCustomerProfile().getCustomerId().equals(customerProfile.getCustomerId())) {
            throw new ResourceOwnershipViolationException("You do not have permission to update another customer's review");
        }

        if (request.variantId() != null) {
            review.setVariant(resolveOwnedVariant(productId, request.variantId()));
        }
        review.setRating(request.rating().byteValue());
        review.setReviewTitle(CatalogSlugHelper.trimToNull(request.reviewTitle()));
        review.setReviewComment(CatalogSlugHelper.trimToNull(request.reviewComment()));
        review.setReviewStatus(ReviewStatus.PENDING);
        review.setModeratedBy(null);
        review.setModeratedAt(null);

        return catalogMapper.toReviewResponse(reviewRepository.save(review));
    }

    @Override
    @Transactional
    public void deleteOwnReview(Long userId, Long productId, Long reviewId) {
        CustomerProfile customerProfile = getOrCreateCustomerProfile(userId);
        ProductReview review = reviewRepository.findByReviewIdAndProduct_ProductId(reviewId, productId)
                .orElseThrow(() -> new ProductReviewNotFoundException("Product review not found with id: " + reviewId));

        if (!review.getCustomerProfile().getCustomerId().equals(customerProfile.getCustomerId())) {
            throw new ResourceOwnershipViolationException("You do not have permission to delete another customer's review");
        }
        reviewRepository.delete(review);
    }

    @Override
    @Transactional
    public ProductReviewResponse moderateReview(
            Long moderatorUserId,
            Long productId,
            Long reviewId,
            ProductReviewModerationRequest request
    ) {
        ProductReview review = reviewRepository.findByReviewIdAndProduct_ProductId(reviewId, productId)
                .orElseThrow(() -> new ProductReviewNotFoundException("Product review not found with id: " + reviewId));

        User moderator = userRepository.findById(moderatorUserId)
                .orElseThrow(() -> new UserNotFoundException("Moderator user not found"));

        review.setReviewStatus(request.status());
        review.setModeratedBy(moderator);
        review.setModeratedAt(LocalDateTime.now());

        return catalogMapper.toReviewResponse(reviewRepository.save(review));
    }

    @Override
    @Transactional(readOnly = true)
    public CatalogPagedResponse<ProductReviewResponse> getApprovedProductReviews(Long productId, Pageable pageable) {
        if (!productRepository.existsById(productId)) {
            throw new ProductNotFoundException("Product not found with id: " + productId);
        }
        Pageable bounded = normalizePageable(pageable);
        Page<ProductReviewResponse> page = reviewRepository
                .findByProduct_ProductIdAndReviewStatusOrderByCreatedAtDesc(productId, ReviewStatus.APPROVED, bounded)
                .map(catalogMapper::toReviewResponse);
        return catalogMapper.toPagedResponse(page);
    }

    @Override
    @Transactional(readOnly = true)
    public CatalogPagedResponse<ProductReviewResponse> getCustomerReviews(Long userId, Pageable pageable) {
        CustomerProfile customerProfile = customerProfileRepository.findByUser_UserId(userId)
                .orElse(null);
        Pageable bounded = normalizePageable(pageable);
        if (customerProfile == null) {
            return catalogMapper.toPagedResponse(Page.empty(bounded));
        }
        Page<ProductReviewResponse> page = reviewRepository
                .findByCustomerProfile_CustomerIdOrderByCreatedAtDesc(customerProfile.getCustomerId(), bounded)
                .map(catalogMapper::toReviewResponse);
        return catalogMapper.toPagedResponse(page);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductRatingSummaryResponse getProductRatingSummary(Long productId) {
        if (!productRepository.existsById(productId)) {
            throw new ProductNotFoundException("Product not found with id: " + productId);
        }
        Object[] row = reviewRepository.findApprovedRatingSummary(productId);
        if (row != null && row.length == 1 && row[0] instanceof Object[] inner) {
            row = inner;
        }
        BigDecimal avg = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        long count = 0L;
        if (row != null && row.length >= 2) {
            if (row[0] instanceof Number n) {
                avg = BigDecimal.valueOf(n.doubleValue()).setScale(2, RoundingMode.HALF_UP);
            }
            if (row[1] instanceof Number c) {
                count = c.longValue();
            }
        }
        return new ProductRatingSummaryResponse(productId, avg, count);
    }

    private CustomerProfile getOrCreateCustomerProfile(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));
        return customerProfileRepository.findByUser_UserId(userId)
                .orElseGet(() -> customerProfileRepository.save(new CustomerProfile(user)));
    }

    private ProductVariant resolveOwnedVariant(Long productId, Long variantId) {
        if (variantId == null) {
            return null;
        }
        ProductVariant variant = variantRepository.findById(variantId)
                .orElseThrow(() -> new ProductVariantNotFoundException("Variant not found with id: " + variantId));
        if (!variant.getProduct().getProductId().equals(productId)) {
            throw new ProductValidationException("Review variant does not belong to product " + productId);
        }
        return variant;
    }

    private Pageable normalizePageable(Pageable pageable) {
        if (pageable == null) {
            return PageRequest.of(0, 20);
        }
        return PageRequest.of(
                Math.max(0, pageable.getPageNumber()),
                Math.min(Math.max(1, pageable.getPageSize()), CatalogConstants.MAX_PAGE_SIZE)
        );
    }
}
