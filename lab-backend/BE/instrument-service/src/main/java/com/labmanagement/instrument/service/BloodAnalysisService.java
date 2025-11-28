package com.labmanagement.instrument.service;

import com.labmanagement.instrument.client.TestOrderClient;
import com.labmanagement.instrument.client.WarehouseClient;
import com.labmanagement.instrument.dto.*;
import com.labmanagement.instrument.interfaces.BloodAnalysisInterface;
import com.labmanagement.instrument.model.BloodAnalysis;
import com.labmanagement.instrument.repository.BloodAnalysisRepository;
import com.labmanagement.instrument.util.BloodAnalysisValidationException;
import com.labmanagement.instrument.util.ErrorHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.beans.factory.annotation.Value;

import java.util.stream.Collectors;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Service implementation for recording and processing blood analysis results.
 */
@Service
@Slf4j
public class BloodAnalysisService implements BloodAnalysisInterface {

    @Autowired
    private BloodAnalysisRepository bloodAnalysisRepository;

    @Autowired
    private TestOrderClient testOrderClient;

    @Autowired
    private WarehouseClient warehouseClient;

    @Autowired
    private ReagentService reagentService;

    @Autowired
    private Hl7BuilderService hl7BuilderService;

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate; 

    @Value("${kafka.topic.raw-result:RAW_RESULT_TOPIC}") 
    private String rawResultTopic;

