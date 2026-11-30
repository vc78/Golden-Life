package com.goldenlife.backend.config.logging;

import com.goldenlife.backend.common.constants.CommonConstants;
import com.goldenlife.backend.common.util.CorrelationIdContext;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

/**
 * Propagates or generates a correlation ID per HTTP request for structured logging and error responses.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class CorrelationIdFilter extends OncePerRequestFilter {

    private static final int MAX_CORRELATION_ID_LENGTH = 64;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        String correlationId = resolveCorrelationId(request);
        CorrelationIdContext.set(correlationId);
        response.setHeader(CommonConstants.HEADER_CORRELATION_ID, correlationId);
        try {
            filterChain.doFilter(request, response);
        } finally {
            CorrelationIdContext.clear();
        }
    }

    private String resolveCorrelationId(HttpServletRequest request) {
        String header = request.getHeader(CommonConstants.HEADER_CORRELATION_ID);
        if (header == null || header.isBlank()) {
            header = request.getHeader(CommonConstants.HEADER_REQUEST_ID);
        }
        if (header != null && !header.isBlank()) {
            String trimmed = header.trim();
            if (trimmed.length() <= MAX_CORRELATION_ID_LENGTH && trimmed.matches("^[A-Za-z0-9_-]+$")) {
                return trimmed;
            }
        }
        return UUID.randomUUID().toString();
    }
}
