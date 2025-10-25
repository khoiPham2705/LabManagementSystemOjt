package com.labmanagement.warehouse.controller;

import com.labmanagement.warehouse.dto.ReagentSupplyFilterDTO;
import com.labmanagement.warehouse.dto.ReagentSupplyInputDTO;
import com.labmanagement.warehouse.dto.ReagentSupplyOutputDTO;
import com.labmanagement.warehouse.interfaces.ReagentSupplyInterface;
import com.labmanagement.warehouse.util.ReagentSupplyValidationException;
import com.labmanagement.warehouse.util.NoMatchingReagentSupplyException;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * REST Controller for managing Reagent Supply History records
 * in the Warehouse Service.
 */
@RestController
@RequestMapping("/reagents/supply")
@RequiredArgsConstructor
@Tag(name = "Reagent Supply History", description = "Manage vendor reagent supply history in Warehouse Service")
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

    /**
     * Retrieves ALL reagent supply history records.
     */
    @GetMapping("/all")
    @Operation(summary = "Retrieve all reagent supply history",
               description = "Fetches all reagent supply history records without filters.")
    public ResponseEntity<List<ReagentSupplyOutputDTO>> getAllSupplyHistory() {

        // Create an empty filter DTO to fetch all
        ReagentSupplyFilterDTO emptyFilter = new ReagentSupplyFilterDTO();
        List<ReagentSupplyOutputDTO> history = reagentSupplyService.getSupplyHistory(emptyFilter);
        return ResponseEntity.ok(history);
    }

    /**
     * Retrieves reagent supply history with filters.
     * Supports filtering by reagent ID, vendor name, and date range.
     */
    @GetMapping("/filter")
    @Operation(summary = "Retrieve filtered reagent supply history",
               description = "Fetches reagent supply history records matching filter criteria.")
    public ResponseEntity<List<ReagentSupplyOutputDTO>> getFilteredSupplyHistory(
            @ModelAttribute ReagentSupplyFilterDTO filterDTO) {
        try{
        List<ReagentSupplyOutputDTO> filteredHistory = reagentSupplyService.getSupplyHistory(filterDTO);
        return ResponseEntity.ok(filteredHistory);
        }catch(NoMatchingReagentSupplyException e){
          throw e;
        }catch(ReagentSupplyValidationException e){
        throw e;
        }
    }

    /**
     * Retrieves a single reagent supply history record by its ID.
     */
    @GetMapping("/{id}")
    @Operation(summary = "Retrieve a reagent supply record by ID",
               description = "Returns the full details of one reagent supply history record.")
    public ResponseEntity<ReagentSupplyOutputDTO> getSupplyById(@PathVariable String id) {

        ReagentSupplyOutputDTO record = reagentSupplyService.getSupplyById(id);
        return ResponseEntity.ok(record);
    }
}
