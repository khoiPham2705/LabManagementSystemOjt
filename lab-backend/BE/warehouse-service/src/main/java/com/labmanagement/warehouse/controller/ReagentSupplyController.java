package com.labmanagement.warehouse.controller;

import com.labmanagement.warehouse.dto.ReagentSupplyInputDTO;
import com.labmanagement.warehouse.dto.ReagentSupplyOutputDTO;
import com.labmanagement.warehouse.interfaces.ReagentSupplyInterface;
import com.labmanagement.warehouse.util.ReagentSupplyValidationException;
import com.labmanagement.warehouse.util.NoMatchingReagentSupplyException;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
// import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;


/**
 * REST Controller for managing Reagent Supply History records
 * in the Warehouse Service.
 */
@RestController
@RequestMapping("/reagents/supply")
@RequiredArgsConstructor
@Tag(name = "Reagent Supply History", description = "Manage vendor reagent supply history in Warehouse Service")
// @SecurityScheme(
//     name = "bearerAuth",
//     type = SecuritySchemeType.HTTP,
//     scheme = "bearer",
//     bearerFormat = "JWT"
// )
// @SecurityRequirement(name = "bearerAuth")
public class ReagentSupplyController {

    private final ReagentSupplyInterface reagentSupplyService;
    private static record StructuredErrorResponse(String message, Map<String, String> errors) {} 
        private record ErrorResponse(String message) {}
    private ErrorResponse error(String msg) {
        return new ErrorResponse(msg);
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
    
    /**
     * Logs a new reagent supply receipt into the warehouse history.
     */
    @PostMapping
    // @PreAuthorize("hasAuthority('CREATE_REAGENT_SUPPLY')")
    @Operation(summary = "Log a new reagent supply receipt",
               description = "Creates a new immutable supply record linked to a reagent in Instrument Service.")
    public ResponseEntity<ReagentSupplyOutputDTO> logNewSupply(
             @RequestBody ReagentSupplyInputDTO inputDTO) {
        try{
        ReagentSupplyOutputDTO created = reagentSupplyService.logNewSupplyReceipt(inputDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
        }catch(ReagentSupplyValidationException e){
            throw e;
        }
    }

 @GetMapping // Maps to /reagents/supply
    // @PreAuthorize("hasAuthority('VIEW_REAGENT_SUPPLY')")
    @Operation(summary = "Search, filter, sort, and paginate reagent supply history",
                description = "Fetches a page of reagent supply records matching filter criteria.")
    public ResponseEntity<Map<String, Object>> getSupplyHistory(
                @RequestParam(required = false) String searchTerm,
                @RequestParam(defaultValue = "0") int page,
                @RequestParam(defaultValue = "10") int size,
                @RequestParam(defaultValue = "receiptDate") String sortBy,
                @RequestParam(defaultValue = "desc") String sortDirection) {
        
        // 1. Call the service method
        Page<ReagentSupplyOutputDTO> resultPage = reagentSupplyService.getSupplyHistory(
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
    /**
     * Retrieves a single reagent supply history record by its ID.
     */
    @GetMapping("/{id}")
    // @PreAuthorize("hasAuthority('VIEW_REAGENT_SUPPLY')")
    @Operation(summary = "Retrieve a reagent supply record by ID",
               description = "Returns the full details of one reagent supply history record.")
    public ResponseEntity<ReagentSupplyOutputDTO> getSupplyById(@PathVariable String id) {

        ReagentSupplyOutputDTO record = reagentSupplyService.getSupplyById(id);
        return ResponseEntity.ok(record);
    }
}
