package com.labmanagement.warehouse.util;

public class NoMatchingReagentSupplyException extends RuntimeException {
    public NoMatchingReagentSupplyException(String message) {
        super(message);
    }
}
