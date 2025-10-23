package com.labmanagement.instrument.util;

import java.util.Map;


public class ReagentValidationException extends RuntimeException {

    private final Map<String, String> errors;

    public ReagentValidationException(String message, Map<String, String> errors) {
        super(message);
        this.errors = errors;
    }

    public Map<String, String> getErrors() {
        return errors;
    }
}
