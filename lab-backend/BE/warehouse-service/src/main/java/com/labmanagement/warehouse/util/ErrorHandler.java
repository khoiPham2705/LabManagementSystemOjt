package com.labmanagement.warehouse.util;

import org.bson.types.ObjectId;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Utility class for validating MongoDB ObjectIds and ID arrays.
 * Equivalent to errorHandler.js in Node.js.
 */
@Component
public class ErrorHandler {

    /**
     * Validate a single ObjectId.
     */
    public static ResponseEntity<?> validateObjectId(String id) {
        if (!ObjectId.isValid(id)) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(error("Invalid ID format"));
        }
        return null;
    }

    /**
     * Validate a list of ObjectIds.
     */
    public static List<String> validateArrayObjectIds(List<String> ids, String fieldName) {
        if (ids == null) {
            throw new IllegalArgumentException(fieldName + " is required");
        }

        if (ids.isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty");
        }

        List<String> invalidIds = ids.stream()
                .filter(id -> id == null || !ObjectId.isValid(id))
                .collect(Collectors.toList());

        if (!invalidIds.isEmpty()) {
            throw new IllegalArgumentException("Invalid " + fieldName);
        }

        return ids;
    }

    /**
     * Check if a given string is a valid MongoDB ObjectId.
     */
    public static boolean isValidObjectId(String id) {
        return id != null && ObjectId.isValid(id);
    }

    // ---------- Helper record ----------
    private static record ErrorResponse(String message) {}

    private static ErrorResponse error(String msg) {
        return new ErrorResponse(msg);
    }
}
