package com.goldenlife.backend.common.util;

import com.goldenlife.backend.common.constants.CommonConstants;
import org.slf4j.MDC;

/**
 * Thread-scoped correlation/request identifier holder backed by SLF4J MDC.
 */
public final class CorrelationIdContext {

    private CorrelationIdContext() {
    }

    public static void set(String correlationId) {
        if (correlationId != null && !correlationId.isBlank()) {
            MDC.put(CommonConstants.MDC_CORRELATION_ID, correlationId.trim());
        }
    }

    public static String get() {
        return MDC.get(CommonConstants.MDC_CORRELATION_ID);
    }

    public static void clear() {
        MDC.remove(CommonConstants.MDC_CORRELATION_ID);
    }
}
