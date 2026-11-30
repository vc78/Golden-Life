package com.goldenlife.backend.common.exception;

import com.goldenlife.backend.common.constants.ApiErrorCodes;
import com.goldenlife.backend.common.response.ApiErrorResponse;
import com.goldenlife.backend.common.util.CorrelationIdContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.LinkedHashMap;
import java.util.Map;

@Order(Ordered.LOWEST_PRECEDENCE)
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    public GlobalExceptionHandler() {
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleResourceNotFound(ResourceNotFoundException ex, HttpServletRequest request) {
        log.warn("Resource not found [correlationId={}]: {}", CorrelationIdContext.get(), ex.getMessage());
        return build(HttpStatus.NOT_FOUND, ApiErrorCodes.RESOURCE_NOT_FOUND, ex.getMessage(), request, null);
    }

    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ApiErrorResponse> handleDuplicateResource(DuplicateResourceException ex, HttpServletRequest request) {
        log.warn("Duplicate resource conflict [correlationId={}]: {}", CorrelationIdContext.get(), ex.getMessage());
        return build(HttpStatus.CONFLICT, ApiErrorCodes.DUPLICATE_RESOURCE, ex.getMessage(), request, null);
    }

    @ExceptionHandler(BusinessRuleException.class)
    public ResponseEntity<ApiErrorResponse> handleBusinessRule(BusinessRuleException ex, HttpServletRequest request) {
        log.warn("Business rule violation [correlationId={}]: {}", CorrelationIdContext.get(), ex.getMessage());
        return build(HttpStatus.BAD_REQUEST, ApiErrorCodes.BUSINESS_RULE_VIOLATION, ex.getMessage(), request, null);
    }

    @ExceptionHandler(InvalidRequestException.class)
    public ResponseEntity<ApiErrorResponse> handleInvalidRequest(InvalidRequestException ex, HttpServletRequest request) {
        log.warn("Invalid request [correlationId={}]: {}", CorrelationIdContext.get(), ex.getMessage());
        return build(HttpStatus.BAD_REQUEST, ApiErrorCodes.INVALID_REQUEST, ex.getMessage(), request, null);
    }

    @ExceptionHandler({UnauthorizedException.class, AuthenticationException.class})
    public ResponseEntity<ApiErrorResponse> handleUnauthorized(Exception ex, HttpServletRequest request) {
        log.warn("Authentication failure [correlationId={}] on URI {}", CorrelationIdContext.get(), request.getRequestURI());
        return build(HttpStatus.UNAUTHORIZED, ApiErrorCodes.UNAUTHORIZED,
                "Authentication is required to access this resource", request, null);
    }

    @ExceptionHandler({ForbiddenOperationException.class, AccessDeniedException.class})
    public ResponseEntity<ApiErrorResponse> handleForbidden(Exception ex, HttpServletRequest request) {
        log.warn("Authorization denied [correlationId={}] on URI {}", CorrelationIdContext.get(), request.getRequestURI());
        String message = ex instanceof ForbiddenOperationException
                ? ex.getMessage()
                : "You do not have permission to perform this operation";
        return build(HttpStatus.FORBIDDEN, ApiErrorCodes.FORBIDDEN, message, request, null);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidationErrors(MethodArgumentNotValidException ex, HttpServletRequest request) {
        Map<String, String> errors = new LinkedHashMap<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            errors.putIfAbsent(fieldError.getField(), fieldError.getDefaultMessage());
        }
        log.warn("Validation failure [correlationId={}] on URI {}: {}", CorrelationIdContext.get(), request.getRequestURI(), errors);
        return build(HttpStatus.BAD_REQUEST, ApiErrorCodes.VALIDATION_ERROR,
                "Validation failed for one or more fields", request, errors);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiErrorResponse> handleConstraintViolation(ConstraintViolationException ex, HttpServletRequest request) {
        Map<String, String> errors = new LinkedHashMap<>();
        for (ConstraintViolation<?> violation : ex.getConstraintViolations()) {
            String path = violation.getPropertyPath() != null ? violation.getPropertyPath().toString() : "parameter";
            errors.putIfAbsent(path, violation.getMessage());
        }
        log.warn("Constraint violation [correlationId={}] on URI {}: {}", CorrelationIdContext.get(), request.getRequestURI(), errors);
        return build(HttpStatus.BAD_REQUEST, ApiErrorCodes.VALIDATION_ERROR,
                "Invalid request parameter value", request, errors.isEmpty() ? null : errors);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiErrorResponse> handleMissingParam(MissingServletRequestParameterException ex, HttpServletRequest request) {
        log.warn("Missing request parameter [correlationId={}]: {}", CorrelationIdContext.get(), ex.getParameterName());
        return build(HttpStatus.BAD_REQUEST, ApiErrorCodes.MISSING_PARAMETER,
                "Required request parameter '" + ex.getParameterName() + "' is missing", request, null);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex, HttpServletRequest request) {
        log.warn("Type mismatch [correlationId={}] for parameter {}", CorrelationIdContext.get(), ex.getName());
        return build(HttpStatus.BAD_REQUEST, ApiErrorCodes.TYPE_MISMATCH,
                "Invalid value for parameter '" + ex.getName() + "'", request, null);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiErrorResponse> handleUnreadableMessage(HttpMessageNotReadableException ex, HttpServletRequest request) {
        log.warn("Malformed JSON payload [correlationId={}] on URI {}", CorrelationIdContext.get(), request.getRequestURI());
        return build(HttpStatus.BAD_REQUEST, ApiErrorCodes.MALFORMED_JSON,
                "Malformed or invalid JSON request body", request, null);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiErrorResponse> handleDataIntegrityViolation(DataIntegrityViolationException ex, HttpServletRequest request) {
        log.warn("Data integrity violation [correlationId={}] on URI {}", CorrelationIdContext.get(), request.getRequestURI());
        return build(HttpStatus.CONFLICT, ApiErrorCodes.DATA_INTEGRITY_VIOLATION,
                "The requested operation conflicts with existing data constraints", request, null);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleNoResourceFound(NoResourceFoundException ex, HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, ApiErrorCodes.RESOURCE_NOT_FOUND,
                "The requested endpoint was not found", request, null);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiErrorResponse> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex, HttpServletRequest request) {
        return build(HttpStatus.METHOD_NOT_ALLOWED, ApiErrorCodes.METHOD_NOT_ALLOWED,
                "HTTP method '" + ex.getMethod() + "' is not supported for this endpoint", request, null);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleGenericException(Exception ex, HttpServletRequest request) {
        log.error("Unhandled exception [correlationId={}] at URI {}: ", CorrelationIdContext.get(), request.getRequestURI(), ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, ApiErrorCodes.INTERNAL_SERVER_ERROR,
                "An unexpected error occurred. Please contact support.", request, null);
    }

    private ResponseEntity<ApiErrorResponse> build(
            HttpStatus status,
            String errorCode,
            String message,
            HttpServletRequest request,
            Map<String, String> validationErrors
    ) {
        ApiErrorResponse body = ApiErrorResponse.of(
                status.value(),
                errorCode,
                status.getReasonPhrase(),
                message,
                request != null ? request.getRequestURI() : null,
                validationErrors
        );
        return ResponseEntity.status(status).body(body);
    }
}
