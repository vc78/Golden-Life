package com.goldenlife.backend.modules.catalog.controller;

import com.goldenlife.backend.common.response.ApiResponse;
import com.goldenlife.backend.modules.catalog.dto.request.ProductSearchRequest;
import com.goldenlife.backend.modules.catalog.dto.response.BrandResponse;
import com.goldenlife.backend.modules.catalog.dto.response.CatalogPagedResponse;
import com.goldenlife.backend.modules.catalog.dto.response.CategoryResponse;
import com.goldenlife.backend.modules.catalog.dto.response.ProductAttributeResponse;
import com.goldenlife.backend.modules.catalog.dto.response.ProductImageResponse;
import com.goldenlife.backend.modules.catalog.dto.response.ProductRatingSummaryResponse;
import com.goldenlife.backend.modules.catalog.dto.response.ProductResponse;
import com.goldenlife.backend.modules.catalog.dto.response.ProductReviewResponse;
import com.goldenlife.backend.modules.catalog.dto.response.ProductSummaryResponse;
import com.goldenlife.backend.modules.catalog.dto.response.ProductTagResponse;
import com.goldenlife.backend.modules.catalog.dto.response.ProductVariantResponse;
import com.goldenlife.backend.modules.catalog.enums.ProductType;
import com.goldenlife.backend.modules.catalog.service.BrandService;
import com.goldenlife.backend.modules.catalog.service.CategoryService;
import com.goldenlife.backend.modules.catalog.service.ProductAttributeService;
import com.goldenlife.backend.modules.catalog.service.ProductImageService;
import com.goldenlife.backend.modules.catalog.service.ProductReviewService;
import com.goldenlife.backend.modules.catalog.service.ProductService;
import com.goldenlife.backend.modules.catalog.service.ProductTagService;
import com.goldenlife.backend.modules.catalog.service.ProductVariantService;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/catalog")
public class CatalogPublicController {

    private final ProductService productService;
    private final CategoryService categoryService;
    private final BrandService brandService;
    private final ProductVariantService variantService;
    private final ProductImageService imageService;
    private final ProductAttributeService attributeService;
    private final ProductTagService tagService;
    private final ProductReviewService reviewService;

    public CatalogPublicController(
            ProductService productService,
            CategoryService categoryService,
            BrandService brandService,
            ProductVariantService variantService,
            ProductImageService imageService,
            ProductAttributeService attributeService,
            ProductTagService tagService,
            ProductReviewService reviewService
    ) {
        this.productService = productService;
        this.categoryService = categoryService;
        this.brandService = brandService;
        this.variantService = variantService;
        this.imageService = imageService;
        this.attributeService = attributeService;
        this.tagService = tagService;
        this.reviewService = reviewService;
    }

    @GetMapping("/products")
    public ResponseEntity<ApiResponse<CatalogPagedResponse<ProductSummaryResponse>>> browseProducts(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long brandId,
            @RequestParam(required = false) ProductType productType,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        ProductSearchRequest filter = new ProductSearchRequest(
                null, categoryId, brandId, productType, null, null, null, null, null, null, null
        );
        return ResponseEntity.ok(ApiResponse.success(
                "Products retrieved successfully",
                productService.searchPublicProducts(filter, pageable)
        ));
    }

