package com.goldenlife.backend.common.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.goldenlife.backend.common.util.CorrelationIdContext;

import java.time.LocalDateTime;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiErrorResponse(
        boolean success,
        int status,
        String errorCode,
        String error,
        String message,
        String path,
        Map<String, String> validationErrors,
        LocalDateTime timestamp,
        String requestId
) {
    public ApiErrorResponse(
            boolean success,
            int status,
            String error,
            String message,
            String path,
            Map<String, String> validationErrors,
            LocalDateTime timestamp
    ) {
        this(success, status, null, error, message, path, validationErrors, timestamp, CorrelationIdContext.get());
    }

    public static ApiErrorResponse of(int status, String error, String message, String path) {
        return new ApiErrorResponse(false, status, null, error, message, path, null, LocalDateTime.now(), CorrelationIdContext.get());
    }

    public static ApiErrorResponse of(int status, String error, String message, String path, Map<String, String> validationErrors) {
        return new ApiErrorResponse(false, status, null, error, message, path, validationErrors, LocalDateTime.now(), CorrelationIdContext.get());
    }

    public static ApiErrorResponse of(int status, String errorCode, String error, String message, String path) {
        return new ApiErrorResponse(false, status, errorCode, error, message, path, null, LocalDateTime.now(), CorrelationIdContext.get());
    }

    public static ApiErrorResponse of(int status, String errorCode, String error, String message, String path, Map<String, String> validationErrors) {
        return new ApiErrorResponse(false, status, errorCode, error, message, path, validationErrors, LocalDateTime.now(), CorrelationIdContext.get());
    }
}
