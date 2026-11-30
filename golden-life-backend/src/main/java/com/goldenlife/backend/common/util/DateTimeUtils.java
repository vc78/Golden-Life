package com.goldenlife.backend.common.util;

import com.goldenlife.backend.common.constants.CommonConstants;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * Shared date/time helpers aligned with the application's configured timezone (Asia/Kolkata).
 */
public final class DateTimeUtils {

    public static final ZoneId APP_ZONE_ID = ZoneId.of(CommonConstants.DEFAULT_TIMEZONE);

    private DateTimeUtils() {
    }

    public static LocalDateTime nowIst() {
        return LocalDateTime.now(APP_ZONE_ID);
    }

    public static LocalDate todayIst() {
        return LocalDate.now(APP_ZONE_ID);
    }

    public static boolean isWithinRange(LocalDateTime target, LocalDateTime start, LocalDateTime end) {
        if (target == null) {
            return false;
        }
        boolean afterStart = start == null || !target.isBefore(start);
        boolean beforeEnd = end == null || !target.isAfter(end);
        return afterStart && beforeEnd;
    }
}
