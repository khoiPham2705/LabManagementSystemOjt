package com.labmanagement.warehouse.controller;

import com.labmanagement.warehouse.dto.ConfigInputDTO;
import com.labmanagement.warehouse.dto.ConfigOutputDTO;
import com.labmanagement.warehouse.dto.ConfigUpdateInputDTO;
import com.labmanagement.warehouse.service.ConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import jakarta.validation.Valid;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/configs")
@Tag(name = "Configs", description = "CRUD operations for system configuration settings")
public class ConfigController {

     @Autowired
     private ConfigService configService;

    private record ErrorResponse(String message) {}
    private record SuccessResponse(String message) {}

    private ErrorResponse error(String msg) {
        return new ErrorResponse(msg);
    }
    private static record StructuredErrorResponse(String message, Map<String, String> errors) {} 

    private SuccessResponse success(String msg) {
        return new SuccessResponse(msg);
    }

    public static class IdRequest {
        @ArraySchema(schema = @Schema(implementation = String.class),
                arraySchema = @Schema(description = "List of configuration IDs to retrieve", example = "[\"651234abcd1234abcd5678ef\", \"651234abcd1234abcd5678fg\"]"))
        private List<String> ids;

        public List<String> getIds() { return ids; }
        public void setIds(List<String> ids) { this.ids = ids; }
    }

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


    // CREATE
    @Operation(summary = "Create a new configuration", description = "Add a new configuration record to the database.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Configuration created successfully",
                    content = @Content(schema = @Schema(implementation = ConfigOutputDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "409", description = "Duplicate field")
    })
    @PostMapping
    public ResponseEntity<?> createConfig(@Valid @RequestBody ConfigInputDTO input) {
        try {
            ConfigOutputDTO output = configService.createConfig(input);
            return ResponseEntity.status(HttpStatus.CREATED).body(output);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(error(e.getMessage()));
        }catch (IllegalStateException e){
    Map<String, String> errors = new HashMap<>();
        // Map the conflict back to the specific field for structured error reporting
     errors.put("name", e.getMessage()); 
    return ResponseEntity.status(HttpStatus.CONFLICT).body(new StructuredErrorResponse("Conflict error", errors));
    }catch (Exception e) {
     return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
    .body(error("Failed to retrieve configuration: " + e.getMessage()));
    }
    }
    // READ ALL
    @Operation(summary = "Get all configurations", description = "Retrieve all configuration records from the database.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "List of configurations",
                    content = @Content(schema = @Schema(implementation = ConfigOutputDTO.class)))
    })
    @GetMapping
    public ResponseEntity<List<ConfigOutputDTO>> getAllConfigs() {
        List<ConfigOutputDTO> configs = configService.getAllConfigs();
        return ResponseEntity.ok(configs);
    }

    // READ BY ID
    @Operation(summary = "Get configuration by ID", description = "Retrieve a configuration by its unique ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Configuration found"),
            @ApiResponse(responseCode = "400", description = "Invalid ID format"),
            @ApiResponse(responseCode = "404", description = "Configuration not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<?> getConfigById(@PathVariable String id) {
        try {
            ConfigOutputDTO config = configService.getConfigById(id);
            if (config == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error("Configuration not found"));
            }
            return ResponseEntity.ok(config);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(error("Invalid configuration ID format"));
        }
    }

    // READ BY CODE
    @Operation(summary = "Get configuration by Code", description = "Retrieve a configuration by its auto-generated code (e.g., CON-0001).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Configuration found",
                    content = @Content(schema = @Schema(implementation = ConfigOutputDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid code format or empty code"),
            @ApiResponse(responseCode = "404", description = "Configuration not found")
    })
    @GetMapping("/code/{configCode}")
    public ResponseEntity<?> getConfigByCode(@PathVariable String configCode) {
        try {
            ConfigOutputDTO config = configService.getConfigByCode(configCode);
            if (config == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(error("Configuration not found for code: " + configCode));
            }
            return ResponseEntity.ok(config);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(error("Failed to retrieve configuration: " + e.getMessage()));
        }
    }

    // UPDATE
    @Operation(summary = "Update configuration", description = "Update an existing configuration by its ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Configuration updated successfully",
                    content = @Content(schema = @Schema(implementation = ConfigOutputDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input data, ID format, or duplicate name"),
            @ApiResponse(responseCode = "404", description = "Configuration not found"),
            @ApiResponse(responseCode = "409", description = "Duplicate field")
    })
    @PatchMapping("/{id}")
    public ResponseEntity<?> updateConfig(@PathVariable String id, @RequestBody ConfigUpdateInputDTO input) {
        try {
            ConfigOutputDTO updated = configService.updateConfig(id, input);
            if (updated == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error("Configuration not found"));
            }
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(error("Invalid instrument ID or data: " + e.getMessage()));
        } catch (IllegalStateException e) { // Catches the 'Configuration with this name already exists' exception thrown by the Service
                Map<String, String> errors = new HashMap<>();
                 errors.put("name", e.getMessage()); 
                return ResponseEntity.status(HttpStatus.CONFLICT).body(new StructuredErrorResponse("Conflict error", errors)); 
            }catch (Exception e) {
     return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
    .body(error("Failed to retrieve configuration: " + e.getMessage()));
    }
    }

    // DELETE
    @Operation(summary = "Delete configuration", description = "Soft-delete a configuration record using its ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Configuration deleted successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid ID format"),
            @ApiResponse(responseCode = "404", description = "Configuration not found")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteConfig(@PathVariable String id) {
        try {
            boolean deleted = configService.deleteConfig(id);
            if (!deleted) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error("Configuration not found"));
            }
            return ResponseEntity.ok(success("Configuration deleted successfully"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(error("Failed to delete configuration: " + e.getMessage()));
        }
    }

    // BATCH
    @Operation(summary = "Get multiple configurations by IDs", description = "Retrieve multiple configuration records by providing an array of IDs.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "List of configurations",
                    content = @Content(schema = @Schema(implementation = ConfigOutputDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request format")
    })
    @PostMapping("/batch")
    public ResponseEntity<?> getConfigsByIds(@RequestBody IdRequest request) {
        try {
            if (request == null || request.getIds() == null) {
                return ResponseEntity.badRequest().body(error("ID list is required"));
            }
            List<ConfigOutputDTO> configs = configService.getConfigsByIds(request.getIds());
            return ResponseEntity.ok(configs);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(error("Failed to retrieve configurations: " + e.getMessage()));
        }
    }



}
