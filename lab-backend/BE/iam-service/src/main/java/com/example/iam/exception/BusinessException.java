package com.example.iam.exception;

import java.util.Map;

import lombok.Getter;

@Getter
public class BusinessException extends RuntimeException {
    private final int status;
    private final Map<String, String> errors;
    
    public BusinessException(int status, String message) {
        super(message);
        this.status = status;
        this.errors = null;
    }
    
    public BusinessException(int status, String message, Map<String, String> errors) {
        super(message);
        this.status = status;
        this.errors = errors;
    }
}