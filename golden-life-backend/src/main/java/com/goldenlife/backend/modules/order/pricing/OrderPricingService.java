package com.goldenlife.backend.modules.order.pricing;

import com.goldenlife.backend.modules.catalog.integration.CatalogVariantSnapshot;
import com.goldenlife.backend.modules.order.entity.OrderItem;
import com.goldenlife.backend.modules.order.exception.OrderPricingException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * Deterministic BigDecimal pricing and GST tax calculation engine for Orders.
 * All line and order totals strictly satisfy MySQL chk_orders_amounts and chk_orders_grand_total.
 */
@Service
public class OrderPricingService {

    private static final BigDecimal HUNDRED = new BigDecimal("100.00");

    public OrderCalculation computeOrderTotals(
            List<LineInput> inputs,
            BigDecimal promoDiscount,
            BigDecimal shippingFee,
            BigDecimal handlingFee
    ) {
        if (inputs == null || inputs.isEmpty()) {
            throw new OrderPricingException("Cannot calculate pricing for an empty order");
        }

        BigDecimal safePromo = nonNegativeScale2(promoDiscount, "Promotion discount");
        BigDecimal safeShipping = nonNegativeScale2(shippingFee, "Shipping fee");
        BigDecimal safeHandling = nonNegativeScale2(handlingFee, "Handling fee");

        List<LineCalculation> lineCalculations = new ArrayList<>(inputs.size());
        BigDecimal netInclusiveSum = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        BigDecimal catalogDiscountSum = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalTaxSum = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        for (LineInput input : inputs) {
            LineCalculation line = computeLine(input.snapshot(), input.quantity());
            lineCalculations.add(line);
            netInclusiveSum = netInclusiveSum.add(line.lineTotal());
            catalogDiscountSum = catalogDiscountSum.add(line.discountAmount());
            totalTaxSum = totalTaxSum.add(line.taxAmount());
        }

        BigDecimal taxableNetBeforePromo = netInclusiveSum.subtract(totalTaxSum).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
        // Cap optional promo discount so it cannot push items total negative
        BigDecimal cappedPromo = safePromo.min(taxableNetBeforePromo).setScale(2, RoundingMode.HALF_UP);

        // Align itemsSubtotal - discountTotal + taxTotal == netInclusiveSum - cappedPromo
        // while keeping discountTotal <= itemsSubtotal for MySQL chk_orders_amounts & chk_orders_grand_total
        BigDecimal totalDiscount = catalogDiscountSum.add(cappedPromo).setScale(2, RoundingMode.HALF_UP);
        BigDecimal itemsSubtotal = taxableNetBeforePromo.subtract(cappedPromo).add(totalDiscount).setScale(2, RoundingMode.HALF_UP);
        BigDecimal grandTotal = itemsSubtotal
                .subtract(totalDiscount)
                .add(totalTaxSum)
                .add(safeShipping)
                .add(safeHandling)
                .setScale(2, RoundingMode.HALF_UP);

        return new OrderCalculation(
                lineCalculations,
                itemsSubtotal,
                totalDiscount,
                totalTaxSum,
                safeShipping,
                safeHandling,
                grandTotal
        );
    }

    public LineCalculation computeLine(CatalogVariantSnapshot snapshot, BigDecimal quantity) {
        if (snapshot == null) {
            throw new OrderPricingException("Catalog variant snapshot is required for pricing");
        }
        if (quantity == null || quantity.compareTo(BigDecimal.ZERO) <= 0) {
            throw new OrderPricingException("Order item quantity must be positive");
        }

        BigDecimal qty = quantity.setScale(3, RoundingMode.HALF_UP);
        BigDecimal unitSellingPrice = nonNegativeScale2(snapshot.sellingPrice(), "Selling price");
        BigDecimal effectiveUnitPrice = nonNegativeScale2(snapshot.effectivePrice(), "Effective price");
        BigDecimal gstRate = snapshot.gstRate() != null ? nonNegativeScale2(snapshot.gstRate(), "GST rate") : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        if (effectiveUnitPrice.compareTo(unitSellingPrice) > 0) {
            throw new OrderPricingException("Effective price cannot exceed selling price for SKU " + snapshot.sku());
        }

        BigDecimal grossAmount = unitSellingPrice.multiply(qty).setScale(2, RoundingMode.HALF_UP);
        BigDecimal lineTotal = effectiveUnitPrice.multiply(qty).setScale(2, RoundingMode.HALF_UP);
        BigDecimal discountAmount = grossAmount.subtract(lineTotal).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);

        BigDecimal taxAmount = gstRate.compareTo(BigDecimal.ZERO) > 0
                ? lineTotal.multiply(gstRate).divide(HUNDRED.add(gstRate), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        return new LineCalculation(
                unitSellingPrice,
                discountAmount,
                taxAmount,
                lineTotal
        );
    }

    public BigDecimal calculateUnitRefundAmount(OrderItem item) {
        if (item.getQuantity() == null || item.getQuantity().compareTo(BigDecimal.ZERO) <= 0) {
            throw new OrderPricingException("Invalid ordered quantity for refund calculation");
        }
        return item.getLineTotal().divide(item.getQuantity(), 2, RoundingMode.HALF_UP);
    }

    private BigDecimal nonNegativeScale2(BigDecimal value, String fieldName) {
        if (value == null) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        if (value.compareTo(BigDecimal.ZERO) < 0) {
            throw new OrderPricingException(fieldName + " cannot be negative");
        }
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    public record LineInput(CatalogVariantSnapshot snapshot, BigDecimal quantity) {
    }

    public record LineCalculation(
            BigDecimal unitPrice,
            BigDecimal discountAmount,
            BigDecimal taxAmount,
            BigDecimal lineTotal
    ) {
    }

    public record OrderCalculation(
            List<LineCalculation> lines,
            BigDecimal itemsSubtotal,
            BigDecimal discountTotal,
            BigDecimal taxTotal,
            BigDecimal shippingFee,
            BigDecimal handlingFee,
            BigDecimal grandTotal
    ) {
    }
}
