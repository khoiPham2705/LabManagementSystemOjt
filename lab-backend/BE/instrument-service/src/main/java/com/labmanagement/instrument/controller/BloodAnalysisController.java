package com.labmanagement.instrument.controller;

import com.labmanagement.instrument.client.TestOrderFeignClient;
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
@SecurityScheme(
    name = "bearerAuth",
    type = SecuritySchemeType.HTTP,
    scheme = "bearer",
    bearerFormat = "JWT"
)
@SecurityRequirement(name = "bearerAuth")
public class BloodAnalysisController {

    private final Hl7BuilderService hl7BuilderService;
    private final TestOrderFeignClient testOrderFeignClient;
    private final BloodAnalysisService bloodAnalysisService;

    public BloodAnalysisController(Hl7BuilderService hl7BuilderService,
                                   TestOrderFeignClient testOrderFeignClient,
                                   BloodAnalysisService bloodAnalysisService) {
        this.hl7BuilderService = hl7BuilderService;
        this.testOrderFeignClient = testOrderFeignClient;
        this.bloodAnalysisService = bloodAnalysisService;
    }

    @PostMapping
    @PreAuthorize("hasAuthority('CREATE_BLOOD-ANALYSIS')")
    public ResponseEntity<?> ingestBloodAnalysis(@Valid @RequestBody BloodAnalysisInputDTO input) {
        try {
            // Use provided orderId as orderCode (no test-order lookup here)
            String orderCode = input.getOrderId();

            // First: validate and persist the blood analysis; this will fetch the canonical orderCode
            BloodAnalysisOutputDTO saved = bloodAnalysisService.recordBloodAnalysis(input);

            // Use saved DTO values for HL7 building (ensures correct orderCode and enriched names)
            String instrumentUsed = saved.getInstrumentUsed();
            String instrumentId = saved.getInstrumentId();
            String unitOfMeasure = saved.getUnitOfMeasure();
            Double qty = saved.getQuantityUsed();

            // If reagents exist, include first reagent name, ID, and lotNumberId
            String reagentName = null;
            String reagentId = null;
            String reagentLotNumberId = null;
            if (saved.getReagentsUsed() != null && !saved.getReagentsUsed().isEmpty()) {
                reagentName = saved.getReagentsUsed().get(0).getName();
                reagentId = saved.getReagentsUsed().get(0).getId();
                reagentLotNumberId = saved.getReagentsUsed().get(0).getLotNumberId();
            }

            String hl7 = hl7BuilderService.buildOruFromBloodAnalysis(
                    saved.getOrderCode(),
                    saved.getTestType(),
                    saved.getValue(),
                    instrumentId,
                    instrumentUsed != null ? instrumentUsed : saved.getInstrumentId(),
                    reagentName,
                    reagentId,
                    reagentLotNumberId,
                    qty,
                    unitOfMeasure
            );

            RawResultRequest req = new RawResultRequest(hl7);
            Map<String, Object> resp = testOrderFeignClient.ingestRawResult(req);

            return ResponseEntity.status(HttpStatus.ACCEPTED).body(resp);
        } catch (com.labmanagement.instrument.util.BloodAnalysisValidationException ve) {
            // Return validation errors to client (bad request)
            log.warn("Validation failed for blood analysis input: {}", ve.getErrors());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                "status", 400,
                "message", ve.getMessage(),
                "errors", ve.getErrors()
            ));
        } catch (IllegalArgumentException iae) {
            // e.g., invalid object id format
            log.warn("Invalid input: {}", iae.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                "status", 400,
                "message", iae.getMessage()
            ));
        } catch (Exception e) {
            log.error("Failed to build HL7 or call test-order service", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                "status", 500,
                "message", "Failed to process blood analysis: " + e.getMessage()
            ));
        }
    }
}

