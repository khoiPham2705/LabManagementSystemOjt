package com.labmanagement.warehouse.controller;

import com.labmanagement.warehouse.dto.InstrumentInputDTO;
import com.labmanagement.warehouse.dto.InstrumentOutputDTO;
import com.labmanagement.warehouse.dto.InstrumentUpdateInputDTO;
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
import org.springframework.validation.FieldError; 
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.util.List;
import java.util.Map; 
import java.util.HashMap;

@RestController
@RequestMapping("/instruments")
@Tag(name = "Instruments", description = "CRUD operations for laboratory instruments")
@RequiredArgsConstructor
public class InstrumentController {

    private final InstrumentService instrumentService;
    private static record StructuredErrorResponse(String message, Map<String, String> errors) {} 
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public StructuredErrorResponse handleValidationExceptions(MethodArgumentNotValidException ex) {
    Map<String, String> errors = new HashMap<>();
 
    ex.getBindingResult().getAllErrors().forEach(error -> {
    if (error instanceof FieldError fieldError) {
        errors.put(fieldError.getField(), fieldError.getDefaultMessage());
    } else {
        errors.put(error.getObjectName(), error.getDefaultMessage());
    }
    });
 
    return new StructuredErrorResponse("Validation failed", errors);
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
    public ResponseEntity<?> createInstrument(@Valid @RequestBody InstrumentInputDTO instrumentInputDTO) {
            if (instrumentInputDTO == null) {
            return ResponseEntity.badRequest().body(error("Request body cannot be empty. Please provide instrument data."));
        }
        try {
            InstrumentOutputDTO createdInstrument = instrumentService.createInstrument(instrumentInputDTO);
            return new ResponseEntity<>(createdInstrument, HttpStatus.CREATED);
        }catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(error(e.getMessage()));
        }catch (IllegalStateException e){
    Map<String, String> errors = new HashMap<>();
     errors.put("name", e.getMessage()); 
    return ResponseEntity.status(HttpStatus.CONFLICT).body(new StructuredErrorResponse("Conflict error", errors));
    } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(error("Failed to create instrument: " + e.getMessage()));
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
        @ApiResponse(
            responseCode = "404",
            description = "Instrument not found"
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid instrument ID format"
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
            // Catches validation errors like "Invalid ID format"
            return ResponseEntity.badRequest().body(error("Invalid instrument ID or data: " + e.getMessage()));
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
        @ApiResponse(
            responseCode = "404",
            description = "Instrument not found"
        ),
        @ApiResponse(
            responseCode = "409",
            description = "Name conflict: Instrument with this name already exists"
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid instrument ID or input data"
        ),
    })
    @PatchMapping("/{id}")
    public ResponseEntity<?> updateInstrument(
            @PathVariable String id,
            @RequestBody InstrumentUpdateInputDTO updatedInstrument) {
            if (updatedInstrument == null) {
             return ResponseEntity.badRequest().body(error("Request body cannot be empty. Please provide instrument data."));
           }

           try {
             InstrumentOutputDTO updated = instrumentService.updateInstrument(id, updatedInstrument);
             if (updated == null) {
                 return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error("Instrument not found"));
             }
             return ResponseEntity.ok(updated);
         }  catch (IllegalArgumentException e) {
            // Catches validation errors like "Invalid ID format" or "Invalid status"
            return ResponseEntity.badRequest().body(error(e.getMessage()));
        }catch (IllegalStateException e){
    Map<String, String> errors = new HashMap<>();
     errors.put("name", e.getMessage()); 
    return ResponseEntity.status(HttpStatus.CONFLICT).body(new StructuredErrorResponse("Conflict error", errors));
    } catch (Exception e) {
             return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error(e.getMessage()));
        }
    }

    //MODE CHANGE
    @Operation(summary = "Change instrument mode", description = "Change the operational mode of an instrument.")
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Instrument mode changed successfully",
            content = @Content(schema = @Schema(implementation = InstrumentOutputDTO.class))
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Instrument not found"
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid mode or instrument ID"
        ),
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
            // Catches all 400 errors: invalid mode, missing reason/userId, or invalid ID format
            return ResponseEntity.badRequest().body(error(e.getMessage()));
        }
    }

    // DELETE
    @Operation(summary = "Delete instrument (soft delete)", description = "Soft delete an instrument by its ID.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Instrument deleted successfully"),
        @ApiResponse(responseCode = "404", description = "Instrument not found"),
        @ApiResponse(responseCode = "400", description = "Invalid instrument ID format"),
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteInstrument(@PathVariable String id) {
        try {
            boolean deleted = instrumentService.deleteInstrument(id);
            if (!deleted) {
                // The service returns false if findByIdAndDeletedIsFalse returns null (i.e., not found or already deleted)
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error("Instrument not found"));
            }
            return ResponseEntity.ok(success("Instrument deleted successfully"));
        } catch (IllegalArgumentException e) {
            // Catches validation errors like "Invalid ID format"
            return ResponseEntity.badRequest().body(error(e.getMessage()));
        }
    }


}