    @Override
    public BloodAnalysisOutputDTO recordBloodAnalysis(BloodAnalysisInputDTO inputDTO) {

        log.info("==[BloodAnalysis]== Start recording blood analysis");
        log.debug("Incoming InputDTO: {}", inputDTO);

        Map<String, String> errors = new HashMap<>();

        // -----------------------------
        // 1. Basic Field Validation
        // -----------------------------
        log.debug("Validating required fields...");

        if (!StringUtils.hasText(inputDTO.getOrderId()))
            errors.put("orderId", "Order ID is required.");
        if (!StringUtils.hasText(inputDTO.getTestType()))
            errors.put("testType", "Test Type is required.");
        if (!StringUtils.hasText(inputDTO.getValue()))
            errors.put("value", "Result value is required.");
        if (!StringUtils.hasText(inputDTO.getInstrumentId()))
            errors.put("instrumentId", "Instrument ID is required.");
        if (!StringUtils.hasText(inputDTO.getUnitOfMeasureId()))
            errors.put("unitOfMeasureId", "Unit of Measure ID is required.");

        // Validate Quantity Used
        Double quantityUsed = null;
        if (StringUtils.hasText(inputDTO.getQuantityUsed())) {
            try {
                quantityUsed = Double.parseDouble(inputDTO.getQuantityUsed());
                log.debug("quantityUsed validated: {}", quantityUsed);
            } catch (NumberFormatException e) {
                log.warn("Invalid quantityUsed: {}", inputDTO.getQuantityUsed());
                errors.put("quantityUsed", "Quantity used must be a valid number.");
            }
        }

        // -------------------------------------
        // 2. Cross-Service Data Fetch & Validate
        // -------------------------------------
        TestOrderResponseDTO orderDetails = null;
        InstrumentResponseDTO instrumentDetails = null;
        UnitResponseDTO unitDetails = null;

        // Order ID validation + fetch
        if (StringUtils.hasText(inputDTO.getOrderId())) {
            try {
                log.debug("Validating Order ObjectId: {}", inputDTO.getOrderId());
                ErrorHandler.validateObjectId(inputDTO.getOrderId());

                log.debug("Calling TestOrderClient.getTestOrderById...");
                orderDetails = testOrderClient.getTestOrderById(inputDTO.getOrderId());
                log.debug("Order details: {}", orderDetails);
                if (orderDetails.getTestTypes() == null && orderDetails.getOrderId() == null) {
                    throw new RuntimeException("Test Order DTO was empty/null.");
                }
            } catch (Exception e) {
                log.error("Order fetch failed: {}", e.getMessage());
                errors.put("orderId", "Order ID is invalid or not found in Test Order Service.");
            }
        }

        // Instrument validation + fetch
        if (StringUtils.hasText(inputDTO.getInstrumentId())) {
            try {
                log.debug("Validating Instrument ObjectId: {}", inputDTO.getInstrumentId());
                ErrorHandler.validateObjectId(inputDTO.getInstrumentId());

                log.debug("Calling WarehouseClient.getInstrumentById...");
                instrumentDetails = warehouseClient.getInstrumentById(inputDTO.getInstrumentId());
                log.debug("Instrument details: {}", instrumentDetails);

            } catch (Exception e) {
                log.error("Instrument fetch failed: {}", e.getMessage());
                errors.put("instrumentId", "Instrument ID is invalid or not found in Warehouse Service.");
            }
        }

        // Unit validation + fetch
        if (StringUtils.hasText(inputDTO.getUnitOfMeasureId())) {
            try {
                log.debug("Validating Unit ObjectId: {}", inputDTO.getUnitOfMeasureId());
                ErrorHandler.validateObjectId(inputDTO.getUnitOfMeasureId());

                log.debug("Calling WarehouseClient.getUnitById...");
                unitDetails = warehouseClient.getUnitById(inputDTO.getUnitOfMeasureId());
                log.debug("Unit details: {}", unitDetails);

            } catch (Exception e) {
                log.error("Unit fetch failed: {}", e.getMessage());
                errors.put("unitOfMeasureId", "Unit of Measure ID is invalid or not found in Warehouse Service.");
            }
        }

        // -----------------------------
        // Test Type Validation
        // -----------------------------
        if (orderDetails != null) {
            try {
                log.debug("Validating testType '{}' against order testTypes {}",
                        inputDTO.getTestType(), orderDetails.getTestTypes());

                String inputTestType = inputDTO.getTestType().trim().toUpperCase();

                if (orderDetails.getTestTypes() == null ||
                        !orderDetails.getTestTypes().contains(inputTestType)) {

                    log.warn("TestType '{}' NOT found in order's test list {}",
                            inputTestType, orderDetails.getTestTypes());

                    errors.put("testType", "The provided testType is not requested for this order.");
                }
            } catch (Exception e) {
                log.error("TestType validation failed: {}", e.getMessage());
            }
        }

        // --------------------------------
        // 3. Stop if any validation failed
        // --------------------------------
        if (!errors.isEmpty()) {
            log.error("Validation failed. Errors: {}", errors);
            throw new BloodAnalysisValidationException("Blood analysis data validation failed.", errors);
        }

        // -----------------------------
        // 4. Create Entity
        // -----------------------------
        log.debug("Building BloodAnalysis entity...");

        BloodAnalysis.BloodAnalysisBuilder analysisBuilder = BloodAnalysis.builder()
                .orderId(inputDTO.getOrderId())
                .orderCode(orderDetails != null ? orderDetails.getOrderCode() : "UNKNOWN")
                .testType(inputDTO.getTestType())
                .instrumentId(inputDTO.getInstrumentId())
                .instrumentUsed(instrumentDetails != null ? instrumentDetails.getName() : "UNKNOWN")
                .value(inputDTO.getValue())
                .quantityUsed(quantityUsed)
                .unitOfMeasureId(inputDTO.getUnitOfMeasureId())
                .unit(unitDetails != null ? unitDetails.getUnit() : "UNKNOWN")
                .isDeleted(false);

        // -----------------------------
        // Reagents Mapping
        // -----------------------------
        if (instrumentDetails != null &&
                instrumentDetails.getReagentIds() != null &&
                !instrumentDetails.getReagentIds().isEmpty()) {

            log.debug("Instrument has reagents: {}", instrumentDetails.getReagentIds());

            // If user provided a specific reagentId, validate and use only that one
            if (StringUtils.hasText(inputDTO.getReagentId())) {
                log.debug("User specified reagentId: {}", inputDTO.getReagentId());

                // Validate that the selected reagent exists in the instrument
                if (!instrumentDetails.getReagentIds().contains(inputDTO.getReagentId())) {
                    log.error("Selected reagentId '{}' not found in instrument's reagent list",
                            inputDTO.getReagentId());
                    throw new BloodAnalysisValidationException(
                            "The selected reagent is not available in this instrument.",
                            Map.of("reagentId", "Reagent ID not found in instrument's reagent list."));
                }

                // Fetch only the selected reagent
                try {
                    ReagentOutputDTO selectedReagent = reagentService.getReagentById(inputDTO.getReagentId());
                    if (selectedReagent == null) {
                        throw new BloodAnalysisValidationException(
                                "Selected reagent not found.",
                                Map.of("reagentId", "Reagent ID does not exist in the system."));
                    }

                    ReagentResponseDTO reagentResponse = ReagentResponseDTO.builder()
                            .id(selectedReagent.getId())
                            .name(selectedReagent.getName())
                            .lotNumber(selectedReagent.getLotNumber() != null
                                    ? selectedReagent.getLotNumber().getLotNumber()
                                    : null)
                            .lotNumberId(selectedReagent.getLotNumberId())
                            .build();

                    analysisBuilder.reagentsUsed(List.of(reagentResponse));
                    log.debug("Using selected reagent: {}", reagentResponse);

                } catch (Exception e) {
                    log.error("Error fetching selected reagent: {}", e.getMessage());
                    throw new BloodAnalysisValidationException(
                            "Failed to fetch reagent details.",
                            Map.of("reagentId", "Error retrieving reagent information."));
                }

            } else {
                // No specific reagent selected - use all reagents from instrument (existing
                // behavior)
                log.debug("No specific reagent selected. Fetching all reagents for instrument.");

                List<ReagentOutputDTO> fullReagentDetails = reagentService
                        .getReagentsByIds(instrumentDetails.getReagentIds());

                log.debug("Full reagent details: {}", fullReagentDetails);

                List<ReagentResponseDTO> simpleReagentDetails = fullReagentDetails.stream()
                        .map(r -> ReagentResponseDTO.builder()
                                .id(r.getId())
                                .name(r.getName())
                                .lotNumber(r.getLotNumber() != null ? r.getLotNumber().getLotNumber() : null)
                                .lotNumberId(r.getLotNumberId())
                                .build())
                        .collect(Collectors.toList());

                log.debug("Mapped simple reagent details: {}", simpleReagentDetails);

                analysisBuilder.reagentsUsed(simpleReagentDetails);
            }
        }

        BloodAnalysis analysis = analysisBuilder.build();

        log.debug("Final BloodAnalysis entity: {}", analysis);

        BloodAnalysis savedAnalysis = bloodAnalysisRepository.save(analysis);
        log.info("Blood analysis saved with ID {}", savedAnalysis.getId());

        try {
            log.info("Kafka Publisher: Preparing HL7 message for Order {}", savedAnalysis.getOrderCode());

            String rName = null;
            String rId = null;
            String rLot = null;
            Double rQty = savedAnalysis.getQuantityUsed();

            if (savedAnalysis.getReagentsUsed() != null && !savedAnalysis.getReagentsUsed().isEmpty()) {
                ReagentResponseDTO r = savedAnalysis.getReagentsUsed().get(0);
                rName = r.getName();
                rId = r.getId();
                rLot = r.getLotNumberId(); 
            }


            String hl7Message = hl7BuilderService.buildOruFromBloodAnalysis(
                    savedAnalysis.getOrderCode(),
                    savedAnalysis.getTestType(),
                    savedAnalysis.getValue(),
                    savedAnalysis.getInstrumentId(),
                    savedAnalysis.getInstrumentUsed(),
                    rName,
                    rId,
                    rLot,
                    rQty,
                    savedAnalysis.getUnit()
            );

            kafkaTemplate.send(rawResultTopic, savedAnalysis.getOrderCode(), hl7Message);
            
            log.info("✅ Kafka Publisher: HL7 message sent to topic '{}'", rawResultTopic);

        } catch (Exception e) {
            log.error("❌ Kafka Publisher Error: Failed to send HL7 for Order {}. Error: {}", 
                      savedAnalysis.getOrderCode(), e.getMessage());
            e.printStackTrace();
        }

        // --------------------------------
        // 5. Convert to DTO
        // --------------------------------
        BloodAnalysisOutputDTO dto = toDTO(savedAnalysis);
        log.debug("Output DTO: {}", dto);

        return dto;
    }

    // Convert entity → DTO
    private BloodAnalysisOutputDTO toDTO(BloodAnalysis analysis) {
        return BloodAnalysisOutputDTO.builder()
                .id(analysis.getId())
                .orderId(analysis.getOrderId())
                .orderCode(analysis.getOrderCode())
                .testType(analysis.getTestType())
                .instrumentId(analysis.getInstrumentId())
                .instrumentUsed(analysis.getInstrumentUsed())
                .value(analysis.getValue())
                .quantityUsed(analysis.getQuantityUsed())
                .unitOfMeasureId(analysis.getUnitOfMeasureId())
                .unitOfMeasure(analysis.getUnit())
                .reagentsUsed(analysis.getReagentsUsed())
                .build();
    }
}
