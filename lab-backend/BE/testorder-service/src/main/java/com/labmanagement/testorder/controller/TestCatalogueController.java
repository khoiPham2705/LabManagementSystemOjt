package com.labmanagement.testorder.controller;

import com.labmanagement.testorder.model.TestCatalogue;
import com.labmanagement.testorder.dto.TestCatalogueDTO;
import com.labmanagement.testorder.service.TestCatalogueService;
import com.labmanagement.testorder.service.AuditService; // 💡 Cần import AuditService
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/test-catalogue") 
@Tag(name = "Test Catalogue Management API", description = "API for managing (CRUD) the available Test Types")
public class TestCatalogueController {

    private final TestCatalogueService catalogueService;
    private final AuditService auditService; 

    
    public TestCatalogueController(TestCatalogueService catalogueService, AuditService auditService) {
        this.catalogueService = catalogueService;
        this.auditService = auditService;
    }

    
    @Operation(summary = "Get all active test types", description = "Retrieves a list of all currently active test types in the catalogue.")
    @GetMapping
    public ResponseEntity<List<TestCatalogue>> getAllActiveTests() {
        return ResponseEntity.ok(catalogueService.getAllActiveTests());
    }

 
    @Operation(summary = "Create a new test type", description = "Creates a new test type entry in the catalogue.")
    @PostMapping
    public ResponseEntity<?> createTest(@Valid @RequestBody TestCatalogueDTO dto) {
        try {
            String userId = "admin_user"; 
            TestCatalogue newTest = catalogueService.createTest(dto, userId);
            return ResponseEntity.status(HttpStatus.CREATED).body(newTest);
        } catch (ResponseStatusException e) {
            return ResponseEntity.status(e.getStatusCode()).body(Map.of("message", e.getReason()));
        }
    }

   
    @Operation(summary = "Delete a test type", description = "Deletes a test type entry by its MongoDB ID.")
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTest(@PathVariable String id) {
        try {
            String userId = "admin_user"; 
            catalogueService.deleteTest(id, userId);
            return ResponseEntity.ok(Map.of("message", "Test type deleted successfully."));
        } catch (ResponseStatusException e) {
            return ResponseEntity.status(e.getStatusCode()).body(Map.of("message", e.getReason()));
        }
    }
    
  
}