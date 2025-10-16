package com.labmanagement.warehouse.controller;

import com.labmanagement.warehouse.dto.InstrumentInputDTO;
import com.labmanagement.warehouse.dto.InstrumentOutputDTO;
import com.labmanagement.warehouse.service.InstrumentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;


import java.util.List;

@RestController
@RequestMapping("/instruments")
@Tag(name = "Instruments", description = "CRUD operations for laboratory instruments")
@RequiredArgsConstructor
public class InstrumentController {

    private final InstrumentService instrumentService;

    // CREATE
    @Operation(summary = "Create a new instrument", description = "Create and store a new instrument in the database.")
    @ApiResponses({
        @ApiResponse(
            responseCode = "201",
            description = "Instrument created successfully",
            content = @Content(schema = @Schema(implementation = InstrumentOutputDTO.class))
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid instrument input data (e.g., missing required fields, empty request body)"
        ),
        @ApiResponse(
            responseCode = "409",
            description = "Name conflict: Instrument with this name already exists"
        ),
    })
    @PostMapping
    public ResponseEntity<?> createInstrument(@RequestBody InstrumentInputDTO instrumentInputDTO) {
            if (instrumentInputDTO == null) {
           return ResponseEntity.badRequest().body(error("Request body cannot be empty. Please provide instrument data."));
       }
       try {
            InstrumentOutputDTO saved = instrumentService.createInstrument(instrumentInputDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (IllegalArgumentException e) {
            if (e.getMessage().contains("Instrument with this name already exists")) {
                 return ResponseEntity.status(HttpStatus.CONFLICT).body(error(e.getMessage()));
            }

            return ResponseEntity.badRequest().body(error("Invalid instrument input data: " + e.getMessage()));
        }
    }

    //READ BY ID
    @Operation(summary = "Get instrument by ID", description = "Retrieve an instrument by its unique ID.")
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Instrument found",
            content = @Content(schema = @Schema(implementation = InstrumentOutputDTO.class))
        ),
    })
    @GetMapping("/{id}")
    public ResponseEntity<?> getInstrumentById(@PathVariable String id) {
       try {
            InstrumentOutputDTO instrument = instrumentService.getInstrumentById(id);
            if (instrument == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error("Instrument not found"));
            }
            return ResponseEntity.ok(instrument);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(error("Invalid instrument ID format"));
        }
    }

    //READ ALL
    @Operation(summary = "Get all instruments", description = "Retrieve all instruments from the database.")
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "List of instruments",
            content = @Content(schema = @Schema(implementation = InstrumentOutputDTO.class))
        )
    })
    @GetMapping
    public ResponseEntity<List<InstrumentOutputDTO>> getAllInstruments() {
        List<InstrumentOutputDTO> instruments = instrumentService.getAllInstruments();
        return ResponseEntity.ok(instruments);
    }

    //UPDATE
    @Operation(summary = "Update instrument", description = "Update details of an existing instrument by its ID.")
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Instrument updated successfully",
            content = @Content(schema = @Schema(implementation = InstrumentOutputDTO.class))
        ),
    })
    @PatchMapping("/{id}")
    public ResponseEntity<?> updateInstrument(
            @PathVariable String id,
            @RequestBody InstrumentInputDTO updatedInstrument) {
            if (updatedInstrument == null) {
             return ResponseEntity.badRequest().body(error("Request body cannot be empty. Please provide instrument data."));
         }

         try {
            InstrumentOutputDTO updated = instrumentService.updateInstrument(id, updatedInstrument);
            if (updated == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error("Instrument not found"));
            }
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException e) {
            if (e.getMessage().contains("Instrument with this name already exists")) {
                 return ResponseEntity.status(HttpStatus.CONFLICT).body(error(e.getMessage())); 
            }
            return ResponseEntity.badRequest().body(error("Invalid instrument ID or data: " + e.getMessage()));
        }
    }

    //MODE CHANGE
    @Operation(summary = "Change instrument mode", description = "Change the operational mode of an instrument.")
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Instrument mode changed successfully",
            content = @Content(schema = @Schema(implementation = InstrumentOutputDTO.class))
        )
    })
    @PostMapping("/{id}/change-mode")
    public ResponseEntity<?> changeMode(@PathVariable String id, @RequestBody ModeChangeRequest request) {
         try {
            InstrumentOutputDTO updated = instrumentService.changeInstrumentMode(id, request.mode, request.reason, request.userId);
            if (updated == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error("Instrument not found"));
            }
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(error("Invalid mode change request"));
        }
    }

    // DELETE
    @Operation(summary = "Delete instrument", description = "Delete an instrument by its ID.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Instrument deleted successfully"),

    })
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteInstrument(@PathVariable String id) {
       try {
            boolean deleted = instrumentService.deleteInstrument(id);
            if (!deleted) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error("Instrument not found"));
            }
            return ResponseEntity.ok(success("Instrument deleted successfully"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(error("Invalid instrument ID"));
        }
    }

    //Response Models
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
