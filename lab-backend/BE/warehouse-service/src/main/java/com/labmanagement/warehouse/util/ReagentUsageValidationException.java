package com.labmanagement.warehouse.util;

import java.util.Map;

public class ReagentUsageValidationException extends RuntimeException{
    
        private final Map<String, String> errors;

    public ReagentUsageValidationException(String message, Map<String, String> errors) {
        super(message);
        this.errors = errors;
    }

    public Map<String, String> getErrors() {
        return errors;
    }
}
