package com.labmanagement.instrument.util;

import org.bson.types.ObjectId;

import java.util.List;
import java.util.stream.Collectors;


public class ErrorHandler {

    /**
     * Validate a single ObjectId.
     * Throws IllegalArgumentException if the ID format is invalid.
     */
    public static void validateObjectId(String id) {
        if (id == null || id.isEmpty()) {
            throw new IllegalArgumentException("ID must not be null or empty");
        }
        if (!ObjectId.isValid(id)) {
            throw new IllegalArgumentException("Invalid ID format: " + id);
        }
    }

    /**
     * Validate a list of ObjectIds.
     * Throws IllegalArgumentException if the list is null, empty, or contains invalid IDs.
     */
    public static List<String> validateArrayObjectIds(List<String> ids, String fieldName) {
        if (ids == null) {
            throw new IllegalArgumentException(fieldName + " is required");
        }

        if (ids.isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty");
        }

        List<String> invalidIds = ids.stream()
                // Checks for null or invalid ObjectId format
                .filter(id -> id == null || !ObjectId.isValid(id))
                .collect(Collectors.toList());

        if (!invalidIds.isEmpty()) {
            // It's often helpful to indicate how many invalid IDs were found.
            throw new IllegalArgumentException("Contains " + invalidIds.size() + " invalid ID(s) in " + fieldName);
        }

        return ids;
    }

    /**
     * Check if a given string is a valid MongoDB ObjectId.
     */
    public static boolean isValidObjectId(String id) {
        return id != null && ObjectId.isValid(id);
    }
}
