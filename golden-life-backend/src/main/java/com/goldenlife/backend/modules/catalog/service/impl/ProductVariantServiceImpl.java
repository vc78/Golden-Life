package com.goldenlife.backend.modules.catalog.service.impl;

import com.goldenlife.backend.modules.catalog.dto.request.ProductVariantRequest;
import com.goldenlife.backend.modules.catalog.dto.response.ProductVariantResponse;
import com.goldenlife.backend.modules.catalog.entity.Product;
import com.goldenlife.backend.modules.catalog.entity.ProductDiscount;
import com.goldenlife.backend.modules.catalog.entity.ProductPriceHistory;
import com.goldenlife.backend.modules.catalog.entity.ProductVariant;
import com.goldenlife.backend.modules.catalog.exception.DuplicateProductException;
import com.goldenlife.backend.modules.catalog.exception.ProductNotFoundException;
import com.goldenlife.backend.modules.catalog.exception.ProductValidationException;
import com.goldenlife.backend.modules.catalog.exception.ProductVariantNotFoundException;
import com.goldenlife.backend.modules.catalog.mapper.CatalogMapper;
import com.goldenlife.backend.modules.catalog.pricing.CatalogPricingService;
import com.goldenlife.backend.modules.catalog.repository.ProductDiscountRepository;
import com.goldenlife.backend.modules.catalog.repository.ProductPriceHistoryRepository;
import com.goldenlife.backend.modules.catalog.repository.ProductRepository;
import com.goldenlife.backend.modules.catalog.repository.ProductVariantRepository;
import com.goldenlife.backend.modules.catalog.service.ProductVariantService;
import com.goldenlife.backend.modules.catalog.validation.CatalogSlugHelper;
import com.goldenlife.backend.modules.user.entity.User;
import com.goldenlife.backend.modules.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ProductVariantServiceImpl implements ProductVariantService {

    private final ProductRepository productRepository;
    private final ProductVariantRepository variantRepository;
    private final ProductDiscountRepository discountRepository;
    private final ProductPriceHistoryRepository priceHistoryRepository;
    private final UserRepository userRepository;
    private final CatalogPricingService pricingService;
    private final CatalogMapper catalogMapper;

    public ProductVariantServiceImpl(
            ProductRepository productRepository,
            ProductVariantRepository variantRepository,
            ProductDiscountRepository discountRepository,
            ProductPriceHistoryRepository priceHistoryRepository,
            UserRepository userRepository,
            CatalogPricingService pricingService,
            CatalogMapper catalogMapper
    ) {
        this.productRepository = productRepository;
        this.variantRepository = variantRepository;
        this.discountRepository = discountRepository;
        this.priceHistoryRepository = priceHistoryRepository;
        this.userRepository = userRepository;
        this.pricingService = pricingService;
        this.catalogMapper = catalogMapper;
    }

    @Override
    @Transactional
    public ProductVariantResponse createVariant(Long productId, ProductVariantRequest request, Long actorUserId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with id: " + productId));

        String sku = request.sku().trim().toUpperCase();
        String barcode = CatalogSlugHelper.trimToNull(request.barcode());
        if (variantRepository.existsBySkuIgnoreCase(sku)) {
            throw new DuplicateProductException("Variant SKU already exists: " + sku);
        }
        if (barcode != null && variantRepository.existsByBarcodeIgnoreCase(barcode)) {
            throw new DuplicateProductException("Variant barcode already exists: " + barcode);
        }

        pricingService.validateVariantPrices(request.mrp(), request.sellingPrice(), request.costPrice());

        ProductVariant variant = new ProductVariant();
        variant.setProduct(product);
        variant.setSku(sku);
        variant.setBarcode(barcode);
        variant.setVariantName(request.variantName().trim());
        variant.setPackQuantity(request.packQuantity().setScale(3, RoundingMode.HALF_UP));
        variant.setUnitOfMeasure(request.unitOfMeasure());
        variant.setMrp(request.mrp().setScale(2, RoundingMode.HALF_UP));
        variant.setSellingPrice(request.sellingPrice().setScale(2, RoundingMode.HALF_UP));
        variant.setCostPrice(request.costPrice() != null ? request.costPrice().setScale(2, RoundingMode.HALF_UP) : null);
        variant.setActive(request.active() == null || request.active());

        ProductVariant saved = variantRepository.save(variant);
        recordPriceHistory(saved, actorUserId, CatalogSlugHelper.trimToNull(request.priceChangeReason()), "Initial variant price");

        return toVariantWithPricing(saved);
    }

    @Override
    @Transactional
    public ProductVariantResponse updateVariant(
            Long productId,
            Long variantId,
            ProductVariantRequest request,
            Long actorUserId
    ) {
        ProductVariant variant = variantRepository.findWithProductById(variantId)
                .orElseThrow(() -> new ProductVariantNotFoundException("Variant not found with id: " + variantId));

        if (!variant.getProduct().getProductId().equals(productId)) {
            throw new ProductValidationException("Variant does not belong to the specified product");
        }

        String sku = request.sku().trim().toUpperCase();
        String barcode = CatalogSlugHelper.trimToNull(request.barcode());
        if (variantRepository.existsBySkuIgnoreCaseAndVariantIdNot(sku, variantId)) {
            throw new DuplicateProductException("Variant SKU already exists: " + sku);
        }
        if (barcode != null && variantRepository.existsByBarcodeIgnoreCaseAndVariantIdNot(barcode, variantId)) {
            throw new DuplicateProductException("Variant barcode already exists: " + barcode);
        }

        pricingService.validateVariantPrices(request.mrp(), request.sellingPrice(), request.costPrice());

        BigDecimal newMrp = request.mrp().setScale(2, RoundingMode.HALF_UP);
        BigDecimal newSelling = request.sellingPrice().setScale(2, RoundingMode.HALF_UP);
        BigDecimal newCost = request.costPrice() != null ? request.costPrice().setScale(2, RoundingMode.HALF_UP) : null;

        boolean priceChanged = variant.getMrp().compareTo(newMrp) != 0
                || variant.getSellingPrice().compareTo(newSelling) != 0;

        variant.setSku(sku);
        variant.setBarcode(barcode);
        variant.setVariantName(request.variantName().trim());
        variant.setPackQuantity(request.packQuantity().setScale(3, RoundingMode.HALF_UP));
        variant.setUnitOfMeasure(request.unitOfMeasure());
        variant.setMrp(newMrp);
        variant.setSellingPrice(newSelling);
        variant.setCostPrice(newCost);
        if (request.active() != null) {
            variant.setActive(request.active());
        }

        ProductVariant saved = variantRepository.save(variant);
        if (priceChanged) {
            recordPriceHistory(saved, actorUserId, CatalogSlugHelper.trimToNull(request.priceChangeReason()), "Variant price updated");
        }

        return toVariantWithPricing(saved);
    }

    @Override
    @Transactional
    public ProductVariantResponse setVariantActive(Long productId, Long variantId, boolean active) {
        ProductVariant variant = variantRepository.findWithProductById(variantId)
                .orElseThrow(() -> new ProductVariantNotFoundException("Variant not found with id: " + variantId));
        if (!variant.getProduct().getProductId().equals(productId)) {
            throw new ProductValidationException("Variant does not belong to the specified product");
        }
        variant.setActive(active);
        return toVariantWithPricing(variantRepository.save(variant));
    }

    @Override
    @Transactional(readOnly = true)
    public ProductVariantResponse getVariantById(Long variantId) {
        ProductVariant variant = variantRepository.findWithProductById(variantId)
                .orElseThrow(() -> new ProductVariantNotFoundException("Variant not found with id: " + variantId));
        return toVariantWithPricing(variant);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductVariantResponse getVariantBySku(String sku) {
        if (sku == null || sku.isBlank()) {
            throw new ProductVariantNotFoundException("SKU cannot be blank");
        }
        ProductVariant variant = variantRepository.findWithProductBySku(sku.trim().toUpperCase())
                .orElseThrow(() -> new ProductVariantNotFoundException("Variant not found for SKU: " + sku));
        return toVariantWithPricing(variant);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductVariantResponse> getActiveVariantsByProduct(Long productId) {
        if (!productRepository.existsById(productId)) {
            throw new ProductNotFoundException("Product not found with id: " + productId);
        }
        return variantRepository.findByProduct_ProductIdAndActiveTrueOrderByVariantIdAsc(productId).stream()
                .map(this::toVariantWithPricing)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductVariantResponse> getAllVariantsByProduct(Long productId) {
        if (!productRepository.existsById(productId)) {
            throw new ProductNotFoundException("Product not found with id: " + productId);
        }
        return variantRepository.findByProduct_ProductIdOrderByVariantIdAsc(productId).stream()
                .map(this::toVariantWithPricing)
                .toList();
    }

    private void recordPriceHistory(ProductVariant variant, Long actorUserId, String reason, String defaultReason) {
        LocalDateTime now = LocalDateTime.now();
        priceHistoryRepository.findTopByVariant_VariantIdAndEffectiveUntilIsNullOrderByEffectiveFromDesc(variant.getVariantId())
                .ifPresent(prev -> {
                    LocalDateTime until = now.isAfter(prev.getEffectiveFrom()) ? now : prev.getEffectiveFrom().plusSeconds(1);
                    prev.setEffectiveUntil(until);
                    priceHistoryRepository.save(prev);
                });

        ProductPriceHistory entry = new ProductPriceHistory();
        entry.setVariant(variant);
        entry.setMrp(variant.getMrp());
        entry.setSellingPrice(variant.getSellingPrice());
        entry.setCostPrice(variant.getCostPrice());
        entry.setEffectiveFrom(now);
        entry.setChangeReason(reason != null ? reason : defaultReason);
        if (actorUserId != null && userRepository.existsById(actorUserId)) {
            User actor = userRepository.getReferenceById(actorUserId);
            entry.setChangedBy(actor);
        }
        priceHistoryRepository.save(entry);
    }

    private ProductVariantResponse toVariantWithPricing(ProductVariant variant) {
        List<ProductDiscount> discounts = discountRepository.findActiveDiscountsForProductOrVariant(
                variant.getProduct().getProductId(),
                variant.getVariantId(),
                LocalDateTime.now()
        );
        return catalogMapper.toVariantResponse(variant, pricingService.calculatePrice(variant, discounts, 1L));
    }
}
