package com.goldenlife.backend.modules.catalog.service.impl;

import com.goldenlife.backend.modules.catalog.dto.response.ProductPriceResponse;
import com.goldenlife.backend.modules.catalog.entity.Product;
import com.goldenlife.backend.modules.catalog.entity.ProductDiscount;
import com.goldenlife.backend.modules.catalog.entity.ProductVariant;
import com.goldenlife.backend.modules.catalog.enums.ProductStatus;
import com.goldenlife.backend.modules.catalog.integration.CatalogProductIntegrationService;
import com.goldenlife.backend.modules.catalog.integration.CatalogVariantSnapshot;
import com.goldenlife.backend.modules.catalog.pricing.CatalogPricingService;
import com.goldenlife.backend.modules.catalog.repository.ProductDiscountRepository;
import com.goldenlife.backend.modules.catalog.repository.ProductVariantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class CatalogProductIntegrationServiceImpl implements CatalogProductIntegrationService {

    private final ProductVariantRepository variantRepository;
    private final ProductDiscountRepository discountRepository;
    private final CatalogPricingService pricingService;

    public CatalogProductIntegrationServiceImpl(
            ProductVariantRepository variantRepository,
            ProductDiscountRepository discountRepository,
            CatalogPricingService pricingService
    ) {
        this.variantRepository = variantRepository;
        this.discountRepository = discountRepository;
        this.pricingService = pricingService;
    }

    @Override
    public Optional<CatalogVariantSnapshot> getPurchasableVariantSnapshot(Long variantId, long quantity) {
        if (variantId == null || quantity <= 0) {
            return Optional.empty();
        }
        return variantRepository.findWithProductById(variantId)
                .map(v -> toSnapshot(v, quantity));
    }

    @Override
    public Optional<CatalogVariantSnapshot> getPurchasableVariantBySku(String sku, long quantity) {
        if (sku == null || sku.isBlank() || quantity <= 0) {
            return Optional.empty();
        }
        return variantRepository.findWithProductBySku(sku.trim().toUpperCase())
                .map(v -> toSnapshot(v, quantity));
    }

    private CatalogVariantSnapshot toSnapshot(ProductVariant variant, long quantity) {
        Product product = variant.getProduct();
        boolean purchasable = variant.isActive()
                && product.getProductStatus() == ProductStatus.ACTIVE
                && product.getCategory().isActive()
                && (product.getBrand() == null || product.getBrand().isActive());

        List<ProductDiscount> discounts = discountRepository.findActiveDiscountsForProductOrVariant(
                product.getProductId(),
                variant.getVariantId(),
                LocalDateTime.now()
        );
        ProductPriceResponse pricing = pricingService.calculatePrice(variant, discounts, quantity);

        return new CatalogVariantSnapshot(
                product.getProductId(),
                variant.getVariantId(),
                product.getProductName(),
                variant.getVariantName(),
                variant.getSku(),
                variant.getPackQuantity(),
                variant.getUnitOfMeasure(),
                pricing.mrp(),
                pricing.sellingPrice(),
                pricing.effectivePrice(),
                pricing.gstRate(),
                product.getHsnCode(),
                product.isReturnable(),
                purchasable
        );
    }
}
