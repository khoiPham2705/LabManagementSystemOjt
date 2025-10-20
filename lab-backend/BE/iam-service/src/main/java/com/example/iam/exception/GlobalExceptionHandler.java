package com.example.iam.exception;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.example.iam.dto.response.ApiResponse;

import lombok.extern.slf4j.Slf4j;

/**
 * Global exception handler for IAM service
 * Provides consistent error responses across all endpoints
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
    
    // Error messages
    private static final String VALIDATION_FAILED = "Validation failed";
    private static final String INVALID_REQUEST_FORMAT = "Invalid request format";
    private static final String REQUEST_BODY_REQUIRED = "Request body is required";
    private static final String INVALID_JSON_FORMAT = "Invalid JSON format. Please check your request syntax";
    private static final String ACCESS_DENIED_MESSAGE = "Access denied. You don't have permission to perform this action";
    private static final String INTERNAL_SERVER_ERROR = "Internal server error";
    
    // Log messages
    private static final String LOG_VALIDATION_ERROR = "Validation errors: {}";
    private static final String LOG_JSON_PARSE_ERROR = "JSON parsing error: {}";
    private static final String LOG_ACCESS_DENIED = "Access denied: {}";
    private static final String LOG_UNHANDLED_EXCEPTION = "Unhandled exception: {} - {}";
    private static final String LOG_STACK_TRACE = "Stack trace: ";
    
    /**
     * Handle business exceptions with custom error messages
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse<Map<String, String>>> handleBusinessException(BusinessException ex) {
        log.warn("Business exception: {} - Status: {}", ex.getMessage(), ex.getStatus());
        return ResponseEntity.status(ex.getStatus())
                .body(ApiResponse.error(ex.getStatus(), ex.getMessage(), ex.getErrors()));
    }
    
    /**
     * Handle validation errors and return all field errors
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Map<String, String>>> handleValidationException(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        
        // Collect all field errors
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            errors.put(error.getField(), error.getDefaultMessage());
        }
        
        log.warn(LOG_VALIDATION_ERROR, errors);
        return ResponseEntity.badRequest()
                .body(ApiResponse.error(400, VALIDATION_FAILED, errors));
    }
    
    /**
     * Handle JSON parsing errors (e.g., malformed JSON, missing request body)
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse<Map<String, String>>> handleJsonParseException(HttpMessageNotReadableException ex) {
        Map<String, String> errors = new HashMap<>();
        String message = ex.getMostSpecificCause().getMessage();
        
        log.warn(LOG_JSON_PARSE_ERROR, message);
        
        // Check if request body is missing
        if (message != null && message.contains("Required request body is missing")) {
            errors.put("request", REQUEST_BODY_REQUIRED);
        } else {
            errors.put("request", INVALID_JSON_FORMAT);
        }
        
        return ResponseEntity.badRequest()
                .body(ApiResponse.error(400, INVALID_REQUEST_FORMAT, errors));
    }
    
    /**
     * Handle Access Denied exceptions (403 Forbidden)
     * When user doesn't have required privileges
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<Void>> handleAccessDeniedException(AccessDeniedException ex) {
        log.warn(LOG_ACCESS_DENIED, ex.getMessage());
        return ResponseEntity.status(403)
                .body(ApiResponse.error(403, ACCESS_DENIED_MESSAGE));
    }
    
    /**
     * Handle all unhandled exceptions
     * Last resort error handler
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleGenericException(Exception ex) {
        log.error(LOG_UNHANDLED_EXCEPTION, ex.getClass().getName(), ex.getMessage());
        log.error(LOG_STACK_TRACE, ex);
        return ResponseEntity.internalServerError()
                .body(ApiResponse.error(500, INTERNAL_SERVER_ERROR));
    }
}