package com.goldenlife.backend.modules.analytics.kpi;

import com.goldenlife.backend.modules.analytics.constants.AnalyticsConstants;
import com.goldenlife.backend.modules.analytics.dto.response.AnalyticsCommonDtos.DateRangeMetadata;
import com.goldenlife.backend.modules.analytics.enums.AggregationPeriod;
import com.goldenlife.backend.modules.analytics.exception.InvalidAnalyticsFilterException;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;

/**
 * Normalizes and validates analytics date ranges in Asia/Kolkata business timezone.
 */
@Component
public class AnalyticsDateRangeResolver {

    public record ResolvedDateRange(
            LocalDate fromDate,
            LocalDate toDate,
            LocalDateTime fromTs,
            LocalDateTime toTs,
            LocalDate prevFromDate,
            LocalDate prevToDate,
            LocalDateTime prevFromTs,
            LocalDateTime prevToTs
    ) {
        public DateRangeMetadata toMetadata() {
            return new DateRangeMetadata(fromDate, toDate, AnalyticsConstants.BUSINESS_ZONE.getId());
        }
    }

    public ResolvedDateRange resolve(LocalDate fromDate, LocalDate toDate) {
        LocalDate today = LocalDate.now(AnalyticsConstants.BUSINESS_ZONE);
        LocalDate end = toDate != null ? toDate : today;
        LocalDate start = fromDate != null ? fromDate : end.minusDays(29);

        if (start.isAfter(end)) {
            throw new InvalidAnalyticsFilterException(
                    "fromDate (" + start + ") cannot be after toDate (" + end + ")"
            );
        }

        long days = ChronoUnit.DAYS.between(start, end) + 1;
        LocalDate prevEnd = start.minusDays(1);
        LocalDate prevStart = prevEnd.minusDays(days - 1);

        return new ResolvedDateRange(
                start,
                end,
                start.atStartOfDay(),
                end.atTime(LocalTime.of(23, 59, 59)),
                prevStart,
                prevEnd,
                prevStart.atStartOfDay(),
                prevEnd.atTime(LocalTime.of(23, 59, 59))
        );
    }

    public String toMysqlDateFormat(AggregationPeriod period) {
        if (period == null) {
            return "%Y-%m-%d";
        }
        return switch (period) {
            case DAILY -> "%Y-%m-%d";
            case WEEKLY -> "%x-W%v";
            case MONTHLY, QUARTERLY -> "%Y-%m";
            case YEARLY -> "%Y";
        };
    }
}
