package com.goldenlife.backend.modules.catalog.mapper;

import com.goldenlife.backend.modules.catalog.dto.response.BrandResponse;
import com.goldenlife.backend.modules.catalog.dto.response.CatalogPagedResponse;
import com.goldenlife.backend.modules.catalog.dto.response.CategoryResponse;
import com.goldenlife.backend.modules.catalog.dto.response.ProductAttributeResponse;
import com.goldenlife.backend.modules.catalog.dto.response.ProductImageResponse;
import com.goldenlife.backend.modules.catalog.dto.response.ProductPriceResponse;
import com.goldenlife.backend.modules.catalog.dto.response.ProductRatingSummaryResponse;
import com.goldenlife.backend.modules.catalog.dto.response.ProductResponse;
import com.goldenlife.backend.modules.catalog.dto.response.ProductReviewResponse;
import com.goldenlife.backend.modules.catalog.dto.response.ProductSummaryResponse;
import com.goldenlife.backend.modules.catalog.dto.response.ProductTagResponse;
import com.goldenlife.backend.modules.catalog.dto.response.ProductVariantResponse;
import com.goldenlife.backend.modules.catalog.entity.Brand;
import com.goldenlife.backend.modules.catalog.entity.Product;
import com.goldenlife.backend.modules.catalog.entity.ProductAttributeValue;
import com.goldenlife.backend.modules.catalog.entity.ProductCategory;
import com.goldenlife.backend.modules.catalog.entity.ProductImage;
import com.goldenlife.backend.modules.catalog.entity.ProductReview;
import com.goldenlife.backend.modules.catalog.entity.ProductTag;
import com.goldenlife.backend.modules.catalog.entity.ProductVariant;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class CatalogMapper {

    public CategoryResponse toCategoryResponse(ProductCategory category) {
        return new CategoryResponse(
                category.getCategoryId(),
                category.getParentCategory() != null ? category.getParentCategory().getCategoryId() : null,
                category.getParentCategory() != null ? category.getParentCategory().getCategoryName() : null,
                category.getCategoryName(),
                category.getCategorySlug(),
                category.getCategoryDescription(),
                category.getCategoryImageUrl(),
                category.getDisplayOrder(),
                category.isActive(),
                category.getCreatedAt(),
                category.getUpdatedAt()
        );
    }

    public BrandResponse toBrandResponse(Brand brand) {
        if (brand == null) {
            return null;
        }
        return new BrandResponse(
                brand.getBrandId(),
                brand.getBrandName(),
                brand.getBrandSlug(),
                brand.getBrandDescription(),
                brand.getBrandLogoUrl(),
                brand.getWebsiteUrl(),
                brand.getCountryOfOrigin(),
                brand.isActive(),
                brand.getCreatedAt(),
                brand.getUpdatedAt()
        );
    }

    public ProductVariantResponse toVariantResponse(ProductVariant variant, ProductPriceResponse pricing) {
        return new ProductVariantResponse(
                variant.getVariantId(),
                variant.getProduct().getProductId(),
                variant.getSku(),
                variant.getBarcode(),
                variant.getVariantName(),
                variant.getPackQuantity(),
                variant.getUnitOfMeasure(),
                pricing,
                variant.isActive(),
                variant.getCreatedAt(),
                variant.getUpdatedAt()
        );
    }

    public ProductImageResponse toImageResponse(ProductImage image) {
        return new ProductImageResponse(
                image.getImageId(),
                image.getProduct().getProductId(),
                image.getVariant() != null ? image.getVariant().getVariantId() : null,
                image.getImageUrl(),
                image.getImageAltText(),
                image.getImageType(),
                image.getDisplayOrder(),
                image.isPrimaryImage(),
                image.getCreatedAt()
        );
    }

    public ProductAttributeResponse toAttributeResponse(ProductAttributeValue pav) {
        return new ProductAttributeResponse(
                pav.getAttributeValueId(),
                pav.getAttribute().getAttributeId(),
                pav.getAttribute().getAttributeCode(),
                pav.getAttribute().getAttributeName(),
                pav.getAttribute().getDataType(),
                pav.getAttribute().getUnitOfMeasure(),
                pav.getVariant() != null ? pav.getVariant().getVariantId() : null,
                pav.getValueText(),
                pav.getValueNumber(),
                pav.getValueBoolean(),
                pav.getValueDate()
        );
    }

    public ProductTagResponse toTagResponse(ProductTag tag) {
        return new ProductTagResponse(
                tag.getTagId(),
                tag.getTagName(),
                tag.getTagSlug(),
                tag.getTagDescription(),
                tag.isActive()
        );
    }

    public ProductReviewResponse toReviewResponse(ProductReview review) {
        return new ProductReviewResponse(
                review.getReviewId(),
                review.getProduct().getProductId(),
                review.getVariant() != null ? review.getVariant().getVariantId() : null,
                review.getCustomerProfile().getCustomerId(),
                review.getRating(),
                review.getReviewTitle(),
                review.getReviewComment(),
                review.isVerifiedPurchase(),
                review.getReviewStatus(),
                review.getCreatedAt(),
                review.getUpdatedAt()
        );
    }

    public ProductSummaryResponse toSummaryResponse(
            Product product,
            BigDecimal startingMrp,
            BigDecimal startingSellingPrice,
            String primaryImageUrl
    ) {
        return new ProductSummaryResponse(
                product.getProductId(),
                product.getProductName(),
                product.getProductSlug(),
                product.getProductShortDescription(),
                product.getCategory().getCategoryId(),
                product.getCategory().getCategoryName(),
                product.getBrand() != null ? product.getBrand().getBrandId() : null,
                product.getBrand() != null ? product.getBrand().getBrandName() : null,
                product.getProductType(),
                product.getProductStatus(),
                startingMrp,
                startingSellingPrice,
                primaryImageUrl,
                product.getCreatedAt()
        );
    }

    public ProductResponse toProductResponse(
            Product product,
            List<ProductVariantResponse> variants,
            List<ProductImageResponse> images,
            List<ProductAttributeResponse> attributes,
            List<ProductTagResponse> tags,
            ProductRatingSummaryResponse ratingSummary
    ) {
        return new ProductResponse(
                product.getProductId(),
                product.getProductName(),
                product.getProductSlug(),
                product.getProductDescription(),
                product.getProductShortDescription(),
                product.getManufacturerName(),
                toCategoryResponse(product.getCategory()),
                toBrandResponse(product.getBrand()),
                product.getProductType(),
                product.getGstRate(),
                product.getHsnCode(),
                product.getCountryOfOrigin(),
                product.isReturnable(),
                product.getProductStatus(),
                variants,
                images,
                attributes,
                tags,
                ratingSummary,
                product.getCreatedAt(),
                product.getUpdatedAt()
        );
    }

    public <T> CatalogPagedResponse<T> toPagedResponse(Page<T> page) {
        return new CatalogPagedResponse<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isFirst(),
                page.isLast()
        );
    }
}
