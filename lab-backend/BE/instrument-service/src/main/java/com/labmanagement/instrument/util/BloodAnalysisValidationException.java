package com.labmanagement.instrument.util;

import java.util.Map;

public class BloodAnalysisValidationException extends RuntimeException{
        private final Map<String, String> errors;

    public BloodAnalysisValidationException(String message, Map<String, String> errors) {
        super(message);
        this.errors = errors;
    }

    public Map<String, String> getErrors() {
        return errors;
    }
}
