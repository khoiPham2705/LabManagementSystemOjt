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
            MedicalRecordOutputDTO savedDTO = recordService.createRecord(dto, userId);

            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                    "status", 201,
                    "message", "New test order created successfully",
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
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to fetch medical records: " + e.getMessage()));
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
        } catch (ResponseStatusException e) {
            return ResponseEntity.status(e.getStatusCode()).body(Map.of("message", e.getReason()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("error", "Internal error: " + e.getMessage()));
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
            return ResponseEntity.status(e.getStatusCode()).body(Map.of(
                    "status", e.getStatusCode().value(),
                    "message", e.getReason()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of(
                    "status", 500,
                    "message", "Internal error: " + e.getMessage()));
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

            return ResponseEntity.status(e.getStatusCode()).body(Map.of(
                    "status", e.getStatusCode().value(),
                    "message", e.getReason()));
        } catch (Exception e) {

            return ResponseEntity.internalServerError().body(Map.of(
                    "status", 500,
                    "message", "Internal error: " + e.getMessage()));
        }
    }

    @Operation(summary = "Get Medical Record's details by Medical Record Code")
    @GetMapping("/code/{code}")
    public ResponseEntity<MedicalRecordOutputDTO> getMedicalRecordDetailsByCode(@PathVariable String code) {
        MedicalRecordOutputDTO dto = recordService.getMedicalRecordByCode(code);
        return ResponseEntity.ok(dto);
    }

}
