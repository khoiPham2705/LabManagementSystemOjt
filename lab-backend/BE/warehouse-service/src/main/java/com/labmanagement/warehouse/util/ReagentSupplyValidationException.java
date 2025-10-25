package com.labmanagement.warehouse.util;

import java.util.Map;


public class ReagentSupplyValidationException extends RuntimeException {

    private final Map<String, String> errors;

    public ReagentSupplyValidationException(String message, Map<String, String> errors) {
        super(message);
        this.errors = errors;
    }

    public Map<String, String> getErrors() {
        return errors;
    }
}
