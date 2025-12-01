package com.labmanagement.instrument.controller;

// import com.labmanagement.instrument.client.TestOrderFeignClient;
import com.labmanagement.instrument.client.WarehouseClient;
import com.labmanagement.instrument.dto.BloodAnalysisInputDTO;
import com.labmanagement.instrument.dto.BloodAnalysisOutputDTO;
import com.labmanagement.instrument.dto.RawResultRequest;
import com.labmanagement.instrument.service.BloodAnalysisService;
import com.labmanagement.instrument.service.Hl7BuilderService;

import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import java.util.Map;

@RestController
@RequestMapping("/blood-analyses")
@Validated
@Slf4j
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
@SecurityRequirement(name = "bearerAuth")
public class BloodAnalysisController {

    // private final Hl7BuilderService hl7BuilderService;
    // private final TestOrderFeignClient testOrderFeignClient;
    private final BloodAnalysisService bloodAnalysisService;

    public BloodAnalysisController(
            // Hl7BuilderService hl7BuilderService,
            // TestOrderFeignClient testOrderFeignClient,
            BloodAnalysisService bloodAnalysisService) {
        // this.hl7BuilderService = hl7BuilderService;
        // this.testOrderFeignClient = testOrderFeignClient;
        this.bloodAnalysisService = bloodAnalysisService;
    }

    @PostMapping
    @PreAuthorize("hasAuthority('CREATE_BLOOD_ANALYSIS')")
    public ResponseEntity<?> ingestBloodAnalysis(@Valid @RequestBody BloodAnalysisInputDTO input) {
        try {
            BloodAnalysisOutputDTO saved = bloodAnalysisService.recordBloodAnalysis(input);


            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (com.labmanagement.instrument.util.BloodAnalysisValidationException ve) {
            // Return validation errors to client (bad request)
            log.warn("Validation failed for blood analysis input: {}", ve.getErrors());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                    "status", 400,
                    "message", ve.getMessage(),
                    "errors", ve.getErrors()));
        } catch (IllegalArgumentException iae) {
            // e.g., invalid object id format
            log.warn("Invalid input: {}", iae.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                    "status", 400,
                    "message", iae.getMessage()));
        } catch (Exception e) {
            log.error("Failed to build HL7 or call test-order service", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "status", 500,
                    "message", "Failed to process blood analysis: " + e.getMessage()));
        }
    }
}
