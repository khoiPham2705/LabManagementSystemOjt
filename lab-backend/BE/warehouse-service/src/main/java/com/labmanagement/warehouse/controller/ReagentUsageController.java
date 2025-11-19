package com.labmanagement.warehouse.controller;

import com.labmanagement.warehouse.dto.*;
import com.labmanagement.warehouse.interfaces.*;
import com.labmanagement.warehouse.util.*;

import io.swagger.v3.oas.annotations.*;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.tags.*;
import lombok.*;

import org.springframework.data.domain.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.converter.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/reagents/usage")
@RequiredArgsConstructor
@Tag(name = "Reagent Usage History", description = "Manage reagent usage history")
@SecurityScheme(
    name = "bearerAuth",
    type = SecuritySchemeType.HTTP,
    scheme = "bearer",
    bearerFormat = "JWT"
)
@SecurityRequirement(name = "bearerAuth")
public class ReagentUsageController {

private final ReagentUsageInterface reagentUsageService;
private static record StructuredErrorResponse(String message, Map<String, String> errors){}
private record ErrorResponse(String message){}
private record SuccessResponse(String message) {}
private ErrorResponse error(String msg){
    return new ErrorResponse(msg);
}

    private SuccessResponse success(String msg) {
        return new SuccessResponse(msg);
    }

@ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(ReagentSupplyValidationException.class)
    public StructuredErrorResponse handleValidationExceptions(ReagentSupplyValidationException ex) {
    return new StructuredErrorResponse(ex.getMessage(),ex.getErrors());
    }

    @ResponseStatus(HttpStatus.NOT_FOUND) 
    @ExceptionHandler(NoMatchingReagentSupplyException.class)
    public Map<String, String> handleNoMatchingSupplyException(NoMatchingReagentSupplyException ex) {
        Map<String, String> error = new HashMap<>();
        error.put("error", ex.getMessage());
        return error;
    }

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

@PostMapping
    @Operation(summary = "Log a new reagent usage",
               description = "Creates a new reagent usage record from Test Order Service.")
    public ResponseEntity<ReagentUsageOutputDTO> logNewUsage(
             @RequestBody ReagentUsageInputDTO inputDTO) {
        try{
        ReagentUsageOutputDTO created = reagentUsageService.logNewUsageHistory(inputDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
        }catch(ReagentUsageValidationException e){
            throw e;
        }
    }

     @GetMapping 
    @Operation(summary = "Search, filter, sort, and paginate reagent usage history",
                description = "Fetches a page of reagent usage records matching filter criteria.")
    public ResponseEntity<Map<String, Object>> getUsageHistory(
                @RequestParam(required = false) String searchTerm,
                @RequestParam(defaultValue = "0") int page,
                @RequestParam(defaultValue = "10") int size,
                @RequestParam(defaultValue = "receiptDate") String sortBy,
                @RequestParam(defaultValue = "desc") String sortDirection) {
        
        // 1. Call the service method
        Page<ReagentUsageOutputDTO> resultPage = reagentUsageService.getUsageHistory(
            searchTerm, page, size, sortBy, sortDirection
        );

        // 2. Structure the Page object into a simple Map for the API response
        Map<String, Object> response = Map.of(
            "content", resultPage.getContent(),
            "page", resultPage.getNumber(),
            "size", resultPage.getSize(),
            "totalElements", resultPage.getTotalElements(),
            "totalPages", resultPage.getTotalPages(),
            "last", resultPage.isLast()
        );

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Retrieve a reagent usage record by ID",
               description = "Returns the full details of one reagent usage history record.")
    public ResponseEntity<ReagentUsageOutputDTO> getUsageById(@PathVariable String id) {

        ReagentUsageOutputDTO record = reagentUsageService.getUsageById(id);
        return ResponseEntity.ok(record);
    }

        @DeleteMapping("/{id}")
            @Operation(summary = "Delete reagent usage record (soft delete)", description = "Soft delete an reagent usage record by its ID.")
    public ResponseEntity<?> deleteUsage(@PathVariable String id) {
        try {
            boolean deleted = reagentUsageService.deleteUsage(id);
            if (!deleted) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error("Reagent usage record not found"));
            }
            return ResponseEntity.ok(success("Reagent usage record deleted successfully"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(error(e.getMessage()));
        }
    }
    
}
