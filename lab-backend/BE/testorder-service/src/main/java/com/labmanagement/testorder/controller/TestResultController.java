package com.labmanagement.testorder.controller;

import com.labmanagement.testorder.service.TestResultService;
import com.labmanagement.testorder.dto.TestResultInputDTO;
import com.labmanagement.testorder.dto.TestResultOutputDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/internal/test-results")
@Tag(name = "Test Results", description = "Internal endpoint for automated test result ingestion and processing.")
public class TestResultController {
    private final TestResultService testResultService;

    public TestResultController(TestResultService testResultService) {
        this.testResultService = testResultService;
    }

    @Operation(summary = "Process and save a new test result line")
    @PostMapping
    public ResponseEntity<?> processResult(@Valid @RequestBody TestResultInputDTO dto) {
        try {

            String userId = "anonymous";

            TestResultOutputDTO savedDTO = testResultService.processAndSaveResult(dto, userId);

            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                    "status", 201,
                    "message", "Test result processed and saved successfully.",
                    "data", savedDTO));

        } catch (ResponseStatusException e) {

            return ResponseEntity.status(e.getStatusCode()).body(Map.of(
                    "status", e.getStatusCode().value(),
                    "message", e.getReason()));

        } catch (RuntimeException e) {

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "status", 500,
                    "message", "Internal processing error: " + e.getMessage()));
        }
    }
    
    
}
