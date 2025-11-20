package com.labmanagement.testorder.controller;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;

import com.labmanagement.testorder.util.GatewayUserUtil;

import com.labmanagement.testorder.service.TestResultService;
import com.labmanagement.testorder.dto.RawResultInputDTO;
import com.labmanagement.testorder.dto.TestOrderOutputDTO;
import com.labmanagement.testorder.dto.TestResultOutputDTO;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;


import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


@SecurityScheme(
    name = "bearerAuth",
    type = SecuritySchemeType.HTTP,
    scheme = "bearer",
    bearerFormat = "JWT"
)
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/test-results") 
@Tag(name = "Test Results", description = "Internal endpoint for automated test result ingestion and processing.")
public class TestResultController {
    
    private final TestResultService testResultService;

    public TestResultController(TestResultService testResultService) {
        this.testResultService = testResultService;
    }

    
    @Operation(summary = "Ingest Raw HL7 Data ", 
               description = "Receives raw HL7 data, saves it to the recovery queue (M2), and triggers processing.")
    @PostMapping("/ingest")
    public ResponseEntity<?> ingestRawResult(@Valid @RequestBody RawResultInputDTO dto) {
        try {

            testResultService.saveRawResultToQueueAndProcess(dto, "anonymous");


            return ResponseEntity.status(HttpStatus.ACCEPTED).body(Map.of(
                    "status", 202,
                    "message", "Raw result accepted and queued for processing."));

        } catch (ResponseStatusException e) {
            return handleServiceValidationErrors(e); 
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "status", 500,
                    "message", "Internal processing error: " + e.getMessage()));
        }
    }

    @Operation(summary = "Get a batch of Test Results by their IDs",
               description = "Used by MedicalRecordService to fetch details for display.")
    @GetMapping("/batch")
    public ResponseEntity<List<TestResultOutputDTO>> getTestResultsByIds(
            @Parameter(description = "Comma-separated list of TestResult MongoDB IDs") 
            @RequestParam List<String> ids) {
        
      
        List<TestResultOutputDTO> results = testResultService.getResultsByIds(ids);
        return ResponseEntity.ok(results);
    }

    @Operation(summary = "View detailed  test result by ID ")
    @GetMapping("/{id}")
    public ResponseEntity<?> getDetailedOrder(@PathVariable String id) {
        try {
            String userId = GatewayUserUtil.getCurrentUserId();
            TestResultOutputDTO detail = testResultService.getTestResultById(id, userId);
            return ResponseEntity.ok(Map.of("data", detail));
        } catch (ResponseStatusException e) {
            return ResponseEntity.status(e.getStatusCode()).body(Map.of("message", e.getReason()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("error", "Internal error: " + e.getMessage()));
        }
    }

    // =========================================================
    // VALIDATION AND ERROR HANDLING METHODS 
    // =========================================================

   
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> handleServiceValidationErrors(ResponseStatusException ex) {
        HttpStatus status = (HttpStatus) ex.getStatusCode();
        String reason = ex.getReason();


        if (reason != null && reason.startsWith("{") && reason.endsWith("}")) {
            try {
                Map<String, String> errors = Arrays.stream(reason.substring(1, reason.length() - 1).split(", "))
                        .map(s -> s.split("=", 2)) 
                        .collect(Collectors.toMap(
                                a -> a[0].trim(),
                                a -> a.length > 1 ? a[1].trim() : "",
                                (a, b) -> a));

                return ResponseEntity.status(status).body(Map.of(
                        "status", status.value(),
                        "message", "Validation failed (Service Layer)",
                        "errors", errors)); 
            } catch (Exception parseException) {
                return ResponseEntity.status(status).body(Map.of(
                        "status", status.value(),
                        "message", reason));
            }
        }


        return ResponseEntity.status(status).body(Map.of(
                "status", status.value(),
                "message", reason != null ? reason : status.getReasonPhrase()));
    }

   
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<?> handleValidationErrors(MethodArgumentNotValidException ex) {
        Map<String, String> fieldErrors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .collect(Collectors.toMap(
                        err -> err.getField(),
                        err -> err.getDefaultMessage(),
                        (a, b) -> a));

        return ResponseEntity.badRequest().body(Map.of(
                "status", 400,
                "message", "Validation failed (DTO)",
                "errors", fieldErrors));
    }
    
    
    @ExceptionHandler(org.springframework.http.converter.HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<?> handleHttpMessageNotReadable(
            org.springframework.http.converter.HttpMessageNotReadableException ex) {

        Throwable cause = ex.getCause();
    
        if (cause instanceof com.fasterxml.jackson.databind.exc.InvalidFormatException invalidFormatEx) {
            
            String fieldName = "unknown";
            if (invalidFormatEx.getPath() != null && !invalidFormatEx.getPath().isEmpty()) {
                fieldName = invalidFormatEx.getPath().get(0).getFieldName();
            }
            
            String message = String.format("Invalid format for field '%s'. Expected format: yyyy-MM-dd", fieldName);

            return ResponseEntity.badRequest().body(Map.of(
                    "status", 400,
                    "message", message));
        }

        return ResponseEntity.badRequest().body(Map.of(
                "status", 400,
                "message", "Invalid request body format or missing required fields."));
    }

    
}

