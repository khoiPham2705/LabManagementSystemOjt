package com.labmanagement.warehouse.util;

import org.bson.types.ObjectId;
import org.springframework.stereotype.Component;



/**
 * Utility class for validating MongoDB ObjectIds and ID arrays.
 * Equivalent to errorHandler.js in Node.js.
 */
@Component
public class ErrorHandler {

    /**
     * Validate a single ObjectId.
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
     * Check if a given string is a valid MongoDB ObjectId.
     */
    public static boolean isValidObjectId(String id) {
        return id != null && ObjectId.isValid(id);
    }


}
