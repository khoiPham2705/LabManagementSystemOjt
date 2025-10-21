package com.labmanagement.instrument.controller;

import com.labmanagement.instrument.dto.ReagentInputDTO;
import com.labmanagement.instrument.dto.ReagentOutputDTO;
import com.labmanagement.instrument.dto.ReagentUpdateInputDTO;
import com.labmanagement.instrument.interfaces.ReagentInterface; // Use the interface
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.validation.FieldError;
import org.springframework.http.converter.HttpMessageNotReadableException; // New import

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/reagents")
@Tag(name = "Reagents", description = "CRUD operations for laboratory reagents")
public class ReagentController {

    // Depend on the interface for better abstraction
    @Autowired
    private ReagentInterface reagentService;

    // --- Response Helpers ---
    private static record ErrorResponse(String message) {}
    private static record SuccessResponse(String message) {}
    // Custom record for validation errors (matches your requested format)
    //Record for the desired structured validation error response
    private static record StructuredErrorResponse(String message, Map<String, String> error) {}
    // DTO for batch request body, using Java Records for immutability
    private static record IdRequest(List<String> ids) {}

    private ErrorResponse error(String msg) {
        return new ErrorResponse(msg);
    }
    
    private SuccessResponse success(String msg) {
        return new SuccessResponse(msg);
    }

    // --- Validation Exception Handler ---

    /**
     * Handles validation errors resulting from @Valid annotated DTOs.
     * Extracts the first field error message and returns it in the desired format.
     */
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public StructuredErrorResponse handleValidationExceptions(MethodArgumentNotValidException ex) {
        // This map collects all field errors, mapping the field name to its error message.
        Map<String, String> errors = new HashMap<>();
        
        ex.getBindingResult().getAllErrors().forEach(error -> {
            // Check if it's a field error or a global object error
            if (error instanceof FieldError fieldError) {
                // For field-specific errors
                errors.put(fieldError.getField(), fieldError.getDefaultMessage());
            } else  {
                // For class-level/global errors (if any are configured)
                errors.put(error.getObjectName(), error.getDefaultMessage());
            }
        });
        
        return new StructuredErrorResponse("Validation failed", errors);
    }
    
    /**
     * Handles JSON parsing errors, primarily for incorrect date formats or invalid types.
     */
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ErrorResponse handleJsonParsingExceptions(HttpMessageNotReadableException ex) {
        // Get the root cause, which is often a Jackson exception, and safely extract its message.
        Throwable rootCause = ex.getRootCause();
        String rootMsg = rootCause != null ? rootCause.getMessage() : null;

        // 1. Check for date parsing errors (e.g., "dagsd" or "2025-1-1").
        // DateTimeParseException messages typically contain "could not be parsed" or refer to LocalDate.
        if (rootMsg != null && (rootMsg.contains("LocalDate") || rootMsg.contains("could not be parsed"))) {
             // Specific error message for date format issues
             return error("Invalid date format. Date must be YYYY-MM-DD.");
        }
        
        // 2. Check for missing quotes or general JSON structure error (e.g., Malformed JSON)
        // Fallback to the main exception message if root cause is null, to check for common parsing errors.
        String messageToCheck = rootMsg != null ? rootMsg : ex.getMessage();
        
        if (messageToCheck != null && messageToCheck.contains("Unexpected token")) {
             return error("Malformed JSON. Please ensure all string values (like Lot Number) are enclosed in quotes.");
        }
        
        // Fallback for any other parsing error
        return error("Invalid request body. Please check the format of all fields.");
    }

    // --- CRUD Endpoints ---

