package com.labmanagement.patient.controller;

import com.labmanagement.patient.model.Patient;
import com.labmanagement.patient.service.PatientService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.dao.InvalidDataAccessApiUsageException;

import java.util.List;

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
    public ResponseEntity<?> createPatient(@RequestBody Patient patient) {
        try {
            Patient saved = patientService.createPatient(patient);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(error("Failed to create patient: " + e.getMessage()));
        }
    }

    @Operation(summary = "Get all patients", description = "Fetch all patients from the database.")
    @GetMapping
    public ResponseEntity<?> getPatients() {
        try {
            List<Patient> patients = patientService.getAllPatients();
            return ResponseEntity.ok(patients);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(error("Failed to fetch patients: " + e.getMessage()));
        }
    }

    @Operation(summary = "Get patient by ID", description = "Retrieve a patient by their unique ID.")
    @GetMapping("/{id}")
    public ResponseEntity<?> getPatientById(@PathVariable String id) {
        try {
            Patient patient = patientService.getPatientById(id);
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
    public ResponseEntity<?> updatePatient(@PathVariable String id, @RequestBody Patient updatedPatient) {
        try {
            Patient updated = patientService.updatePatient(id, updatedPatient);
            if (updated == null)
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error("Patient not found"));
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(error("Failed to update patient: " + e.getMessage()));
        }
    }

    @Operation(summary = "Delete patient", description = "Delete a patient from the database using their ID.")
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletePatient(@PathVariable String id) {
        try {
            boolean deleted = patientService.deletePatient(id);
            if (!deleted)
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error("Patient not found"));
            return ResponseEntity.ok(success("Patient deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(error("Failed to delete patient: " + e.getMessage()));
        }
    }


    // ---- Helper classes ----
    private static record ErrorResponse(String message) {}
    private static record SuccessResponse(String message) {}

    private ErrorResponse error(String msg) {
        return new ErrorResponse(msg);
    }

    private SuccessResponse success(String msg) {
        return new SuccessResponse(msg);
    }

   
}
