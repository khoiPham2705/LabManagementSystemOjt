package com.labmanagement.warehouse.controller;

import com.labmanagement.warehouse.dto.InstrumentInputDTO;
import com.labmanagement.warehouse.dto.InstrumentOutputDTO;
import com.labmanagement.warehouse.dto.InstrumentUpdateInputDTO;
import com.labmanagement.warehouse.util.InstrumentValidationException;
import com.labmanagement.warehouse.service.InstrumentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme; 
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
// import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;



import java.util.Map; 


@RestController
@RequestMapping("/instruments")
@Tag(name = "Instruments", description = "CRUD operations for laboratory instruments")
@RequiredArgsConstructor
// @SecurityScheme(
//     name = "bearerAuth", // The name used in @SecurityRequirement later
//     type = SecuritySchemeType.HTTP,
//     scheme = "bearer",
//     bearerFormat = "JWT"
// )
// @SecurityRequirement(name = "bearerAuth")
public class InstrumentController {


    private final InstrumentService instrumentService;
    private static record StructuredErrorResponse(String message, Map<String, String> errors) {} 
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(InstrumentValidationException.class)
    public StructuredErrorResponse handleValidationExceptions(InstrumentValidationException ex) {
    return new StructuredErrorResponse(ex.getMessage(),ex.getErrors());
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
    //Response Models
    private record ErrorResponse(String message) {}
    private record SuccessResponse(String message) {}
    private record ModeChangeRequest(String mode, String reason) {}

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
    // @PreAuthorize("hasAuthority('CREATE_INSTRUMENT')")
    public ResponseEntity<?> createInstrument(@RequestBody InstrumentInputDTO instrumentInputDTO) {
            if (instrumentInputDTO == null) {
            return ResponseEntity.badRequest().body(error("Request body cannot be empty. Please provide instrument data."));
        }
        try {
            InstrumentOutputDTO createdInstrument = instrumentService.createInstrument(instrumentInputDTO);
            return new ResponseEntity<>(createdInstrument, HttpStatus.CREATED);
        }catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(error(e.getMessage()));
        }catch(InstrumentValidationException e){
        throw e;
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
    // @PreAuthorize("hasAuthority('VIEW_INSTRUMENT')")
    public ResponseEntity<?> getInstrumentById(@PathVariable String id) {
        try {
            InstrumentOutputDTO instrument = instrumentService.getInstrumentById(id);
            if (instrument == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error("Instrument not found"));
            }
            return ResponseEntity.ok(instrument);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(error(e.getMessage()));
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
    // @PreAuthorize("hasAuthority('VIEW_INSTRUMENT')")
    public ResponseEntity<?> getAllInstruments(
        @RequestParam(required = false) String searchTerm,
    @RequestParam(defaultValue = "0") int page,
    @RequestParam(defaultValue = "10") int size,
    @RequestParam(defaultValue = "createdAt") String sortBy,
    @RequestParam(defaultValue = "desc") String sortDirection
    ) {
try {
        Page<InstrumentOutputDTO> result = instrumentService.searchAndSortInstruments(
            searchTerm, sortBy, sortDirection, page, size
        );

        // --- Package the results with pagination metadata ---
        // Note: Using Map.of() provides the structured response needed for pagination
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
    } catch (IllegalArgumentException e) {
        // Assuming you have an ErrorResponse record/class defined
        return ResponseEntity.badRequest().body(error(e.getMessage())); 
    } catch (Exception e) {
        // Assuming you have an ErrorResponse record/class defined
        return ResponseEntity.internalServerError().body(error("Failed to search instruments: " + e.getMessage()));
    }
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
    // @PreAuthorize("hasAuthority('UPDATE_INSTRUMENT')")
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
            return ResponseEntity.badRequest().body(error(e.getMessage()));
        }catch(InstrumentValidationException e){
        throw e;
    }catch (Exception e) {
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
    // @PreAuthorize("hasAuthority('UPDATE_INSTRUMENT')")
    public ResponseEntity<?> changeMode(@PathVariable String id, @RequestBody ModeChangeRequest request) {
        try {
            InstrumentOutputDTO updated = instrumentService.changeInstrumentMode(id, request.mode, request.reason);
            if (updated == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error("Instrument not found"));
            }
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(error(e.getMessage()));
        } catch(InstrumentValidationException e){
         throw e;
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
    // @PreAuthorize("hasAuthority('DELETE_INSTRUMENT')")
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
