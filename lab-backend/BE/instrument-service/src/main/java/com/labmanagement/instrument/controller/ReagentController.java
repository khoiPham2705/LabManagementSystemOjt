package com.labmanagement.instrument.controller;

import com.labmanagement.instrument.dto.ReagentInputDTO;
import com.labmanagement.instrument.dto.ReagentOutputDTO;
import com.labmanagement.instrument.interfaces.ReagentInterface; // Use the interface
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.dao.DuplicateKeyException;

import java.util.List;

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

    private ErrorResponse error(String msg) {
        return new ErrorResponse(msg);
    }

    private SuccessResponse success(String msg) {
        return new SuccessResponse(msg);
    }

    // --- DTO for Batch Requests ---
    public static class IdRequest {
        private List<String> ids;

        public List<String> getIds() { return ids; }
        public void setIds(List<String> ids) { this.ids = ids; }
    }


    // --- CRUD Endpoints ---

    @Operation(summary = "Create new reagent", description = "Add a new reagent record to the database.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Reagent created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input data or duplicate name/lot number")
    })
    @PostMapping
    public ResponseEntity<?> createReagent(@Valid @RequestBody ReagentInputDTO reagentInput) {
        try {
            ReagentOutputDTO saved = reagentService.createReagent(reagentInput);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (DuplicateKeyException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(error(e.getMessage()));
        } catch (IllegalArgumentException e) {
             return ResponseEntity.badRequest().body(error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(error("Failed to create reagent: " + e.getMessage()));
        }
    }

    @Operation(summary = "Get all reagents", description = "Fetch all reagents from the database, sorted by creation time descending.")
    @GetMapping
    public ResponseEntity<List<ReagentOutputDTO>> getAllReagents() {
        return ResponseEntity.ok(reagentService.getAllReagents());
    }

    @Operation(summary = "Get reagent by ID", description = "Retrieve a reagent by its unique MongoDB ID.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Reagent found"),
        @ApiResponse(responseCode = "400", description = "Invalid ID format"),
        @ApiResponse(responseCode = "404", description = "Reagent not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<?> getReagentById(@PathVariable String id) {
        try {
            ReagentOutputDTO reagent = reagentService.getReagentById(id);
            if (reagent == null)
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error("Reagent not found with ID: " + id));
            return ResponseEntity.ok(reagent);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(error(e.getMessage()));
        }
    }

    @Operation(summary = "Get reagent by code", description = "Retrieve a reagent by its unique sequential code (e.g., REA-0001).")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Reagent found"),
        @ApiResponse(responseCode = "404", description = "Reagent not found")
    })
    @GetMapping("/code/{code}")
    public ResponseEntity<?> getReagentByCode(@PathVariable String code) {
        ReagentOutputDTO reagent = reagentService.getReagentByCode(code);
        if (reagent == null)
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error("Reagent not found with code: " + code));
        return ResponseEntity.ok(reagent);
    }

    @Operation(summary = "Update reagent", description = "Update an existing reagent by its ID. Only provided fields are updated.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Reagent updated successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid ID, invalid data, or duplicate name/lot number"),
        @ApiResponse(responseCode = "404", description = "Reagent not found")
    })
    @PatchMapping("/{id}")
    public ResponseEntity<?> updateReagent(@PathVariable String id, @RequestBody ReagentInputDTO updatedReagentInput) {
        try {
            ReagentOutputDTO updated = reagentService.updateReagent(id, updatedReagentInput);
            if (updated == null)
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error("Reagent not found with ID: " + id));
            return ResponseEntity.ok(updated);
        } catch (DuplicateKeyException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(error(e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(error("Failed to update reagent: " + e.getMessage()));
        }
    }

    @Operation(summary = "Delete reagent", description = "Delete a reagent from the database using its ID and re-sequence remaining items.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Reagent deleted successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid ID format"),
        @ApiResponse(responseCode = "404", description = "Reagent not found")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteReagent(@PathVariable String id) {
        try {
            boolean deleted = reagentService.deleteReagent(id);
            if (!deleted)
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error("Reagent not found with ID: " + id));
            return ResponseEntity.ok(success("Reagent deleted successfully. All remaining reagents have been re-sequenced."));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(error("Failed to delete reagent: " + e.getMessage()));
        }
    }

    @Operation(summary = "Get multiple reagents by IDs", description = "Retrieve a list of reagents matching multiple MongoDB IDs.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "List of reagents retrieved"),
        @ApiResponse(responseCode = "400", description = "Invalid or empty list of IDs")
    })
    @PostMapping("/batch")
    public ResponseEntity<?> getReagentsByIds(@RequestBody IdRequest request) {
        try {
            List<String> ids = request.getIds();
            List<ReagentOutputDTO> reagents = reagentService.getReagentsByIds(ids);
            return ResponseEntity.ok(reagents);
        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest().body(error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(error("Failed to fetch reagents by batch: " + e.getMessage()));
        }
    }
}
