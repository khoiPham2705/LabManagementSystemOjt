package com.labmanagement.warehouse.controller;

import com.labmanagement.warehouse.model.Config;
import com.labmanagement.warehouse.service.ConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.InvalidDataAccessApiUsageException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/configs")
@Tag(name = "Configs", description = "CRUD operations for system configuration settings")
public class ConfigController {

    @Autowired
    private ConfigService configService;

    // Create a new config
    @Operation(summary = "Create new configuration", description = "Add a new configuration record to the database.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Configuration created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input data")
    })
    @PostMapping
    public ResponseEntity<?> createConfig(@RequestBody Config config) {
        try {
            Config saved = configService.createConfig(config);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(error("Failed to create configuration: " + e.getMessage()));
        }
    }

    // Get all configs
    @Operation(summary = "Get all configurations", description = "Fetch all configuration records from the database.")
    @GetMapping
    public ResponseEntity<?> getAllConfigs() {
        try {
            List<Config> configs = configService.getAllConfigs();
            return ResponseEntity.ok(configs);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(error("Failed to fetch configurations: " + e.getMessage()));
        }
    }

    // Get config by ID
    @Operation(summary = "Get configuration by ID", description = "Retrieve a configuration by its unique ID.")
    @GetMapping("/{id}")
    public ResponseEntity<?> getConfigById(@PathVariable String id) {
        try {
            Config config = configService.getConfigById(id);
            if (config == null)
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error("Configuration not found"));
            return ResponseEntity.ok(config);
        } catch (IllegalArgumentException | InvalidDataAccessApiUsageException e) {
            return ResponseEntity.badRequest().body(error("Invalid configuration ID"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(error(e.getMessage()));
        }
    }

    // Update config
    @Operation(summary = "Update configuration", description = "Update an existing configuration by its ID.")
    @PutMapping("/{id}")
    public ResponseEntity<?> updateConfig(@PathVariable String id, @RequestBody Config updatedConfig) {
        try {
            Config updated = configService.updateConfig(id, updatedConfig);
            if (updated == null)
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error("Configuration not found"));
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(error("Failed to update configuration: " + e.getMessage()));
        }
    }

    // Delete config
    @Operation(summary = "Delete configuration", description = "Delete a configuration record using its ID.")
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteConfig(@PathVariable String id) {
        try {
            boolean deleted = configService.deleteConfig(id);
            if (!deleted)
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error("Configuration not found"));
            return ResponseEntity.ok(success("Configuration deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(error("Failed to delete configuration: " + e.getMessage()));
        }
    }

    // Get multiple configs by IDs
    @Operation(summary = "Get multiple configurations by IDs", description = "Retrieve multiple configuration records by providing an array of IDs.")
    @PostMapping("/batch")
    public ResponseEntity<?> getConfigsByIds(@RequestBody IdRequest request) {
        try {
            List<String> ids = request.getIds();
            if (ids == null || ids.isEmpty()) {
                return ResponseEntity.badRequest().body(error("Ids array is required"));
            }
            List<Config> configs = configService.getConfigsByIds(ids);
            return ResponseEntity.ok(configs);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(error("Invalid configuration IDs"));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(error(e.getMessage()));
        }
    }

    // Helper record classes for consistent response formatting
    private static record ErrorResponse(String message) {}
    private static record SuccessResponse(String message) {}

    private ErrorResponse error(String msg) {
        return new ErrorResponse(msg);
    }

    private SuccessResponse success(String msg) {
        return new SuccessResponse(msg);
    }

    // Inner class for batch request handling
    public static class IdRequest {
        private List<String> ids;

        public List<String> getIds() {
            return ids;
        }

        public void setIds(List<String> ids) {
            this.ids = ids;
        }
    }
}
