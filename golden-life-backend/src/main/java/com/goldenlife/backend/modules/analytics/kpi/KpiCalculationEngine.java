package com.goldenlife.backend.modules.analytics.kpi;

import com.goldenlife.backend.modules.analytics.constants.AnalyticsConstants;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Pure, deterministic KPI calculation engine enforcing BigDecimal precision,
 * zero-denominator guards, null safety, and consistent rounding rules.
 */
@Component
public class KpiCalculationEngine {

    private static final BigDecimal HUNDRED = new BigDecimal("100");

    public BigDecimal scaleMoney(BigDecimal value) {
        return (value != null ? value : BigDecimal.ZERO)
                .setScale(AnalyticsConstants.MONETARY_SCALE, AnalyticsConstants.ROUNDING_MODE);
    }

    public BigDecimal scaleKpi(BigDecimal value) {
        return (value != null ? value : BigDecimal.ZERO)
                .setScale(AnalyticsConstants.KPI_SCALE, AnalyticsConstants.ROUNDING_MODE);
    }

    /**
     * Net Cash Collected = Confirmed Payment Collections - Processed Refunds.
     * Kept distinct from Gross Order Value so collections and order commitments are never conflated.
     */
    public BigDecimal calculateNetCashCollected(BigDecimal confirmedPayments, BigDecimal processedRefunds) {
        return scaleMoney(confirmedPayments).subtract(scaleMoney(processedRefunds));
    }

    /**
     * Average Order Value (AOV) = Gross Order Value / Non-Cancelled Order Count.
     */
    public BigDecimal calculateAverageOrderValue(BigDecimal grossOrderValue, long nonCancelledOrderCount) {
        if (nonCancelledOrderCount <= 0) {
            return BigDecimal.ZERO.setScale(AnalyticsConstants.MONETARY_SCALE, AnalyticsConstants.ROUNDING_MODE);
        }
        return scaleMoney(grossOrderValue)
                .divide(BigDecimal.valueOf(nonCancelledOrderCount), AnalyticsConstants.MONETARY_SCALE, AnalyticsConstants.ROUNDING_MODE);
    }

    /**
     * Average Spend = Total Spend / Distinct Ordering Customers.
     */
    public BigDecimal calculateAverageSpend(BigDecimal totalAmount, long distinctCount) {
        if (distinctCount <= 0) {
            return BigDecimal.ZERO.setScale(AnalyticsConstants.MONETARY_SCALE, AnalyticsConstants.ROUNDING_MODE);
        }
        return scaleMoney(totalAmount)
                .divide(BigDecimal.valueOf(distinctCount), AnalyticsConstants.MONETARY_SCALE, AnalyticsConstants.ROUNDING_MODE);
    }

    /**
     * Percentage = (numerator / denominator) * 100, returning 0.00 when denominator <= 0.
     */
    public BigDecimal calculatePercentage(long numerator, long denominator) {
        if (denominator <= 0) {
            return BigDecimal.ZERO.setScale(AnalyticsConstants.MONETARY_SCALE, AnalyticsConstants.ROUNDING_MODE);
        }
        return BigDecimal.valueOf(numerator)
                .multiply(HUNDRED)
                .divide(BigDecimal.valueOf(denominator), AnalyticsConstants.MONETARY_SCALE, AnalyticsConstants.ROUNDING_MODE);
    }

    public BigDecimal calculatePercentage(BigDecimal numerator, BigDecimal denominator) {
        BigDecimal num = numerator != null ? numerator : BigDecimal.ZERO;
        BigDecimal den = denominator != null ? denominator : BigDecimal.ZERO;
        if (den.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO.setScale(AnalyticsConstants.MONETARY_SCALE, AnalyticsConstants.ROUNDING_MODE);
        }
        return num.multiply(HUNDRED)
                .divide(den, AnalyticsConstants.MONETARY_SCALE, AnalyticsConstants.ROUNDING_MODE);
    }

    /**
     * Period-over-period growth % = ((current - previous) / previous) * 100.
     * Returns null when previous <= 0 so callers do not display misleading infinite growth.
     */
    public BigDecimal calculateGrowthPercentage(BigDecimal current, BigDecimal previous) {
        if (previous == null || previous.compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }
        BigDecimal curr = current != null ? current : BigDecimal.ZERO;
        return curr.subtract(previous)
                .multiply(HUNDRED)
                .divide(previous, AnalyticsConstants.MONETARY_SCALE, AnalyticsConstants.ROUNDING_MODE);
    }

    public BigDecimal calculateAchievementPercentage(BigDecimal actualValue, BigDecimal targetValue) {
        if (targetValue == null || targetValue.compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }
        BigDecimal actual = actualValue != null ? actualValue : BigDecimal.ZERO;
        if (actual.compareTo(BigDecimal.ZERO) < 0) {
            return BigDecimal.ZERO.setScale(AnalyticsConstants.KPI_SCALE, RoundingMode.HALF_UP);
        }
        return actual.multiply(HUNDRED)
                .divide(targetValue, AnalyticsConstants.KPI_SCALE, AnalyticsConstants.ROUNDING_MODE);
    }
}