    @Operation(summary = "Create a new reagent", description = "Creates a new reagent entry with a generated code.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Reagent created successfully",
         content = @Content(schema = @Schema(implementation = ReagentOutputDTO.class))),
        @ApiResponse(responseCode = "400", description = "Invalid data provided (empty fields, format error, or past expiration date)"),
        @ApiResponse(responseCode = "409", description = "Duplicate name and lot number")
    })
    @PostMapping
    public ResponseEntity<?> createReagent(@Valid @RequestBody ReagentInputDTO data) {
        try {
            ReagentOutputDTO newReagent = reagentService.createReagent(data);
            return ResponseEntity.status(HttpStatus.CREATED).body(newReagent);
        } catch (DuplicateKeyException e) {
            Map<String, String> errors = new HashMap<>();
            // Using "combination" key to indicate the error spans multiple fields
            errors.put("combination", e.getMessage()); 
            return ResponseEntity.status(HttpStatus.CONFLICT).body(new StructuredErrorResponse("Resource Conflict", errors));
        } catch (IllegalArgumentException e) {
            // Handle validation errors from the service layer (if any are introduced later)
            return ResponseEntity.badRequest().body(error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(error("Failed to create reagent: " + e.getMessage()));
        }
    }

    @Operation(summary = "Get all reagents", description = "Retrieves a list of all active (non-deleted) reagents, ordered by creation date descending.")
    @ApiResponse(responseCode = "200", description = "List of all active reagents retrieved",
    content = @Content(schema = @Schema(implementation = ReagentOutputDTO.class)))
    @GetMapping
    public ResponseEntity<List<ReagentOutputDTO>> getAllReagents() {
        return ResponseEntity.ok(reagentService.getAllReagents());
    }

    @Operation(summary = "Get reagent by ID", description = "Retrieve a single active reagent using its MongoDB ID.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Reagent retrieved",
        content = @Content(schema = @Schema(implementation = ReagentOutputDTO.class))),
        @ApiResponse(responseCode = "400", description = "Invalid ID format"),
        @ApiResponse(responseCode = "404", description = "Reagent not found or is soft-deleted")
    })
    @GetMapping("/{id}")
    public ResponseEntity<?> getReagentById(@PathVariable String id) {
        try {
            ReagentOutputDTO reagent = reagentService.getReagentById(id);
            if (reagent == null) {
                // Check for null because the service layer returns null if not found (or soft-deleted)
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error("Active reagent not found with ID: " + id));
            }
            return ResponseEntity.ok(reagent);
        } catch (IllegalArgumentException e) {
            // Catches ID validation errors from ErrorHandler
            return ResponseEntity.badRequest().body(error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(error("Failed to fetch reagent by ID: " + e.getMessage()));
        }
    }
    
    @Operation(summary = "Get reagent by code", description = "Retrieve a single active reagent using its auto-generated unique code (e.g., REA-0001).")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Reagent retrieved",
        content = @Content(schema = @Schema(implementation = ReagentOutputDTO.class))),
        @ApiResponse(responseCode = "404", description = "Reagent not found or is soft-deleted")
    })
    @GetMapping("/code/{code}")
    public ResponseEntity<?> getReagentByCode(@PathVariable String code) {
        try {
            ReagentOutputDTO reagent = reagentService.getReagentByCode(code);
            if (reagent == null) {
                // Check for null because the service layer returns null if not found (or soft-deleted)
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error("Active reagent not found with code: " + code));
            }
            return ResponseEntity.ok(reagent);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(error("Failed to fetch reagent by code: " + e.getMessage()));
        }
    }

    @Operation(summary = "Partially update reagent by ID", description = "Updates one or more fields of an existing active reagent. Omitted fields are not changed.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Reagent updated successfully",
        content = @Content(schema = @Schema(implementation = ReagentOutputDTO.class))),
        @ApiResponse(responseCode = "400", description = "Invalid data or ID format"),
        @ApiResponse(responseCode = "404", description = "Reagent not found or is soft-deleted"),
        @ApiResponse(responseCode = "409", description = "Duplicate name and lot number combination")
    })
    @PatchMapping("/{id}")
    public ResponseEntity<?> updateReagent(@PathVariable String id, @Valid @RequestBody ReagentUpdateInputDTO data) {
        try {
            ReagentOutputDTO updatedReagent = reagentService.updateReagent(id, data);
            if (updatedReagent == null) {
                // Check for null because the service layer returns null if ID not found or is soft-deleted
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error("Active reagent not found with ID: " + id));
            }
            return ResponseEntity.ok(updatedReagent);
        } catch (DuplicateKeyException e) {
            Map<String, String> errors = new HashMap<>();
            // Using "combination" key to indicate the error spans multiple fields
            errors.put("combination", e.getMessage()); 
            return ResponseEntity.status(HttpStatus.CONFLICT).body(new StructuredErrorResponse("Conflict error", errors));
        } catch (IllegalArgumentException e) {
            // Catches ID validation errors from ErrorHandler
            return ResponseEntity.badRequest().body(error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(error("Failed to update reagent: " + e.getMessage()));
        }
    }
    
    @Operation(summary = "Soft Delete reagent by ID", description = "Marks a reagent as soft-deleted. The unique code is retained.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Reagent successfully soft-deleted"),
        @ApiResponse(responseCode = "400", description = "Invalid ID format"),
        @ApiResponse(responseCode = "404", description = "Reagent not found or already deleted")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteReagent(@PathVariable String id) {
        try {
            boolean deleted = reagentService.deleteReagent(id);
            if (!deleted)
                // The service returns false if the item was not found OR if it was already deleted/not active.
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error("Active reagent not found with ID: " + id + ", or it was already deleted."));
            
            return ResponseEntity.ok(success("Reagent successfully soft-deleted."));
        } catch (IllegalArgumentException e) {
            // Catches ID validation errors from ErrorHandler
            return ResponseEntity.badRequest().body(error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(error("Failed to soft delete reagent: " + e.getMessage()));
        }
    }

    @Operation(summary = "Get multiple reagents by IDs", description = "Retrieve a list of active reagents matching multiple MongoDB IDs.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "List of active reagents retrieved",
        content = @Content(schema = @Schema(implementation = ReagentOutputDTO.class))),
        @ApiResponse(responseCode = "400", description = "Invalid or empty list of IDs or invalid ID format")
    })
    @PostMapping("/batch")
    public ResponseEntity<?> getReagentsByIds(@RequestBody IdRequest request) {
        try {
            List<String> ids = request.ids();
            List<ReagentOutputDTO> reagents = reagentService.getReagentsByIds(ids);
            return ResponseEntity.ok(reagents);
        } catch (IllegalArgumentException e) {
            // Catches validation errors for the list of IDs (null, empty, or invalid format)
            return ResponseEntity.badRequest().body(error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(error("Failed to fetch reagents by batch: " + e.getMessage()));
        }
    }
}
