package com.labmanagement.patient.controller;

import com.labmanagement.patient.dto.PatientInputDTO;
import com.labmanagement.patient.dto.PatientOutputDTO;
import com.labmanagement.patient.dto.PatientUpdateDTO;
import com.labmanagement.patient.model.Patient;
import com.labmanagement.patient.service.PatientService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.dao.InvalidDataAccessApiUsageException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/patients")
@Tag(name = "Patients", description = "CRUD operations for patient records")
public class PatientController {

    @Autowired
    private PatientService patientService;

    @Operation(summary = "Create new patient", description = "Add a new patient record to the database.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Patient created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data")
    })
    @PostMapping
    public ResponseEntity<?> createPatient(@Valid @RequestBody PatientInputDTO dto) {
        try {
            Patient saved = patientService.createPatient(dto);
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                    "status", 201,
                    "message", "Patient created successfully",
                    "data", saved));
        } catch (DuplicateKeyException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(error("Failed to create patient: " + e.getMessage()));
        }
    }

    @Operation(summary = "Get all patients", description = "Fetch all patients from the database.")
    @GetMapping
    public ResponseEntity<?> getPatients() {
        try {
            List<PatientOutputDTO> patients = patientService.getAllPatients();
            return ResponseEntity.ok(patients);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(error("Failed to fetch patients: " + e.getMessage()));
        }
    }

    @Operation(summary = "Get patient by ID", description = "Retrieve a patient by their unique ID.")
    @GetMapping("/{id}")
    public ResponseEntity<?> getPatientById(@PathVariable String id) {
        try {
            String userId = "anonymous";
            PatientOutputDTO patient = patientService.getPatientById(id, userId);
            if (patient == null)
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error("Patient not found"));
            return ResponseEntity.ok(patient);
        } catch (IllegalArgumentException | InvalidDataAccessApiUsageException e) {
            return ResponseEntity.badRequest().body(error("Invalid patient ID"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(error(e.getMessage()));
        }
    }

    @Operation(summary = "Update patient", description = "Update an existing patient by ID.")
    @PutMapping("/{id}")
    public ResponseEntity<?> updatePatient(
            @PathVariable String id,
            @Valid @RequestBody PatientUpdateDTO dto) {

        try {
            Patient updated = patientService.updatePatient(id, dto);
            if (updated == null)
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(error("Patient not found"));

            return ResponseEntity.ok(Map.of(
                    "status", 200,
                    "message", "Patient updated successfully",
                    "data", updated));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(error("Failed to update patient: " + e.getMessage()));
        }
    }

    @Operation(summary = "Get next patient code")
    @GetMapping("/next-code")
    public ResponseEntity<?> getNextPatientCode() {
        try {
            String nextCode = patientService.generateNextPatientCode();
            return ResponseEntity.ok(Map.of("NextCode", nextCode));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Soft delete a patient by ID")
    public ResponseEntity<String> softDeletePatient(@PathVariable String id) {
        patientService.softDeletePatient(id, null);
        return ResponseEntity.ok("Patient soft deleted successfully");
    }

    @Operation(summary = "Get patient details by Patient Code", description = "Retrieves patient details using the human-readable code (e.g., PAT-0001).")
    @GetMapping("/code/{code}") 
    public ResponseEntity<PatientOutputDTO> getPatientByCode(@PathVariable String code) {
        try {
            PatientOutputDTO patient = patientService.getPatientByCode(code);
            return ResponseEntity.ok(patient);
        } catch (ResponseStatusException e) {
    
            return ResponseEntity.status(e.getStatusCode()).body(null);
        }
    }

    // ---- Helper response wrappers ----
    private static record ErrorResponse(String message) {
    }

    private static record SuccessResponse(String message) {
    }

    private ErrorResponse error(String msg) {
        return new ErrorResponse(msg);
    }

    private SuccessResponse success(String msg) {
        return new SuccessResponse(msg);
    }

    // ---- Validation and duplicate key error handling ----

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

            String message;
            if ("dateOfBirth".equals(fieldName)) {
                message = "Invalid date of birth, please use format yyyy-MM-dd";
            } else {
                message = String.format(
                        "Invalid date format for field '%s'. Expected format: yyyy-MM-dd", fieldName);
            }

            return ResponseEntity.badRequest().body(Map.of(
                    "status", 400,
                    "message", message));
        }

        return ResponseEntity.badRequest().body(Map.of(
                "status", 400,
                "message", "Invalid request body format: " + ex.getMessage()));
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
                "message", "Validation failed",
                "errors", fieldErrors));
    }

    @ExceptionHandler(DuplicateKeyException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ResponseEntity<?> handleDuplicateKey(DuplicateKeyException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of(
                "status", 409,
                "message", ex.getMessage()));
    }

    @ExceptionHandler(RuntimeException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ResponseEntity<?> handleRuntimeException(RuntimeException ex) {
        if (ex.getMessage() != null && ex.getMessage().contains("Patient not found")) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                    "status", 404,
                    "message", ex.getMessage()));
        }
        return ResponseEntity.internalServerError().body(Map.of(
                "status", 500,
                "message", "Unexpected error: " + ex.getMessage()));
    }

}
