package com.goldenlife.backend.modules.analytics.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;

public record AnalyticsCommonDtos() {

    public record DateRangeMetadata(
            LocalDate fromDate,
            LocalDate toDate,
            String timezone
    ) {
    }

    public record KpiCard(
            String code,
            String label,
            BigDecimal value,
            String unit,
            String definition
    ) {
    }

    public record BreakdownItem(
            String key,
            String label,
            long count,
            BigDecimal amount
    ) {
    }

    public record TimeSeriesPoint(
            String periodBucket,
            long count,
            BigDecimal grossAmount,
            BigDecimal secondaryAmount
    ) {
    }
}
