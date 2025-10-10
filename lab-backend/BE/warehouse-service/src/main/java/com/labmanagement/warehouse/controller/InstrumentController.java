package com.labmanagement.warehouse.controller;

import com.labmanagement.warehouse.model.Instrument;
import com.labmanagement.warehouse.service.InstrumentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.dao.InvalidDataAccessApiUsageException;

import java.util.List;

@RestController
@RequestMapping("/instruments")
@Tag(name = "Instruments", description = "CRUD operations for laboratory instruments")
@RequiredArgsConstructor
public class InstrumentController {

    private final InstrumentService instrumentService;

    @Operation(summary = "Create instrument", description = "Create and store a new instrument in the database.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Instrument created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input data")
    })
    @PostMapping
    public ResponseEntity<?> createInstrument(@RequestBody Instrument instrument) {
        try {
            Instrument saved = instrumentService.createInstrument(instrument);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(error("Failed to create instrument: " + e.getMessage()));
        }
    }

    @Operation(summary = "Get instrument by ID", description = "Retrieve an instrument by its unique ID.")
    @GetMapping("/{id}")
    public ResponseEntity<?> getInstrumentById(@PathVariable String id) {
        try {
            Instrument instrument = instrumentService.getInstrumentById(id);
            if (instrument == null)
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error("Instrument not found"));
            return ResponseEntity.ok(instrument);
        } catch (IllegalArgumentException | InvalidDataAccessApiUsageException e) {
            return ResponseEntity.badRequest().body(error("Invalid instrument ID"));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(error(e.getMessage()));
        }
    }

    //Get all instrument
    @Operation(summary = "Get all instruments", description = "Retrieve all instruments from the database.")
    @GetMapping
    public ResponseEntity<?> getAllInstruments() {
        try {
            List<Instrument> instruments = instrumentService.getAllInstruments();
            return ResponseEntity.ok(instruments);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(error("Failed to fetch instruments: " + e.getMessage()));
        }
    }

    @Operation(summary = "Update instrument", description = "Update details of an existing instrument by its ID.")
    @PutMapping("/{id}")
    public ResponseEntity<?> updateInstrument(@PathVariable String id, @RequestBody Instrument updatedInstrument) {
        try {
            Instrument updated = instrumentService.updateInstrument(id, updatedInstrument);
            if (updated == null)
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error("Instrument not found"));
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(error("Failed to update instrument: " + e.getMessage()));
        }
    }

    @Operation(summary = "Change instrument mode", description = "Change the operational mode of an instrument.")
    @PostMapping("/{id}/change-mode")
    public ResponseEntity<?> changeMode(
            @PathVariable String id,
            @RequestBody ModeChangeRequest request) {
        try {
            Instrument updated = instrumentService.changeInstrumentMode(id, request.mode, request.reason, request.userId);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(error("Failed to change mode: " + e.getMessage()));
        }
    }

    @Operation(summary = "Delete instrument", description = "Delete an instrument by its ID.")
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteInstrument(@PathVariable String id) {
        try {
            boolean deleted = instrumentService.deleteInstrument(id);
            if (!deleted)
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error("Instrument not found"));
            return ResponseEntity.ok(success("Instrument deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(error("Failed to delete instrument: " + e.getMessage()));
        }
    }

    // ---------- Helper Response Models ----------
    private record ErrorResponse(String message) {}
    private record SuccessResponse(String message) {}
    private record ModeChangeRequest(String mode, String reason, String userId) {}

    private ErrorResponse error(String msg) {
        return new ErrorResponse(msg);
    }

    private SuccessResponse success(String msg) {
        return new SuccessResponse(msg);
    }
}
