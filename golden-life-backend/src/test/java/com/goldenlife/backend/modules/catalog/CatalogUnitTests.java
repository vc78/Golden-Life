package com.goldenlife.backend.modules.catalog;

import com.goldenlife.backend.modules.catalog.dto.request.BrandRequest;
import com.goldenlife.backend.modules.catalog.dto.request.CategoryRequest;
import com.goldenlife.backend.modules.catalog.dto.request.ProductReviewModerationRequest;
import com.goldenlife.backend.modules.catalog.dto.request.ProductReviewRequest;
import com.goldenlife.backend.modules.catalog.dto.request.ProductVariantRequest;
import com.goldenlife.backend.modules.catalog.dto.response.CategoryResponse;
import com.goldenlife.backend.modules.catalog.dto.response.ProductPriceResponse;
import com.goldenlife.backend.modules.catalog.dto.response.ProductReviewResponse;
import com.goldenlife.backend.modules.catalog.entity.Product;
import com.goldenlife.backend.modules.catalog.entity.ProductCategory;
import com.goldenlife.backend.modules.catalog.entity.ProductDiscount;
import com.goldenlife.backend.modules.catalog.entity.ProductReview;
import com.goldenlife.backend.modules.catalog.entity.ProductVariant;
import com.goldenlife.backend.modules.catalog.enums.DiscountType;
import com.goldenlife.backend.modules.catalog.enums.ProductStatus;
import com.goldenlife.backend.modules.catalog.enums.ReviewStatus;
import com.goldenlife.backend.modules.catalog.enums.UnitOfMeasure;
import com.goldenlife.backend.modules.catalog.exception.CategoryNotFoundException;
import com.goldenlife.backend.modules.catalog.exception.DuplicateProductException;
import com.goldenlife.backend.modules.catalog.exception.InvalidProductPriceException;
import com.goldenlife.backend.modules.catalog.exception.ProductValidationException;
import com.goldenlife.backend.modules.catalog.integration.OrderPurchaseVerificationPort;
import com.goldenlife.backend.modules.catalog.mapper.CatalogMapper;
import com.goldenlife.backend.modules.catalog.pricing.CatalogPricingService;
import com.goldenlife.backend.modules.catalog.repository.BrandRepository;
import com.goldenlife.backend.modules.catalog.repository.ProductCategoryRepository;
import com.goldenlife.backend.modules.catalog.repository.ProductDiscountRepository;
import com.goldenlife.backend.modules.catalog.repository.ProductPriceHistoryRepository;
import com.goldenlife.backend.modules.catalog.repository.ProductRepository;
import com.goldenlife.backend.modules.catalog.repository.ProductReviewRepository;
import com.goldenlife.backend.modules.catalog.repository.ProductVariantRepository;
import com.goldenlife.backend.modules.catalog.service.impl.BrandServiceImpl;
import com.goldenlife.backend.modules.catalog.service.impl.CategoryServiceImpl;
import com.goldenlife.backend.modules.catalog.service.impl.ProductReviewServiceImpl;
import com.goldenlife.backend.modules.catalog.service.impl.ProductVariantServiceImpl;
import com.goldenlife.backend.modules.security.exception.ResourceOwnershipViolationException;
import com.goldenlife.backend.modules.user.entity.CustomerProfile;
import com.goldenlife.backend.modules.user.entity.User;
import com.goldenlife.backend.modules.user.repository.CustomerProfileRepository;
import com.goldenlife.backend.modules.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CatalogUnitTests {

    private CatalogPricingService pricingService;
    private CatalogMapper catalogMapper;

    @Mock
    private ProductCategoryRepository categoryRepository;
    @Mock
    private BrandRepository brandRepository;
    @Mock
    private ProductRepository productRepository;
    @Mock
    private ProductVariantRepository variantRepository;
    @Mock
    private ProductDiscountRepository discountRepository;
    @Mock
    private ProductPriceHistoryRepository priceHistoryRepository;
    @Mock
    private ProductReviewRepository reviewRepository;
    @Mock
    private CustomerProfileRepository customerProfileRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private ObjectProvider<OrderPurchaseVerificationPort> purchaseVerificationProvider;

    private CategoryServiceImpl categoryService;
    private BrandServiceImpl brandService;
    private ProductVariantServiceImpl variantService;
    private ProductReviewServiceImpl reviewService;

    @BeforeEach
    void setUp() {
        pricingService = new CatalogPricingService();
        catalogMapper = new CatalogMapper();
        categoryService = new CategoryServiceImpl(categoryRepository, catalogMapper);
        brandService = new BrandServiceImpl(brandRepository, catalogMapper);
        variantService = new ProductVariantServiceImpl(
                productRepository,
                variantRepository,
                discountRepository,
                priceHistoryRepository,
                userRepository,
                pricingService,
                catalogMapper
        );
        reviewService = new ProductReviewServiceImpl(
                productRepository,
                variantRepository,
                reviewRepository,
                customerProfileRepository,
                userRepository,
                catalogMapper,
                purchaseVerificationProvider
        );
    }

    @Test
    @DisplayName("Pricing: validates MRP >= sellingPrice and rejects negative amounts")
    void validateVariantPrices() {
        assertDoesNotThrow(() -> pricingService.validateVariantPrices(
                new BigDecimal("250.00"), new BigDecimal("220.00"), new BigDecimal("140.00")));

        assertThrows(InvalidProductPriceException.class, () -> pricingService.validateVariantPrices(
                new BigDecimal("200.00"), new BigDecimal("250.00"), new BigDecimal("100.00")));

        assertThrows(InvalidProductPriceException.class, () -> pricingService.validateVariantPrices(
                new BigDecimal("-1.00"), new BigDecimal("0.00"), null));

        assertThrows(InvalidProductPriceException.class, () -> pricingService.validateVariantPrices(
                new BigDecimal("100.00"), new BigDecimal("90.00"), new BigDecimal("-5.00")));
    }

    @Test
    @DisplayName("Pricing: applies best active discount honoring minQuantity and max cap, plus GST estimation")
    void calculatePriceWithPercentageCapAndGst() {
        Product product = new Product();
        product.setGstRate(new BigDecimal("18.00"));

        ProductVariant variant = new ProductVariant();
        variant.setProduct(product);
        variant.setMrp(new BigDecimal("500.00"));
        variant.setSellingPrice(new BigDecimal("400.00"));

        ProductDiscount pctCapped = new ProductDiscount();
        pctCapped.setDiscountName("FESTIVE25");
        pctCapped.setDiscountType(DiscountType.PERCENTAGE);
        pctCapped.setDiscountValue(new BigDecimal("25.00")); // 25% of 400 = 100, capped at 60
        pctCapped.setMinimumQuantity(1);
        pctCapped.setMaximumDiscountAmount(new BigDecimal("60.00"));

        ProductDiscount bulkFlat = new ProductDiscount();
        bulkFlat.setDiscountName("BULK80");
        bulkFlat.setDiscountType(DiscountType.FIXED_AMOUNT);
        bulkFlat.setDiscountValue(new BigDecimal("80.00"));
        bulkFlat.setMinimumQuantity(3);

        // Quantity 1 -> only FESTIVE25 applies (60.00 off 400.00 = 340.00 effective; 160.00 savings vs MRP = 32.00%)
        ProductPriceResponse qty1 = pricingService.calculatePrice(variant, List.of(pctCapped, bulkFlat), 1);
        assertEquals(new BigDecimal("340.00"), qty1.effectivePrice());
        assertEquals(new BigDecimal("160.00"), qty1.discountAmount());
        assertEquals(new BigDecimal("32.00"), qty1.discountPercentage());
        assertEquals("FESTIVE25", qty1.appliedDiscountName());
        assertEquals(new BigDecimal("51.86"), qty1.estimatedTaxAmount());

        // Quantity 3 -> BULK80 beats FESTIVE25 (80.00 off 400.00 = 320.00 effective)
        ProductPriceResponse qty3 = pricingService.calculatePrice(variant, List.of(pctCapped, bulkFlat), 3);
        assertEquals(new BigDecimal("320.00"), qty3.effectivePrice());
        assertEquals("BULK80", qty3.appliedDiscountName());
    }

    @Test
    @DisplayName("Category: creates category, rejects missing parent, and prevents circular hierarchy")
    void categoryCreationAndCircularHierarchyPrevention() {
        when(categoryRepository.existsByCategorySlugIgnoreCase("spices-masalas")).thenReturn(false);
        when(categoryRepository.save(any(ProductCategory.class))).thenAnswer(inv -> {
            ProductCategory saved = inv.getArgument(0);
            ReflectionTestUtils.setField(saved, "categoryId", 10L);
            return saved;
        });

        CategoryResponse created = categoryService.createCategory(new CategoryRequest(
                null, "Spices & Masalas", null, "Whole and ground spices", null, 1, true
        ));
        assertEquals("spices-masalas", created.categorySlug());
        assertEquals(10L, created.categoryId());

        when(categoryRepository.existsByCategorySlugIgnoreCase("missing-parent-cat")).thenReturn(false);
        when(categoryRepository.findById(999L)).thenReturn(Optional.empty());
        assertThrows(CategoryNotFoundException.class, () -> categoryService.createCategory(
                new CategoryRequest(999L, "Missing Parent Cat", null, null, null, 0, true)
        ));

        // Circular hierarchy: category 1 -> parent 2 -> parent 1
        ProductCategory cat1 = new ProductCategory();
        ReflectionTestUtils.setField(cat1, "categoryId", 1L);
        cat1.setCategoryName("Parent");
        cat1.setCategorySlug("parent");

        ProductCategory cat2 = new ProductCategory();
        ReflectionTestUtils.setField(cat2, "categoryId", 2L);
        cat2.setCategoryName("Child");
        cat2.setCategorySlug("child");
        cat2.setParentCategory(cat1);

        when(categoryRepository.findById(1L)).thenReturn(Optional.of(cat1));
        when(categoryRepository.existsByCategorySlugIgnoreCaseAndCategoryIdNot("parent", 1L)).thenReturn(false);
        when(categoryRepository.findById(2L)).thenReturn(Optional.of(cat2));

        assertThrows(ProductValidationException.class, () -> categoryService.updateCategory(
                1L, new CategoryRequest(2L, "Parent", "parent", null, null, 0, true)
        ));
    }

    @Test
    @DisplayName("Brand: rejects duplicate brand name and duplicate brand slug")
    void brandDuplicateValidation() {
        when(brandRepository.existsByBrandNameIgnoreCase("Golden Harvest")).thenReturn(true);
        assertThrows(DuplicateProductException.class, () -> brandService.createBrand(
                new BrandRequest("Golden Harvest", null, null, null, null, "India", true)
        ));

        when(brandRepository.existsByBrandNameIgnoreCase("Fresh Leaf")).thenReturn(false);
        when(brandRepository.existsByBrandSlugIgnoreCase("fresh-leaf")).thenReturn(true);
        assertThrows(DuplicateProductException.class, () -> brandService.createBrand(
                new BrandRequest("Fresh Leaf", "fresh-leaf", null, null, null, "India", true)
        ));
    }

    @Test
    @DisplayName("Variant: rejects duplicate SKU and mismatched product association on update")
    void variantDuplicateSkuAndProductMismatch() {
        Product product = new Product();
        ReflectionTestUtils.setField(product, "productId", 100L);
        when(productRepository.findById(100L)).thenReturn(Optional.of(product));
        when(variantRepository.existsBySkuIgnoreCase("GL-TURM-100G")).thenReturn(true);

        ProductVariantRequest request = new ProductVariantRequest(
                "gl-turm-100g", null, "100g Pack", new BigDecimal("100.000"),
                UnitOfMeasure.GRAM, new BigDecimal("50.00"), new BigDecimal("45.00"),
                new BigDecimal("30.00"), true, "Initial"
        );
        assertThrows(DuplicateProductException.class, () -> variantService.createVariant(100L, request, 1L));

        Product otherProduct = new Product();
        ReflectionTestUtils.setField(otherProduct, "productId", 200L);
        ProductVariant existingVariant = new ProductVariant();
        ReflectionTestUtils.setField(existingVariant, "variantId", 5L);
        existingVariant.setProduct(otherProduct);

        when(variantRepository.findWithProductById(5L)).thenReturn(Optional.of(existingVariant));
        assertThrows(ProductValidationException.class, () -> variantService.updateVariant(100L, 5L, request, 1L));
    }

    @Test
    @DisplayName("Review: defaults verifiedPurchase to false without Order port, blocks cross-customer edits, allows moderation")
    void reviewVerifiedPurchaseOwnershipAndModeration() {
        Product activeProduct = new Product();
        ReflectionTestUtils.setField(activeProduct, "productId", 11L);
        activeProduct.setProductName("Organic Honey");
        activeProduct.setProductStatus(ProductStatus.ACTIVE);

        User ownerUser = new User();
        ReflectionTestUtils.setField(ownerUser, "userId", 50L);
        ownerUser.setFullName("Asha");
        CustomerProfile ownerProfile = new CustomerProfile();
        ReflectionTestUtils.setField(ownerProfile, "customerId", 500L);
        ownerProfile.setUser(ownerUser);

        User otherUser = new User();
        ReflectionTestUtils.setField(otherUser, "userId", 60L);
        CustomerProfile otherProfile = new CustomerProfile();
        ReflectionTestUtils.setField(otherProfile, "customerId", 600L);
        otherProfile.setUser(otherUser);

        when(productRepository.findById(11L)).thenReturn(Optional.of(activeProduct));
        when(userRepository.findById(50L)).thenReturn(Optional.of(ownerUser));
        when(customerProfileRepository.findByUser_UserId(50L)).thenReturn(Optional.of(ownerProfile));
        when(reviewRepository.existsByProduct_ProductIdAndCustomerProfile_CustomerId(11L, 500L)).thenReturn(false);
        when(purchaseVerificationProvider.getIfAvailable()).thenReturn(null);
        when(reviewRepository.save(any(ProductReview.class))).thenAnswer(inv -> {
            ProductReview saved = inv.getArgument(0);
            ReflectionTestUtils.setField(saved, "reviewId", 77L);
            return saved;
        });

        ProductReviewResponse created = reviewService.submitReview(
                50L, 11L, new ProductReviewRequest(null, 5, "Pure honey", "Great taste")
        );
        assertFalse(created.verifiedPurchase());
        assertEquals(ReviewStatus.PENDING, created.reviewStatus());

        // Cross-customer edit blocked
        ProductReview storedReview = new ProductReview();
        ReflectionTestUtils.setField(storedReview, "reviewId", 77L);
        storedReview.setProduct(activeProduct);
        storedReview.setCustomerProfile(ownerProfile);
        when(customerProfileRepository.findByUser_UserId(60L)).thenReturn(Optional.of(otherProfile));
        when(userRepository.findById(60L)).thenReturn(Optional.of(otherUser));
        when(reviewRepository.findByReviewIdAndProduct_ProductId(77L, 11L)).thenReturn(Optional.of(storedReview));

        assertThrows(ResourceOwnershipViolationException.class, () -> reviewService.updateOwnReview(
                60L, 11L, 77L, new ProductReviewRequest(null, 1, "Hijack", "Not allowed")
        ));

        // Moderation succeeds
        User moderator = new User();
        ReflectionTestUtils.setField(moderator, "userId", 1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(moderator));
        ProductReviewResponse moderated = reviewService.moderateReview(
                1L, 11L, 77L, new ProductReviewModerationRequest(ReviewStatus.APPROVED)
        );
        assertEquals(ReviewStatus.APPROVED, moderated.reviewStatus());
        assertEquals(1L, storedReview.getModeratedBy().getUserId());
        assertNotNull(storedReview.getModeratedAt());
    }
}
