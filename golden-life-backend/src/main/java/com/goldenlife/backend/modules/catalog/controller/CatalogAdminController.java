package com.goldenlife.backend.modules.catalog.controller;

import com.goldenlife.backend.common.response.ApiResponse;
import com.goldenlife.backend.modules.catalog.constants.CatalogConstants;
import com.goldenlife.backend.modules.catalog.dto.request.BrandRequest;
import com.goldenlife.backend.modules.catalog.dto.request.CategoryRequest;
import com.goldenlife.backend.modules.catalog.dto.request.ProductAttributeValueRequest;
import com.goldenlife.backend.modules.catalog.dto.request.ProductCreateRequest;
import com.goldenlife.backend.modules.catalog.dto.request.ProductDiscountRequest;
import com.goldenlife.backend.modules.catalog.dto.request.ProductImageRequest;
import com.goldenlife.backend.modules.catalog.dto.request.ProductReviewModerationRequest;
import com.goldenlife.backend.modules.catalog.dto.request.ProductSearchRequest;
import com.goldenlife.backend.modules.catalog.dto.request.ProductStatusUpdateRequest;
import com.goldenlife.backend.modules.catalog.dto.request.ProductTagRequest;
import com.goldenlife.backend.modules.catalog.dto.request.ProductUpdateRequest;
import com.goldenlife.backend.modules.catalog.dto.request.ProductVariantRequest;
import com.goldenlife.backend.modules.catalog.dto.response.BrandResponse;
import com.goldenlife.backend.modules.catalog.dto.response.CatalogPagedResponse;
import com.goldenlife.backend.modules.catalog.dto.response.CategoryResponse;
import com.goldenlife.backend.modules.catalog.dto.response.ProductAttributeResponse;
import com.goldenlife.backend.modules.catalog.dto.response.ProductImageResponse;
import com.goldenlife.backend.modules.catalog.dto.response.ProductResponse;
import com.goldenlife.backend.modules.catalog.dto.response.ProductReviewResponse;
import com.goldenlife.backend.modules.catalog.dto.response.ProductSummaryResponse;
import com.goldenlife.backend.modules.catalog.dto.response.ProductTagResponse;
import com.goldenlife.backend.modules.catalog.dto.response.ProductVariantResponse;
import com.goldenlife.backend.modules.catalog.enums.ProductStatus;
import com.goldenlife.backend.modules.catalog.enums.ProductType;
import com.goldenlife.backend.modules.catalog.service.BrandService;
import com.goldenlife.backend.modules.catalog.service.CategoryService;
import com.goldenlife.backend.modules.catalog.service.ProductAttributeService;
import com.goldenlife.backend.modules.catalog.service.ProductImageService;
import com.goldenlife.backend.modules.catalog.service.ProductReviewService;
import com.goldenlife.backend.modules.catalog.service.ProductService;
import com.goldenlife.backend.modules.catalog.service.ProductTagService;
import com.goldenlife.backend.modules.catalog.service.ProductVariantService;
import com.goldenlife.backend.modules.security.service.AuthorizationEvaluationService;
import com.goldenlife.backend.modules.security.service.SecurityContextUserResolver;
import com.goldenlife.backend.modules.user.entity.User;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/catalog/admin")
public class CatalogAdminController {

    private final ProductService productService;
    private final CategoryService categoryService;
    private final BrandService brandService;
    private final ProductVariantService variantService;
    private final ProductImageService imageService;
    private final ProductAttributeService attributeService;
    private final ProductTagService tagService;
    private final ProductReviewService reviewService;
    private final AuthorizationEvaluationService evaluationService;
    private final SecurityContextUserResolver userResolver;

    public CatalogAdminController(
            ProductService productService,
            CategoryService categoryService,
            BrandService brandService,
            ProductVariantService variantService,
            ProductImageService imageService,
            ProductAttributeService attributeService,
            ProductTagService tagService,
            ProductReviewService reviewService,
            AuthorizationEvaluationService evaluationService,
            SecurityContextUserResolver userResolver
    ) {
        this.productService = productService;
        this.categoryService = categoryService;
        this.brandService = brandService;
        this.variantService = variantService;
        this.imageService = imageService;
        this.attributeService = attributeService;
        this.tagService = tagService;
        this.reviewService = reviewService;
        this.evaluationService = evaluationService;
        this.userResolver = userResolver;
    }

