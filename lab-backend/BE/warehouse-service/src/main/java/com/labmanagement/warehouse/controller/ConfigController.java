package com.labmanagement.warehouse.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.labmanagement.warehouse.dto.ConfigInputDTO;
import com.labmanagement.warehouse.dto.ConfigOutputDTO;
import com.labmanagement.warehouse.dto.ConfigUpdateInputDTO;
import com.labmanagement.warehouse.service.ConfigService;
import com.labmanagement.warehouse.util.ConfigValidationException;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.tags.Tag;


@RestController
@RequestMapping("/configs")
@Tag(name = "Configs", description = "CRUD operations for system configuration settings")
@SecurityScheme(
    name = "bearerAuth",
    type = SecuritySchemeType.HTTP,
    scheme = "bearer",
    bearerFormat = "JWT"
)
@SecurityRequirement(name = "bearerAuth")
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
    @ExceptionHandler(ConfigValidationException.class)
    public StructuredErrorResponse handleValidationExceptions(ConfigValidationException ex) {
   
    return new StructuredErrorResponse(ex.getMessage(), ex.getErrors());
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

    // CREATE
    @Operation(summary = "Create a new configuration", description = "Add a new configuration record to the database.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Configuration created successfully",
                    content = @Content(schema = @Schema(implementation = ConfigOutputDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "409", description = "Duplicate field")
    })
    @PostMapping
    @PreAuthorize("hasAuthority('CREATE_CONFIG')")
    public ResponseEntity<?> createConfig(@RequestBody ConfigInputDTO input) {
        try {
            ConfigOutputDTO output = configService.createConfig(input);
            return ResponseEntity.status(HttpStatus.CREATED).body(output);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(error(e.getMessage()));
        }catch(ConfigValidationException e){
        throw e;
    }
    catch (Exception e) {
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
    @PreAuthorize("hasAuthority('VIEW_CONFIG')")
    public ResponseEntity<?> getAllReagents(
        @RequestParam(required = false) String searchTerm,
            @RequestParam(defaultValue = "0") int page,
    @RequestParam(defaultValue = "10") int size,
    @RequestParam(defaultValue = "createdAt") String sortBy,
    @RequestParam(defaultValue = "desc") String sortDirection
    ) {
    Page<ConfigOutputDTO> result = configService.searchAndSortConfigs(searchTerm, sortBy, sortDirection, page, size);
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
    }

    // READ BY ID
    @Operation(summary = "Get configuration by ID", description = "Retrieve a configuration by its unique ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Configuration found"),
            @ApiResponse(responseCode = "400", description = "Invalid ID format"),
            @ApiResponse(responseCode = "404", description = "Configuration not found")
    })
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('VIEW_CONFIG')")
    public ResponseEntity<?> getConfigById(@PathVariable String id) {
        try {
            ConfigOutputDTO config = configService.getConfigById(id);
            if (config == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error("Configuration not found"));
            }
            return ResponseEntity.ok(config);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(error(e.getMessage()));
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
    @PreAuthorize("hasAuthority('VIEW_CONFIG')")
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
    @PreAuthorize("hasAuthority('UPDATE_CONFIG')")
    public ResponseEntity<?> updateConfig(@PathVariable String id, @RequestBody ConfigUpdateInputDTO input) {
        try {
            ConfigOutputDTO updated = configService.updateConfig(id, input);
            if (updated == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error("Configuration not found"));
            }
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(error(e.getMessage()));
        }catch(ConfigValidationException e){
              throw e;
            }
            catch (Exception e) {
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
    @PreAuthorize("hasAuthority('DELETE_CONFIG')")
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
    @PreAuthorize("hasAuthority('VIEW_CONFIG')")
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
