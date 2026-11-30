package com.goldenlife.backend.modules.cart.service.impl;

import com.goldenlife.backend.common.exception.ResourceNotFoundException;
import com.goldenlife.backend.integration.contract.catalog.CatalogVariantLookup;
import com.goldenlife.backend.modules.cart.dto.CartValidationRequest;
import com.goldenlife.backend.modules.cart.dto.CartValidationResponse;
import com.goldenlife.backend.modules.cart.service.CartService;
import com.goldenlife.backend.modules.inventory.service.InventoryStockService;
import com.goldenlife.backend.modules.marketing.dto.request.CouponValidationRequest;
import com.goldenlife.backend.modules.marketing.dto.response.CouponValidationResponse;
import com.goldenlife.backend.modules.marketing.service.MarketingService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Service
public class CartServiceImpl implements CartService {

    private final CatalogVariantLookup catalogVariantLookup;
    private final InventoryStockService inventoryStockService;
    private final MarketingService marketingService;

    public CartServiceImpl(
            CatalogVariantLookup catalogVariantLookup,
            InventoryStockService inventoryStockService,
            MarketingService marketingService
    ) {
        this.catalogVariantLookup = catalogVariantLookup;
        this.inventoryStockService = inventoryStockService;
        this.marketingService = marketingService;
    }

    @Override
    @Transactional(readOnly = true)
    public CartValidationResponse validateAndPriceCart(Long userId, CartValidationRequest request) {
        List<CartValidationResponse.CartLineItemResponse> lineResponses = new ArrayList<>();
        List<Long> productIds = new ArrayList<>();
        BigDecimal subtotal = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        boolean allAvailable = true;

        for (CartValidationRequest.CartLineItemRequest item : request.items()) {
            CatalogVariantLookup.VariantSnapshot variant = catalogVariantLookup.findVariant(item.variantId())
                    .orElseThrow(() -> new ResourceNotFoundException("Active product variant not found: " + item.variantId()));

            BigDecimal qty = BigDecimal.valueOf(item.quantity());
            BigDecimal lineTotal = variant.sellingPrice().multiply(qty).setScale(2, RoundingMode.HALF_UP);
            boolean available = inventoryStockService.isVariantAvailable(item.variantId(), qty);
            if (!available) {
                allAvailable = false;
            }

            subtotal = subtotal.add(lineTotal);
            productIds.add(variant.productId());
            lineResponses.add(new CartValidationResponse.CartLineItemResponse(
                    variant.variantId(),
                    variant.productId(),
                    variant.sku(),
                    item.quantity(),
                    variant.sellingPrice(),
                    lineTotal,
                    available
            ));
        }

        BigDecimal discount = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        String appliedCoupon = null;
        String couponMsg = null;

        if (request.couponCode() != null && !request.couponCode().isBlank() && subtotal.compareTo(BigDecimal.ZERO) > 0) {
            CouponValidationResponse couponRes = marketingService.validateCoupon(new CouponValidationRequest(
                    request.couponCode().trim(),
                    userId,
                    subtotal,
                    productIds,
                    List.of(),
                    request.hasMembership()
            ));
            if (couponRes.valid()) {
                discount = couponRes.calculatedDiscountAmount().setScale(2, RoundingMode.HALF_UP);
                appliedCoupon = couponRes.couponCode();
                couponMsg = "Coupon applied";
            } else {
                couponMsg = couponRes.rejectionReason();
            }
        }

        BigDecimal total = subtotal.subtract(discount).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
        return new CartValidationResponse(
                allAvailable,
                lineResponses,
                subtotal,
                discount,
                total,
                appliedCoupon,
                couponMsg
        );
    }
}
