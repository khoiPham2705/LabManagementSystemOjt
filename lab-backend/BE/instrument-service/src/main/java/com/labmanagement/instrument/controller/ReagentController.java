package com.labmanagement.instrument.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
// import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.labmanagement.instrument.dto.ReagentInputDTO;
import com.labmanagement.instrument.dto.ReagentOutputDTO;
import com.labmanagement.instrument.dto.ReagentUpdateInputDTO;
import com.labmanagement.instrument.interfaces.ReagentInterface;
import com.labmanagement.instrument.util.ReagentValidationException; 

import io.swagger.v3.oas.annotations.Operation;
// import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
// import io.swagger.v3.oas.annotations.security.SecurityRequirement;
// import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/reagents")
@Tag(name = "Reagents", description = "CRUD operations for laboratory reagents")
// @SecurityScheme(
//     name = "bearerAuth",
//     type = SecuritySchemeType.HTTP,
//     scheme = "bearer",
//     bearerFormat = "JWT"
// )
// @SecurityRequirement(name = "bearerAuth")
public class ReagentController {

    @Autowired
    private ReagentInterface reagentService;

    // --- Response Helpers ---
    private static record ErrorResponse(String message) {}
    private static record SuccessResponse(String message) {}
    // Custom record for validation errors (matches requested format)
    private static record StructuredErrorResponse(String message, Map<String, String> error) {}
    private static record IdRequest(List<String> ids) {}

    private ErrorResponse error(String msg) {
        return new ErrorResponse(msg);
    }
    
    private SuccessResponse success(String msg) {
        return new SuccessResponse(msg);
    }

    // --- Validation Exception Handlers ---

    /**
     * Handles custom service-level validation errors.
     * Returns the exact desired structured error format.
     */
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(ReagentValidationException.class)
    public StructuredErrorResponse handleReagentValidationExceptions(ReagentValidationException ex) {
        // Returns the message and the map of field errors from the exception
        return new StructuredErrorResponse(ex.getMessage(), ex.getErrors());
    }

    /**
     * Handles JSON parsing errors, primarily for incorrect date formats or invalid types.
     */
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ErrorResponse handleJsonParsingExceptions(HttpMessageNotReadableException ex) {
        Throwable rootCause = ex.getRootCause();
        String rootMsg = rootCause != null ? rootCause.getMessage() : null;

                String messageToCheck = rootMsg != null ? rootMsg : ex.getMessage();
        
        if (messageToCheck != null && messageToCheck.contains("Unexpected token")) {
             return error("Malformed JSON. Please ensure all string values (like Lot Number) are enclosed in quotes.");
        }
        // Fallback for general JSON structure error
        return error("Invalid request body. Please check the format and types of all fields.");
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
    // @PreAuthorize("hasAuthority('CREATE_REAGENT')")
    // Removed @Valid annotation
    public ResponseEntity<?> createReagent(@RequestBody ReagentInputDTO data) {
        try {
            ReagentOutputDTO newReagent = reagentService.createReagent(data);
            return ResponseEntity.status(HttpStatus.CREATED).body(newReagent);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(error(e.getMessage()));
        } catch (ReagentValidationException e) {
            throw e; 
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(error("Failed to create reagent: " + e.getMessage()));
        }
    }

    @Operation(summary = "Get all reagents", description = "Retrieves a list of all active (non-deleted) reagents, ordered by creation date descending.")
    @ApiResponse(responseCode = "200", description = "List of all active reagents retrieved",
    content = @Content(schema = @Schema(implementation = ReagentOutputDTO.class)))
    @GetMapping
    // @PreAuthorize("hasAuthority('VIEW_REAGENT')")
    public ResponseEntity<?> getAllReagents(
        @RequestParam(required = false) String searchTerm,
            @RequestParam(defaultValue = "0") int page,
    @RequestParam(defaultValue = "10") int size,
    @RequestParam(defaultValue = "createdAt") String sortBy,
    @RequestParam(defaultValue = "desc") String sortDirection
    ) {
    Page<ReagentOutputDTO> result = reagentService.searchAndSortReagents(searchTerm, sortBy, sortDirection, page, size);
    Map<String, Object> response = Map.of(
        "content", result.getContent(),
        "page", result.getNumber(),
        "size", result.getSize(),
        "totalElements", result.getTotalElements(),
        "totalPages", result.getTotalPages(),
        "first", result.isFirst(),
        "last", result.isLast(),
        "hasNext", result.hasNext(),
        "hasPrevious", result.hasPrevious()
    );
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get reagent by ID", description = "Retrieve a single active reagent using its MongoDB ID.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Reagent retrieved",
        content = @Content(schema = @Schema(implementation = ReagentOutputDTO.class))),
        @ApiResponse(responseCode = "400", description = "Invalid ID format"),
        @ApiResponse(responseCode = "404", description = "Reagent not found or is soft-deleted")
    })
    @GetMapping("/{id}")
    // @PreAuthorize("hasAuthority('VIEW_REAGENT')")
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
    // @PreAuthorize("hasAuthority('UPDATE_REAGENT')")
    public ResponseEntity<?> updateReagent(@PathVariable String id, @RequestBody ReagentUpdateInputDTO data) {
        try {
            ReagentOutputDTO updatedReagent = reagentService.updateReagent(id, data);
            if (updatedReagent == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error("Active reagent not found with ID: " + id));
            }
            return ResponseEntity.ok(updatedReagent);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(error(e.getMessage()));
        } catch (ReagentValidationException e) {

            throw e; 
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
    // @PreAuthorize("hasAuthority('DELETE_REAGENT')")
    public ResponseEntity<?> deleteReagent(@PathVariable String id) {
        try {
            boolean deleted = reagentService.deleteReagent(id);
            if (!deleted)
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error("Active reagent not found with ID: " + id + ", or it was already deleted."));
            
            return ResponseEntity.ok(success("Reagent successfully soft-deleted."));
        } catch (IllegalArgumentException e) {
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
    // @PreAuthorize("hasAuthority('VIEW_REAGENT')")
    public ResponseEntity<?> getReagentsByIds(@RequestBody IdRequest request) {
        try {
            List<String> ids = request.ids();
            List<ReagentOutputDTO> reagents = reagentService.getReagentsByIds(ids);
            return ResponseEntity.ok(reagents);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(error("Failed to fetch reagents by batch: " + e.getMessage()));
        }
    }


}