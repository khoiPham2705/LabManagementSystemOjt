package com.labmanagement.patient.controller;

import com.labmanagement.patient.dto.MedicalRecordDetailDTO;
import com.labmanagement.patient.dto.MedicalRecordInputDTO;
import com.labmanagement.patient.dto.MedicalRecordOutputDTO;
import com.labmanagement.patient.dto.MedicalRecordUpdateDTO;
import com.labmanagement.patient.model.MedicalRecord;
import com.labmanagement.patient.service.MedicalRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/medical-records")
@Tag(name = "Medical Record API", description = "Manage medical records of patients")
public class MedicalRecordController {

    @Autowired
    private MedicalRecordService recordService;

    // CREATE
    @Operation(summary = "Create a new medical record")
    @PostMapping
    public ResponseEntity<?> createRecord(
            @Valid @RequestBody MedicalRecordInputDTO dto) {

        try {
            String userId = "anonymous";
            MedicalRecord saved = recordService.createRecord(dto, userId);

            return ResponseEntity.ok(Map.of(
                    "message", "Medical record created successfully",
                    "recordId", saved.getId(),
                    "medicalRecordCode", saved.getMedicalRecordCode(),
                    "patientCode", saved.getPatientCode(),
                    "diagnosis", saved.getDiagnosis(),
                    "visitDate", saved.getVisitDate(),
                    "createdAt", saved.getCreatedAt()));
        } catch (ResponseStatusException e) {
            return handleServiceValidationErrors(e);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("error", e.getMessage()));
        }
    }

    // GET ALL (filter + sort + search)
    @Operation(summary = "Get all medical records with search, filter, sort, and pagination")
    @GetMapping
    public ResponseEntity<?> getAllRecords(
            @RequestParam(required = false) @Schema(description = "Keyword to search (matches diagnosis or clinicalNotes)") String search,

            @RequestParam(required = false, defaultValue = "visitDate") @Schema(description = "Field to sort by", allowableValues = {
                    "visitDate", "diagnosis", "patientCode", "createdAt" }) String sortBy,

            @RequestParam(required = false, defaultValue = "desc") @Schema(description = "Sort order direction", allowableValues = {
                    "asc", "desc" }) String sortOrder,

            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) @Schema(description = "Filter: start date (yyyy-MM-dd)") Date startDate,

            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) @Schema(description = "Filter: end date (yyyy-MM-dd)") Date endDate,

            @RequestParam(defaultValue = "1") @Schema(description = "Page number (starts from 1)") int page,

            @RequestParam(defaultValue = "10") @Schema(description = "Number of records per page") int limit) {
        try {
            String userId = "anonymous";
            Page<MedicalRecordOutputDTO> records = recordService.getAllRecords(
                    search, sortBy, sortOrder, startDate, endDate, page, limit, userId);

            Map<String, Object> response = new HashMap<>();
            response.put("page", page);
            response.put("limit", limit);
            response.put("total", records.getTotalElements());
            response.put("records", records.getContent());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("error", e.getMessage()));
        }
    }

    // GET BY ID
    @Operation(summary = "Get detailed medical record by ID")
    @GetMapping("/{id}/detail")
    public ResponseEntity<?> getDetailedRecord(@PathVariable String id) {
        try {
            String userId = "anonymous";
            MedicalRecordDetailDTO detail = recordService.getDetailedRecord(id, userId);
            return ResponseEntity.ok(detail);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(404).body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("error", e.getMessage()));
        }
    }

    // UPDATE
    @Operation(summary = "Update medical record")
    @PutMapping("/{id}")
    public ResponseEntity<?> updateRecord(
            @PathVariable String id,
            @Valid @RequestBody MedicalRecordUpdateDTO dto) {

        try {
            String userId = "anonymous";
            MedicalRecord updated = recordService.updateRecord(id, dto, userId);

            return ResponseEntity.ok(Map.of(
                    "message", "Medical record updated successfully",
                    "updatedAt", updated.getUpdatedAt(),
                    "updatedBy", updated.getUpdatedBy(),
                    "record", updated));
        } catch (ResponseStatusException e) {
            return handleServiceValidationErrors(e);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("error", e.getMessage()));
        }
    }

    // SOFT DELETE
    @Operation(summary = "Soft delete a medical record")
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteRecord(@PathVariable String id) {
        try {
            String userId = "anonymous";
            recordService.deleteRecord(id, userId);

            Map<String, Object> response = Map.of(
                    "message", "Medical record soft-deleted successfully",
                    "deletedAt", new Date(),
                    "deletedBy", userId);

            return ResponseEntity.ok(response);

        } catch (ResponseStatusException e) {
            return handleServiceValidationErrors(e);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to delete medical record: " + e.getMessage()));
        }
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

    private ResponseEntity<Map<String, Object>> handleServiceValidationErrors(ResponseStatusException ex) {
        HttpStatus status = (HttpStatus) ex.getStatusCode();
        String reason = ex.getReason();

        if (reason != null && reason.startsWith("{") && reason.endsWith("}")) {
            try {

                Map<String, String> errors = Arrays.stream(reason.substring(1, reason.length() - 1).split(", "))
                        .collect(Collectors.toMap(
                                s -> s.substring(0, s.indexOf('=')),
                                s -> s.substring(s.indexOf('=') + 1),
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
}