    @GetMapping("/products/search")
    public ResponseEntity<ApiResponse<CatalogPagedResponse<ProductSummaryResponse>>> searchProducts(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long brandId,
            @RequestParam(required = false) ProductType productType,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) Double minRating,
            @RequestParam(required = false) String tagSlug,
            @RequestParam(required = false) String attributeCode,
            @RequestParam(required = false) String attributeValue,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        ProductSearchRequest filter = new ProductSearchRequest(
                query, categoryId, brandId, productType, null, minPrice, maxPrice, minRating, tagSlug, attributeCode, attributeValue
        );
        return ResponseEntity.ok(ApiResponse.success(
                "Products search completed",
                productService.searchPublicProducts(filter, pageable)
        ));
    }

    @GetMapping("/products/{productId:\\d+}")
    public ResponseEntity<ApiResponse<ProductResponse>> getProductDetails(@PathVariable Long productId) {
        return ResponseEntity.ok(ApiResponse.success(
                "Product details retrieved",
                productService.getActiveProductDetail(productId)
        ));
    }

    @GetMapping("/products/{productId:\\d+}/variants")
    public ResponseEntity<ApiResponse<List<ProductVariantResponse>>> getProductVariants(@PathVariable Long productId) {
        return ResponseEntity.ok(ApiResponse.success(
                "Product variants retrieved",
                variantService.getActiveVariantsByProduct(productId)
        ));
    }

    @GetMapping("/products/{productId:\\d+}/images")
    public ResponseEntity<ApiResponse<List<ProductImageResponse>>> getProductImages(@PathVariable Long productId) {
        return ResponseEntity.ok(ApiResponse.success(
                "Product images retrieved",
                imageService.getProductImages(productId)
        ));
    }

    @GetMapping("/products/{productId:\\d+}/attributes")
    public ResponseEntity<ApiResponse<List<ProductAttributeResponse>>> getProductAttributes(@PathVariable Long productId) {
        return ResponseEntity.ok(ApiResponse.success(
                "Product attributes retrieved",
                attributeService.getProductAttributes(productId)
        ));
    }

    @GetMapping("/products/{productId:\\d+}/tags")
    public ResponseEntity<ApiResponse<List<ProductTagResponse>>> getProductTags(@PathVariable Long productId) {
        return ResponseEntity.ok(ApiResponse.success(
                "Product tags retrieved",
                tagService.getProductTags(productId)
        ));
    }

    @GetMapping("/products/{productId:\\d+}/reviews")
    public ResponseEntity<ApiResponse<CatalogPagedResponse<ProductReviewResponse>>> getProductReviews(
            @PathVariable Long productId,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Product reviews retrieved",
                reviewService.getApprovedProductReviews(productId, pageable)
        ));
    }

    @GetMapping("/products/{productId:\\d+}/rating")
    public ResponseEntity<ApiResponse<ProductRatingSummaryResponse>> getProductRating(@PathVariable Long productId) {
        return ResponseEntity.ok(ApiResponse.success(
                "Product rating summary retrieved",
                reviewService.getProductRatingSummary(productId)
        ));
    }

    @GetMapping("/categories")
    public ResponseEntity<ApiResponse<List<CategoryResponse>>> listActiveCategories() {
        return ResponseEntity.ok(ApiResponse.success(
                "Categories retrieved",
                categoryService.getActiveCategories()
        ));
    }

    @GetMapping("/categories/{categoryId:\\d+}")
    public ResponseEntity<ApiResponse<CategoryResponse>> getCategory(@PathVariable Long categoryId) {
        return ResponseEntity.ok(ApiResponse.success(
                "Category retrieved",
                categoryService.getCategoryById(categoryId)
        ));
    }

    @GetMapping("/categories/{categoryId:\\d+}/children")
    public ResponseEntity<ApiResponse<List<CategoryResponse>>> getChildCategories(@PathVariable Long categoryId) {
        return ResponseEntity.ok(ApiResponse.success(
                "Subcategories retrieved",
                categoryService.getChildCategories(categoryId)
        ));
    }

    @GetMapping("/brands")
    public ResponseEntity<ApiResponse<List<BrandResponse>>> listActiveBrands() {
        return ResponseEntity.ok(ApiResponse.success(
                "Brands retrieved",
                brandService.getActiveBrands()
        ));
    }

    @GetMapping("/brands/{brandId:\\d+}")
    public ResponseEntity<ApiResponse<BrandResponse>> getBrand(@PathVariable Long brandId) {
        return ResponseEntity.ok(ApiResponse.success(
                "Brand retrieved",
                brandService.getBrandById(brandId)
        ));
    }

    @GetMapping("/tags")
    public ResponseEntity<ApiResponse<List<ProductTagResponse>>> listActiveTags() {
        return ResponseEntity.ok(ApiResponse.success(
                "Tags retrieved",
                tagService.getActiveTags()
        ));
    }
}
