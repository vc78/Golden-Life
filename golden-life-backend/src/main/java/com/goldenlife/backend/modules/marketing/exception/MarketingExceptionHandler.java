package com.goldenlife.backend.modules.marketing.exception;

import com.goldenlife.backend.common.response.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(basePackages = "com.goldenlife.backend.modules.marketing")
public class MarketingExceptionHandler {

    @ExceptionHandler(MarketingResourceNotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleNotFound(MarketingResourceNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error(ex.getMessage()));
    }

    @ExceptionHandler(CouponValidationException.class)
    public ResponseEntity<ApiResponse<Void>> handleCouponValidation(CouponValidationException ex) {
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                .body(ApiResponse.error("Coupon cannot be applied"));
    }

    @ExceptionHandler(DuplicateRedemptionException.class)
    public ResponseEntity<ApiResponse<Void>> handleDuplicateRedemption(DuplicateRedemptionException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ApiResponse.error(ex.getMessage()));
    }
}