    @GetMapping("/products")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasAuthority('PRODUCT_VIEW')")
    public ResponseEntity<ApiResponse<CatalogPagedResponse<ProductSummaryResponse>>> listAllProducts(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long brandId,
            @RequestParam(required = false) ProductType productType,
            @RequestParam(required = false) ProductStatus productStatus,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable,
            Authentication authentication
    ) {
        evaluationService.requirePermission(authentication, CatalogConstants.PERMISSION_PRODUCT_VIEW);
        ProductSearchRequest filter = new ProductSearchRequest(
                query, categoryId, brandId, productType, productStatus, null, null, null, null, null, null
        );
        return ResponseEntity.ok(ApiResponse.success(
                "Admin products retrieved",
                productService.searchAdminProducts(filter, pageable)
        ));
    }

    @GetMapping("/products/{productId:\\d+}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasAuthority('PRODUCT_VIEW')")
    public ResponseEntity<ApiResponse<ProductResponse>> getAdminProductDetail(
            @PathVariable Long productId,
            Authentication authentication
    ) {
        evaluationService.requirePermission(authentication, CatalogConstants.PERMISSION_PRODUCT_VIEW);
        return ResponseEntity.ok(ApiResponse.success(
                "Admin product details retrieved",
                productService.getAdminProductDetail(productId)
        ));
    }

