package com.labmanagement.instrument.util;

import java.util.Map;


public class VendorValidationException extends RuntimeException {

    private final Map<String, String> errors;

    public VendorValidationException(String message, Map<String, String> errors) {
        super(message);
        this.errors = errors;
    }

    public Map<String, String> getErrors() {
        return errors;
    }
}
