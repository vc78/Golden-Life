package com.goldenlife.backend.common.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.goldenlife.backend.common.util.CorrelationIdContext;

import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiResponse<T>(
        boolean success,
        String message,
        T data,
        LocalDateTime timestamp,
        String requestId
) {
    public ApiResponse(boolean success, String message, T data, LocalDateTime timestamp) {
        this(success, message, data, timestamp, CorrelationIdContext.get());
    }

    public static <T> ApiResponse<T> success(String message, T data) {
        return new ApiResponse<>(true, message, data, LocalDateTime.now(), CorrelationIdContext.get());
    }

    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(true, "Operation successful", data, LocalDateTime.now(), CorrelationIdContext.get());
    }

    public static <T> ApiResponse<T> created(String message, T data) {
        return new ApiResponse<>(true, message, data, LocalDateTime.now(), CorrelationIdContext.get());
    }

    public static ApiResponse<Void> empty(String message) {
        return new ApiResponse<>(true, message, null, LocalDateTime.now(), CorrelationIdContext.get());
    }

    public static <T> ApiResponse<T> error(String message) {
        return new ApiResponse<>(false, message, null, LocalDateTime.now(), CorrelationIdContext.get());
    }
}
