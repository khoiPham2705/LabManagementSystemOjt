package com.labmanagement.testorder.controller;

import com.labmanagement.testorder.service.TestResultService;
import com.labmanagement.testorder.dto.TestResultInputDTO;
import com.labmanagement.testorder.dto.TestResultOutputDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/internal/test-results")
@Tag(name = "Test Results", description = "Internal endpoint for automated test result ingestion and processing.")
public class TestResultController {
    private final TestResultService testResultService;

    public TestResultController(TestResultService testResultService) {
        this.testResultService = testResultService;
    }

    @Operation(summary = "Process and save a new test result line123")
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
                "message", "Validation failed ",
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
