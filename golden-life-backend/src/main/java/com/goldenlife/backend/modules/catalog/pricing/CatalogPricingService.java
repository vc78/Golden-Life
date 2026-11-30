package com.goldenlife.backend.modules.catalog.pricing;

import com.goldenlife.backend.modules.catalog.dto.response.ProductPriceResponse;
import com.goldenlife.backend.modules.catalog.entity.ProductDiscount;
import com.goldenlife.backend.modules.catalog.entity.ProductVariant;
import com.goldenlife.backend.modules.catalog.enums.DiscountType;
import com.goldenlife.backend.modules.catalog.exception.InvalidProductPriceException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Centralized BigDecimal pricing engine for Catalog variants and promotional discounts.
 */
@Service
public class CatalogPricingService {

    private static final BigDecimal HUNDRED = new BigDecimal("100.00");

    public void validateVariantPrices(BigDecimal mrp, BigDecimal sellingPrice, BigDecimal costPrice) {
        if (mrp == null || mrp.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidProductPriceException("MRP must be zero or positive");
        }
        if (sellingPrice == null || sellingPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidProductPriceException("Selling price must be zero or positive");
        }
        if (sellingPrice.compareTo(mrp) > 0) {
            throw new InvalidProductPriceException("Selling price cannot exceed MRP");
        }
        if (costPrice != null && costPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidProductPriceException("Cost price cannot be negative");
        }
    }

    public ProductPriceResponse calculatePrice(
            ProductVariant variant,
            List<ProductDiscount> activeDiscounts,
            long quantity
    ) {
        BigDecimal mrp = scale2(variant.getMrp());
        BigDecimal baseSelling = scale2(variant.getSellingPrice());
        BigDecimal gstRate = variant.getProduct() != null && variant.getProduct().getGstRate() != null
                ? scale2(variant.getProduct().getGstRate())
                : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        BigDecimal bestDiscountAmount = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        String appliedDiscountName = null;

        if (activeDiscounts != null && quantity > 0) {
            for (ProductDiscount discount : activeDiscounts) {
                if (quantity < discount.getMinimumQuantity()) {
                    continue;
                }
                BigDecimal candidate = computeDiscountAmount(baseSelling, discount);
                if (candidate.compareTo(bestDiscountAmount) > 0) {
                    bestDiscountAmount = candidate;
                    appliedDiscountName = discount.getDiscountName();
                }
            }
        }

        BigDecimal effectivePrice = baseSelling.subtract(bestDiscountAmount).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalSavingsFromMrp = mrp.subtract(effectivePrice).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
        BigDecimal discountPct = mrp.compareTo(BigDecimal.ZERO) > 0
                ? totalSavingsFromMrp.multiply(HUNDRED).divide(mrp, 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        // Inclusive GST component estimation: effectivePrice * gstRate / (100 + gstRate)
        BigDecimal estimatedTax = gstRate.compareTo(BigDecimal.ZERO) > 0
                ? effectivePrice.multiply(gstRate)
                .divide(HUNDRED.add(gstRate), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        return new ProductPriceResponse(
                mrp,
                baseSelling,
                totalSavingsFromMrp,
                discountPct,
                effectivePrice,
                gstRate,
                estimatedTax,
                appliedDiscountName
        );
    }

    private BigDecimal computeDiscountAmount(BigDecimal basePrice, ProductDiscount discount) {
        BigDecimal raw;
        if (discount.getDiscountType() == DiscountType.PERCENTAGE) {
            raw = basePrice.multiply(discount.getDiscountValue())
                    .divide(HUNDRED, 2, RoundingMode.HALF_UP);
        } else {
            raw = scale2(discount.getDiscountValue());
        }
        if (discount.getMaximumDiscountAmount() != null
                && raw.compareTo(discount.getMaximumDiscountAmount()) > 0) {
            raw = scale2(discount.getMaximumDiscountAmount());
        }
        return raw.min(basePrice).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal scale2(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }
}
