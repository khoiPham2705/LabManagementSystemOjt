package com.labmanagement.patient.controller;

import com.labmanagement.patient.dto.PatientInputDTO;
import com.labmanagement.patient.dto.PatientOutputDTO;
import com.labmanagement.patient.dto.PatientUpdateDTO;
import com.labmanagement.patient.model.Patient;
import com.labmanagement.patient.service.PatientService;
import com.labmanagement.patient.util.GatewayUserUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/patients")
@Tag(name = "Patients", description = "CRUD operations for patient records")
@SecurityScheme(
    name = "bearerAuth",
    type = SecuritySchemeType.HTTP,
    scheme = "bearer",
    bearerFormat = "JWT"
)
@SecurityRequirement(name = "bearerAuth")
public class PatientController {

    @Autowired
    private PatientService patientService;

    @Operation(summary = "Create new patient", description = "Add a new patient record to the database.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Patient created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "409", description = "Email already exists")
    })
    @PostMapping
    @PreAuthorize("hasAuthority('CREATE_PATIENT')")
    public ResponseEntity<?> createPatient(@Valid @RequestBody PatientInputDTO dto) {
        try {
            
            PatientOutputDTO savedDTO = patientService.createPatient(dto);

            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                    "status", 201,
                    "message", "Patient created successfully",
                    "data", savedDTO));

        } catch (ResponseStatusException e) {
            return ResponseEntity.status(e.getStatusCode()).body(Map.of(
                    "status", e.getStatusCode().value(),
                    "message", e.getReason()));
        } catch (RuntimeException e) {

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "status", 500,
                    "message", "Failed to create test order: " + e.getMessage()));
        }
    }

    @Operation(summary = "Get all patients", description = "Fetch all patients from the database.")
    @GetMapping
    @PreAuthorize("hasAuthority('VIEW_PATIENT')")
    public ResponseEntity<?> getAllPatients() {
        try {
            List<PatientOutputDTO> patients = patientService.getAllPatients();
            return ResponseEntity.ok(patients);
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to fetch patients: " + e.getMessage()));
        }
    }

    @Operation(summary = "Get patient by ID", description = "Retrieve a patient by their unique ID.")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('VIEW_PATIENT')")
    public ResponseEntity<?> getPatientById(@PathVariable String id) {
        try {
            String userId = GatewayUserUtil.getCurrentUserId();
            PatientOutputDTO patient = patientService.getPatientById(id, userId);

            return ResponseEntity.ok(patient);

        } catch (ResponseStatusException e) {
            return ResponseEntity.status(e.getStatusCode()).body(Map.of("message", e.getReason()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("error", "Internal error: " + e.getMessage()));
        }
    }

    @Operation(summary = "Get patient details by Patient Code", description = "Retrieves patient details using the human-readable code (e.g., PAT-0001).")
    @GetMapping("/code/{code}")
    @PreAuthorize("hasAuthority('VIEW_PATIENT')")
    public ResponseEntity<PatientOutputDTO> getPatientByCode(@PathVariable String code) {
        try {
            PatientOutputDTO patient = patientService.getPatientByCode(code);
            return ResponseEntity.ok(patient);
        } catch (ResponseStatusException e) {

            return ResponseEntity.status(e.getStatusCode()).body(null);
        }
    }

    @Operation(summary = "Update patient", description = "Update an existing patient by ID.")
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('UPDATE_PATIENT')")
    public ResponseEntity<?> updatePatient(
            @PathVariable String id,
            @Valid @RequestBody PatientUpdateDTO dto) {

        try {

            Patient updatedPatientEntity = patientService.updatePatient(id, dto);

            PatientOutputDTO updatedDTO = convertPatientEntityToOutputDTO(updatedPatientEntity); // Sử dụng hàm chuyển
                                                                                                 // đổi

            return ResponseEntity.ok(Map.of(
                    "status", 200,
                    "message", "Patient updated successfully",
                    "data", updatedDTO));

        } catch (ResponseStatusException e) {
            return ResponseEntity.status(e.getStatusCode()).body(Map.of(
                    "status", e.getStatusCode().value(),
                    "message", e.getReason()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of(
                    "status", 500,
                    "message", "Internal error: " + e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Soft delete a patient by ID")
    @PreAuthorize("hasAuthority('DELETE_PATIENT')")
    public ResponseEntity<Map<String, Object>> softDeletePatient(@PathVariable String id) {
        try {

            patientService.softDeletePatient(id, null);

            return ResponseEntity.ok(Map.of("status", 200, "message", "Patient soft deleted successfully"));

        } catch (ResponseStatusException e) {

            return ResponseEntity.status(e.getStatusCode()).body(Map.of(
                    "status", e.getStatusCode().value(),
                    "message", e.getReason()));
        } catch (Exception e) {

            return ResponseEntity.internalServerError().body(Map.of(
                    "status", 500,
                    "message", "Internal error: " + e.getMessage()));
        }
    }

    private PatientOutputDTO convertPatientEntityToOutputDTO(Patient patient) {

        return patientService.getPatientById(patient.getId(), "system");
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