    @PostMapping("/products")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasAuthority('PRODUCT_CREATE')")
    public ResponseEntity<ApiResponse<ProductResponse>> createProduct(
            @Valid @RequestBody ProductCreateRequest request,
            Authentication authentication
    ) {
        evaluationService.requirePermission(authentication, CatalogConstants.PERMISSION_PRODUCT_CREATE);
        ProductResponse created = productService.createProduct(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Product created successfully", created));
    }

    @PatchMapping("/products/{productId:\\d+}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasAuthority('PRODUCT_UPDATE')")
    public ResponseEntity<ApiResponse<ProductResponse>> updateProduct(
            @PathVariable Long productId,
            @Valid @RequestBody ProductUpdateRequest request,
            Authentication authentication
    ) {
        evaluationService.requirePermission(authentication, CatalogConstants.PERMISSION_PRODUCT_UPDATE);
        return ResponseEntity.ok(ApiResponse.success(
                "Product updated successfully",
                productService.updateProduct(productId, request)
        ));
    }

    @PatchMapping("/products/{productId:\\d+}/status")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasAuthority('PRODUCT_UPDATE')")
    public ResponseEntity<ApiResponse<ProductResponse>> updateProductStatus(
            @PathVariable Long productId,
            @Valid @RequestBody ProductStatusUpdateRequest request,
            Authentication authentication
    ) {
        evaluationService.requirePermission(authentication, CatalogConstants.PERMISSION_PRODUCT_UPDATE);
        return ResponseEntity.ok(ApiResponse.success(
                "Product status updated successfully",
                productService.updateProductStatus(productId, request.status())
        ));
    }

    @PostMapping("/products/{productId:\\d+}/discounts")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasAuthority('PRODUCT_UPDATE')")
    public ResponseEntity<ApiResponse<Void>> createProductDiscount(
            @PathVariable Long productId,
            @Valid @RequestBody ProductDiscountRequest request,
            Authentication authentication
    ) {
        evaluationService.requirePermission(authentication, CatalogConstants.PERMISSION_PRODUCT_UPDATE);
        User actor = userResolver.requireActiveAuthenticatedUser(authentication);
        productService.createProductDiscount(productId, request, actor.getUserId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Product discount created", null));
    }

    @GetMapping("/categories")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasAuthority('PRODUCT_VIEW')")
    public ResponseEntity<ApiResponse<List<CategoryResponse>>> listAllCategories(Authentication authentication) {
        evaluationService.requirePermission(authentication, CatalogConstants.PERMISSION_PRODUCT_VIEW);
        return ResponseEntity.ok(ApiResponse.success("Categories retrieved", categoryService.getAllCategories()));
    }

    @PostMapping("/categories")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasAuthority('PRODUCT_CREATE')")
    public ResponseEntity<ApiResponse<CategoryResponse>> createCategory(
            @Valid @RequestBody CategoryRequest request,
            Authentication authentication
    ) {
        evaluationService.requirePermission(authentication, CatalogConstants.PERMISSION_PRODUCT_CREATE);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Category created successfully", categoryService.createCategory(request)));
    }

    @PatchMapping("/categories/{categoryId:\\d+}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasAuthority('PRODUCT_UPDATE')")
    public ResponseEntity<ApiResponse<CategoryResponse>> updateCategory(
            @PathVariable Long categoryId,
            @Valid @RequestBody CategoryRequest request,
            Authentication authentication
    ) {
        evaluationService.requirePermission(authentication, CatalogConstants.PERMISSION_PRODUCT_UPDATE);
        return ResponseEntity.ok(ApiResponse.success(
                "Category updated successfully",
                categoryService.updateCategory(categoryId, request)
        ));
    }

    @GetMapping("/brands")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasAuthority('PRODUCT_VIEW')")
    public ResponseEntity<ApiResponse<List<BrandResponse>>> listAllBrands(Authentication authentication) {
        evaluationService.requirePermission(authentication, CatalogConstants.PERMISSION_PRODUCT_VIEW);
        return ResponseEntity.ok(ApiResponse.success("Brands retrieved", brandService.getAllBrands()));
    }

    @PostMapping("/brands")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasAuthority('PRODUCT_CREATE')")
    public ResponseEntity<ApiResponse<BrandResponse>> createBrand(
            @Valid @RequestBody BrandRequest request,
            Authentication authentication
    ) {
        evaluationService.requirePermission(authentication, CatalogConstants.PERMISSION_PRODUCT_CREATE);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Brand created successfully", brandService.createBrand(request)));
    }

    @PatchMapping("/brands/{brandId:\\d+}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasAuthority('PRODUCT_UPDATE')")
    public ResponseEntity<ApiResponse<BrandResponse>> updateBrand(
            @PathVariable Long brandId,
            @Valid @RequestBody BrandRequest request,
            Authentication authentication
    ) {
        evaluationService.requirePermission(authentication, CatalogConstants.PERMISSION_PRODUCT_UPDATE);
        return ResponseEntity.ok(ApiResponse.success(
                "Brand updated successfully",
                brandService.updateBrand(brandId, request)
        ));
    }

    @PostMapping("/products/{productId:\\d+}/variants")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasAuthority('PRODUCT_CREATE')")
    public ResponseEntity<ApiResponse<ProductVariantResponse>> createVariant(
            @PathVariable Long productId,
            @Valid @RequestBody ProductVariantRequest request,
            Authentication authentication
    ) {
        evaluationService.requirePermission(authentication, CatalogConstants.PERMISSION_PRODUCT_CREATE);
        User actor = userResolver.requireActiveAuthenticatedUser(authentication);
        ProductVariantResponse created = variantService.createVariant(productId, request, actor.getUserId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Product variant created", created));
    }

    @PatchMapping("/products/{productId:\\d+}/variants/{variantId:\\d+}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasAuthority('PRODUCT_UPDATE')")
    public ResponseEntity<ApiResponse<ProductVariantResponse>> updateVariant(
            @PathVariable Long productId,
            @PathVariable Long variantId,
            @Valid @RequestBody ProductVariantRequest request,
            Authentication authentication
    ) {
        evaluationService.requirePermission(authentication, CatalogConstants.PERMISSION_PRODUCT_UPDATE);
        User actor = userResolver.requireActiveAuthenticatedUser(authentication);
        return ResponseEntity.ok(ApiResponse.success(
                "Product variant updated",
                variantService.updateVariant(productId, variantId, request, actor.getUserId())
        ));
    }

    @PostMapping("/products/{productId:\\d+}/images")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasAuthority('PRODUCT_UPDATE')")
    public ResponseEntity<ApiResponse<ProductImageResponse>> addImage(
            @PathVariable Long productId,
            @Valid @RequestBody ProductImageRequest request,
            Authentication authentication
    ) {
        evaluationService.requirePermission(authentication, CatalogConstants.PERMISSION_PRODUCT_UPDATE);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Product image associated", imageService.addImage(productId, request)));
    }

    @PatchMapping("/products/{productId:\\d+}/images/{imageId:\\d+}/primary")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasAuthority('PRODUCT_UPDATE')")
    public ResponseEntity<ApiResponse<ProductImageResponse>> setPrimaryImage(
            @PathVariable Long productId,
            @PathVariable Long imageId,
            Authentication authentication
    ) {
        evaluationService.requirePermission(authentication, CatalogConstants.PERMISSION_PRODUCT_UPDATE);
        return ResponseEntity.ok(ApiResponse.success(
                "Primary product image updated",
                imageService.setPrimaryImage(productId, imageId)
        ));
    }

    @DeleteMapping("/products/{productId:\\d+}/images/{imageId:\\d+}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasAuthority('PRODUCT_UPDATE')")
    public ResponseEntity<Void> deleteImage(
            @PathVariable Long productId,
            @PathVariable Long imageId,
            Authentication authentication
    ) {
        evaluationService.requirePermission(authentication, CatalogConstants.PERMISSION_PRODUCT_UPDATE);
        imageService.deleteImage(productId, imageId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/products/{productId:\\d+}/attributes")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasAuthority('PRODUCT_UPDATE')")
    public ResponseEntity<ApiResponse<ProductAttributeResponse>> assignAttributeValue(
            @PathVariable Long productId,
            @Valid @RequestBody ProductAttributeValueRequest request,
            Authentication authentication
    ) {
        evaluationService.requirePermission(authentication, CatalogConstants.PERMISSION_PRODUCT_UPDATE);
        return ResponseEntity.ok(ApiResponse.success(
                "Product attribute saved",
                attributeService.assignAttributeValue(productId, request)
        ));
    }

    @PostMapping("/tags")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasAuthority('PRODUCT_CREATE')")
    public ResponseEntity<ApiResponse<ProductTagResponse>> createTag(
            @Valid @RequestBody ProductTagRequest request,
            Authentication authentication
    ) {
        evaluationService.requirePermission(authentication, CatalogConstants.PERMISSION_PRODUCT_CREATE);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Tag created", tagService.createTag(request)));
    }

    @PostMapping("/products/{productId:\\d+}/tags/{tagId:\\d+}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasAuthority('PRODUCT_UPDATE')")
    public ResponseEntity<ApiResponse<List<ProductTagResponse>>> assignTagToProduct(
            @PathVariable Long productId,
            @PathVariable Long tagId,
            Authentication authentication
    ) {
        evaluationService.requirePermission(authentication, CatalogConstants.PERMISSION_PRODUCT_UPDATE);
        return ResponseEntity.ok(ApiResponse.success(
                "Tag assigned to product",
                tagService.assignTagToProduct(productId, tagId)
        ));
    }

    @DeleteMapping("/products/{productId:\\d+}/tags/{tagId:\\d+}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasAuthority('PRODUCT_UPDATE')")
    public ResponseEntity<Void> removeTagFromProduct(
            @PathVariable Long productId,
            @PathVariable Long tagId,
            Authentication authentication
    ) {
        evaluationService.requirePermission(authentication, CatalogConstants.PERMISSION_PRODUCT_UPDATE);
        tagService.removeTagFromProduct(productId, tagId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/products/{productId:\\d+}/reviews/{reviewId:\\d+}/moderate")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasAuthority('PRODUCT_UPDATE')")
    public ResponseEntity<ApiResponse<ProductReviewResponse>> moderateReview(
            @PathVariable Long productId,
            @PathVariable Long reviewId,
            @Valid @RequestBody ProductReviewModerationRequest request,
            Authentication authentication
    ) {
        evaluationService.requirePermission(authentication, CatalogConstants.PERMISSION_PRODUCT_UPDATE);
        User moderator = userResolver.requireActiveAuthenticatedUser(authentication);
        return ResponseEntity.ok(ApiResponse.success(
                "Review moderated successfully",
                reviewService.moderateReview(moderator.getUserId(), productId, reviewId, request)
        ));
    }
}
