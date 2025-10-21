package com.labmanagement.warehouse.controller;

import com.labmanagement.warehouse.dto.ReagentSupplyFilterDTO;
import com.labmanagement.warehouse.dto.ReagentSupplyInputDTO;
import com.labmanagement.warehouse.dto.ReagentSupplyOutputDTO;
import com.labmanagement.warehouse.interfaces.ReagentSupplyInterface;
import com.labmanagement.warehouse.util.NoMatchingReagentSupplyException;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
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

        @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Map<String, String> handleValidationExceptions(
            MethodArgumentNotValidException ex) {
        
        // This map collects all field errors, mapping the field name to its error message.
        Map<String, String> errors = new HashMap<>();
        
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });
        
        return errors;
    }

    @ResponseStatus(HttpStatus.NOT_FOUND) 
    @ExceptionHandler(NoMatchingReagentSupplyException.class)
    public Map<String, String> handleNoMatchingSupplyException(NoMatchingReagentSupplyException ex) {
        Map<String, String> error = new HashMap<>();
        error.put("error", ex.getMessage());
        return error;
    }
     
    /**
     * Logs a new reagent supply receipt into the warehouse history.
     */
    @PostMapping
    @Operation(summary = "Log a new reagent supply receipt",
               description = "Creates a new immutable supply record linked to a reagent in Instrument Service.")
    public ResponseEntity<ReagentSupplyOutputDTO> logNewSupply(
            @Valid @RequestBody ReagentSupplyInputDTO inputDTO) {

        ReagentSupplyOutputDTO created = reagentSupplyService.logNewSupplyReceipt(inputDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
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
            @Valid @ModelAttribute ReagentSupplyFilterDTO filterDTO) {

        List<ReagentSupplyOutputDTO> filteredHistory = reagentSupplyService.getSupplyHistory(filterDTO);
        return ResponseEntity.ok(filteredHistory);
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
