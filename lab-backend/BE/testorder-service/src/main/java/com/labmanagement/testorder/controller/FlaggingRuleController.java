package com.labmanagement.testorder.controller;

import com.labmanagement.testorder.model.FlaggingRule;
import com.labmanagement.testorder.dto.FlaggingRuleDTO;
import com.labmanagement.testorder.service.FlaggingService;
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
@RequestMapping("/flagging-rules")
@Tag(name = "Flagging Rule Management API", description = "API for managing (CRUD) Test Result Flagging Rules")
public class FlaggingRuleController {

    private final FlaggingService flaggingService;

    public FlaggingRuleController(FlaggingService flaggingService) {
        this.flaggingService = flaggingService;
    }

    @Operation(summary = "Get all flagging rules", description = "Retrieves a list of all configured flagging rules.")
    @GetMapping
    public ResponseEntity<List<FlaggingRule>> getAllRules() {
        return ResponseEntity.ok(flaggingService.getAllRules());
    }

    @Operation(summary = "Create a new flagging rule", description = "Creates a new rule for a specific test type (e.g., WBC).")
    @PostMapping
    public ResponseEntity<?> createRule(@Valid @RequestBody FlaggingRuleDTO dto) {
        try {
            String userId = "anonymous"; 
            FlaggingRule newRule = flaggingService.createRule(dto, userId);
            return ResponseEntity.status(HttpStatus.CREATED).body(newRule);
        } catch (ResponseStatusException e) {
            return ResponseEntity.status(e.getStatusCode()).body(Map.of("message", e.getReason()));
        }
    }

    @Operation(summary = "Delete a flagging rule", description = "Deletes a flagging rule by its MongoDB ID.")
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteRule(@PathVariable String id) {
        try {
            String userId = "anonymous"; 
            flaggingService.deleteRule(id, userId);
            return ResponseEntity.ok(Map.of("message", "Rule deleted successfully."));
        } catch (ResponseStatusException e) {
            return ResponseEntity.status(e.getStatusCode()).body(Map.of("message", e.getReason()));
        }
    }
}
