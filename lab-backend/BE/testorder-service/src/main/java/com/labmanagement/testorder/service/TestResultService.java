package com.labmanagement.testorder.service;

import com.labmanagement.testorder.model.RawResultQueue;
import com.labmanagement.testorder.model.TestOrder;
import com.labmanagement.testorder.model.TestResult;
import com.labmanagement.testorder.repository.TestOrderRepository;
import com.labmanagement.testorder.repository.TestResultRepository;
import com.labmanagement.testorder.repository.RawResultQueueRepository;
import com.labmanagement.testorder.dto.TestResultInputDTO;
import com.labmanagement.testorder.dto.TestResultOutputDTO;
import com.labmanagement.testorder.dto.RawResultInputDTO;
import com.labmanagement.testorder.dto.ReagentDetailDTO;
import com.labmanagement.testorder.dto.ReagentUsageDTO;
import com.labmanagement.testorder.dto.InstrumentResponseDTO;

// Kafka/Event Imports
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.beans.factory.annotation.Value;

import jakarta.annotation.PostConstruct;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Date;
import java.util.List;
import java.util.ArrayList;
import java.util.Optional;
import java.util.Map;
import java.util.HashMap;
import java.util.stream.Collectors;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.Objects;
import java.util.Collections;
import java.util.Arrays;

@Service
public class TestResultService {

    // Dependencies
    private final TestResultRepository testResultRepository;
    private final TestOrderRepository testOrderRepository;
    private final RawResultQueueRepository rawResultQueueRepository;
    private final PatientServiceClient patientServiceClient;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final FlaggingService flaggingService;
    private final Hl7ParserService hl7ParserService;
    private final WebClient warehouseClient;
    private final WebClient instrumentClient;

    private final ObjectMapper objectMapper = new ObjectMapper();

    // Constants
    private static final String MR_UPDATE_TOPIC = "MEDICAL_RECORD_UPDATE_TOPIC";

    // Constructor Injection for all dependencies
    public TestResultService(TestResultRepository testResultRepository,
            TestOrderRepository testOrderRepository,
            RawResultQueueRepository rawResultQueueRepository,
            PatientServiceClient patientServiceClient,
            KafkaTemplate<String, String> kafkaTemplate,
            FlaggingService flaggingService,
            Hl7ParserService hl7ParserService,
            WebClient.Builder webClientBuilder,
            @Value("${services.warehouse-service.url}") String warehouseUrl,
            @Value("${services.instrument-service.url}") String instrumentUrl) {
        this.testResultRepository = testResultRepository;
        this.testOrderRepository = testOrderRepository;
        this.rawResultQueueRepository = rawResultQueueRepository;
        this.patientServiceClient = patientServiceClient;
        this.kafkaTemplate = kafkaTemplate;
        this.flaggingService = flaggingService;
        this.hl7ParserService = hl7ParserService;
        this.warehouseClient = webClientBuilder.clone().baseUrl(warehouseUrl).build();
        this.instrumentClient = webClientBuilder.clone().baseUrl(instrumentUrl).build();
    }

    public void saveRawResultToQueueAndProcess(RawResultInputDTO dto, String userId) throws Exception {

        String orderCode;
        try {
            orderCode = hl7ParserService.extractOrderCode(dto.getRawPayload());
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Failed to parse Order Code (OBR-2) from HL7: " + e.getMessage(), e);
        }

        if (!testOrderRepository.existsByOrderCodeAndIsDeletedFalse(orderCode)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Order " + orderCode + " (from HL7) not found. Cannot queue result.");
        }

        RawResultQueue rawMessage = new RawResultQueue();
        rawMessage.setOrderCode(orderCode);
        rawMessage.setRawPayload(dto.getRawPayload());
        rawMessage.setStatus("PROCESSING");
        rawMessage.setReceivedAt(new Date());
        rawResultQueueRepository.save(rawMessage);

        try {

            List<TestResultInputDTO> dtos = hl7ParserService.parseRawHl7Message(rawMessage);

            for (TestResultInputDTO resultDto : dtos) {
            // 💡 FIX Ở ĐÂY: Lớp try-catch nội bộ để xử lý lỗi từng item
            try {
                processAndSaveResult(resultDto, userId); 
            } catch (IllegalArgumentException e) {
                // Bắt lỗi khi test thừa (unsolicited) hoặc test type không khớp
                System.err.println("WARN: Skipped result for " + resultDto.getTestType() + ". Reason: " + e.getMessage());
                // Tiếp tục vòng lặp sang item tiếp theo
                continue; 
            }
        }

            rawMessage.setStatus("PROCESSED");
            rawMessage.setProcessedAttemptAt(new Date());

        } catch (Exception e) {

            rawMessage.setStatus("QUARANTINED");
            rawMessage.setErrorMessage(e.getMessage());
            rawMessage.setProcessedAttemptAt(new Date());
            System.err.println("Failed to process message " + rawMessage.getId() + ": " + e.getMessage());
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Failed to parse or process HL7 data: " + e.getMessage(), e);
        } finally {
            rawResultQueueRepository.save(rawMessage);
        }
    }

    @PostConstruct
    public void processQueuedMessages() {
        List<String> statusesToProcess = List.of("PENDING", "FAILED");
        List<RawResultQueue> messagesToProcess = rawResultQueueRepository.findByStatusIn(statusesToProcess);

        System.out.println("Processing " + messagesToProcess.size() + " messages from the recovery queue...");

        for (RawResultQueue rawMessage : messagesToProcess) {
            try {
                List<TestResultInputDTO> dtos = hl7ParserService.parseRawHl7Message(rawMessage);

                for (TestResultInputDTO dto : dtos) {
                    processAndSaveResult(dto, "SYSTEM_RECOVERY");
                }

                rawMessage.setStatus("PROCESSED");
                rawMessage.setErrorMessage(null);
            } catch (Exception e) {

                rawMessage.setStatus("QUARANTINED");
                rawMessage.setErrorMessage(e.getMessage());
                System.err.println("Failed to process message " + rawMessage.getId() + ": " + e.getMessage());
            } finally {
                rawMessage.setProcessedAttemptAt(new Date());
                rawResultQueueRepository.save(rawMessage);
            }
        }
    }

    public TestResultOutputDTO processAndSaveResult(TestResultInputDTO dto, String userId) {

        TestOrder order = testOrderRepository.findByOrderCodeAndIsDeletedFalse(dto.getOrderCode())
                .orElseThrow(
                        () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Associated Test Order not found."));

        List<String> requiredTestTypes = order.getTestTypes();

        boolean isRequested = requiredTestTypes != null && requiredTestTypes.stream()
                .anyMatch(type -> type.equalsIgnoreCase(dto.getTestType()));

        if (!isRequested) {
            throw new IllegalArgumentException("Test type '" + dto.getTestType() + "' was not requested");
        }

        Optional<TestResult> existingResultOpt = testResultRepository
                .findByOrderCodeAndTestTypeAndIsDeletedFalse(dto.getOrderCode(), dto.getTestType());

        if (existingResultOpt.isPresent()) {
            TestResult oldResult = existingResultOpt.get();

            oldResult.setIsDeleted(true);

            testResultRepository.save(oldResult);

            if (order.getTestResultIds() != null) {
                order.getTestResultIds().remove(oldResult.getId());
            }
        }

        TestResult savedResult = saveNewResult(dto, userId, order);

        if (order.getTestResultIds() == null) {
            order.setTestResultIds(new ArrayList<>());
        }
        order.getTestResultIds().add(savedResult.getId());

        if (order.getStatus().equals("Pending")) {
            order.setStatus("Processing");
        }
        testOrderRepository.save(order);

        checkOrderCompletion(order, userId, savedResult.getCreatedAt());
        publishMedicalRecordUpdateEvent(order.getMedicalRecordCode(), savedResult.getId());

        return mapToOutputDTO(savedResult);
    }

    public List<TestResultOutputDTO> getResultsByIds(List<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyList();
        }
        List<TestResult> results = testResultRepository.findAllById(ids);

        return results.stream()
                .filter(result -> !result.getIsDeleted())
                .map(this::mapToOutputDTO)
                .collect(Collectors.toList());
    }

    public TestResultOutputDTO getTestResultById(String id, String userId) {
        TestResult result = testResultRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "TestResult not found with ID: " + id));

        if (result.getIsDeleted()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "TestResult not found with ID: " + id);
        }

        return mapToOutputDTO(result);
    }

    // =========================================================================
    // HELPER FUNCTIONS
    // =========================================================================

    public String generateNextResultCode() {
        Optional<TestResult> latest = testResultRepository.findTopByOrderByResultCodeDesc();
        String prefix = "RES-";
        int nextNumber = 1;
        if (latest.isPresent() && latest.get().getResultCode() != null) {
            try {
                String latestCode = latest.get().getResultCode();
                String numberPart = latestCode.replace(prefix, "");
                nextNumber = Integer.parseInt(numberPart) + 1;
            } catch (NumberFormatException ignored) {
            }
        }
        return String.format("%s%04d", prefix, nextNumber);
    }

    public TestResultOutputDTO mapToOutputDTO(TestResult result) {

        List<ReagentUsageDTO> reagentDtos = Collections.emptyList();
        if (result.getReagentsUsed() != null) {
            reagentDtos = result.getReagentsUsed().stream()
                    .map(entity -> {
                        ReagentUsageDTO dto = new ReagentUsageDTO();
                        dto.setReagentId(entity.getReagentId());
                        dto.setReagentName(entity.getReagentName());
                        dto.setReagentLot(entity.getReagentLot());
                        dto.setQuantityUsed(entity.getQuantityUsed());
                        dto.setUnitOfMeasure(entity.getUnitOfMeasure());
                        return dto;
                    })
                    .collect(Collectors.toList());
        }

        return TestResultOutputDTO.builder()
                .id(result.getId())
                .resultCode(result.getResultCode())
                .orderCode(result.getOrderCode())
                .testType(result.getTestType())
                .value(result.getValue())
                .referenceRange(result.getReferenceRange())
                .flag(result.getFlag())
                .instrumentUsed(result.getInstrumentUsed())
                .reagentsUsed(reagentDtos)
                .createdBy(result.getCreatedBy())
                .createdAt(result.getCreatedAt())
                .build();
    }

    private void checkOrderCompletion(TestOrder order, String lastResultUserId, Date lastResultDate) {

        List<String> requiredTypes = order.getTestTypes();
        if (requiredTypes == null || requiredTypes.isEmpty())
            return;

        List<TestResult> existingResults = testResultRepository.findAllById(order.getTestResultIds());

        java.util.Set<String> completedTypes = existingResults.stream()
                .map(r -> r.getTestType().toUpperCase())
                .collect(Collectors.toSet());

        boolean isTrulyCompleted = requiredTypes.stream()
                .map(String::toUpperCase)
                .allMatch(completedTypes::contains);

        if (isTrulyCompleted && !order.getStatus().equals("Completed")) {
            order.setStatus("Completed");
            order.setRunAt(lastResultDate);
            order.setRunBy(lastResultUserId);

            testOrderRepository.save(order);

        }
    }

    private void publishMedicalRecordUpdateEvent(String medicalRecordCode, String newResultId) {
        if (medicalRecordCode == null || medicalRecordCode.isBlank()) {
            return;
        }

        try {
            Map<String, String> eventPayload = new HashMap<>();
            eventPayload.put("medicalRecordCode", medicalRecordCode);
            eventPayload.put("newResultId", newResultId);

            String jsonPayload = objectMapper.writeValueAsString(eventPayload);

            kafkaTemplate.send(MR_UPDATE_TOPIC, medicalRecordCode, jsonPayload);

        } catch (Exception e) {
            System.err.println("CRITICAL: Failed to send Kafka message for MR update (MRCode: " + medicalRecordCode
                    + "): " + e.getMessage());
        }
    }

    public TestResult saveNewResult(TestResultInputDTO dto, String userId, TestOrder order) {
        TestResult result = new TestResult();

        result.setResultCode(generateNextResultCode());
        result.setOrderCode(dto.getOrderCode());
        result.setTestType(dto.getTestType());
        result.setValue(dto.getValue());
        result.setReferenceRange(dto.getReferenceRange());
        result.setUnitOfMeasure(dto.getUnitOfMeasure());

        String hl7InstId = dto.getInstrumentId();
        String hl7InstName = dto.getInstrumentUsed();

        result.setInstrumentId(hl7InstId);
        result.setInstrumentUsed(hl7InstName);

        InstrumentResponseDTO instrumentInfo = null;
        if (hl7InstId != null && !hl7InstId.isBlank()) {
            try {
                instrumentInfo = warehouseClient.get()
                        .uri("/instruments/" + hl7InstId)
                        .retrieve()
                        .bodyToMono(InstrumentResponseDTO.class)
                        .block();
            } catch (Exception e) {
                System.err.println("Error fetching instrument by ID: " + hl7InstId);
            }
        } else if (hl7InstName != null) {
            // Find by name - search and filter
            try {
                Map response = warehouseClient.get()
                        .uri(uriBuilder -> uriBuilder.path("/instruments")
                                .queryParam("search", hl7InstName)
                                .queryParam("page", 0)
                                .queryParam("size", 100)
                                .build())
                        .retrieve()
                        .bodyToMono(Map.class)
                        .block();

                if (response != null && response.get("content") instanceof List) {
                    List<Map> instruments = (List<Map>) response.get("content");
                    instrumentInfo = instruments.stream()
                            .filter(inst -> hl7InstName.trim().equalsIgnoreCase((String) inst.get("name")))
                            .findFirst()
                            .map(inst -> {
                                InstrumentResponseDTO instrumentDto = new InstrumentResponseDTO();
                                instrumentDto.setId((String) inst.get("id"));
                                instrumentDto.setName((String) inst.get("name"));
                                return instrumentDto;
                            })
                            .orElse(null);
                }
            } catch (Exception e) {
                System.err.println("Error finding instrument by name: " + hl7InstName);
            }
            if (instrumentInfo != null)
                result.setInstrumentId(instrumentInfo.getId());
        }

        List<TestResult.ReagentUsage> reagentList = new ArrayList<>();

        if (dto.getReagentsUsed() != null && !dto.getReagentsUsed().isEmpty()) {
            reagentList = dto.getReagentsUsed().stream()
                    .map(r -> {
                        TestResult.ReagentUsage usage = new TestResult.ReagentUsage();

                        usage.setReagentId(r.getReagentId());
                        usage.setReagentName(r.getReagentName());

                        usage.setReagentLot(r.getReagentLot());
                        usage.setQuantityUsed(r.getQuantityUsed());
                        usage.setUnitOfMeasure(r.getUnitOfMeasure());

                        String currentLot = r.getReagentLot();

                        if ((currentLot == null || "Unknown".equals(currentLot)) && r.getReagentId() != null) {
                            try {
                                ReagentDetailDTO details = instrumentClient.get()
                                        .uri("/reagents/" + r.getReagentId())
                                        .retrieve()
                                        .bodyToMono(ReagentDetailDTO.class)
                                        .block();
                                if (details != null && details.getLotNumber() != null) {
                                    currentLot = details.getLotNumber().getLotNumber();
                                }
                            } catch (Exception e) {
                                System.err.println("Failed to fetch Lot for Reagent: " + r.getReagentId());
                            }
                        }

                        usage.setReagentLot(currentLot);
                        return usage;
                    })
                    .collect(Collectors.toList());
        }

        result.setReagentsUsed(reagentList);

        flaggingService.applyRules(result, order);

        result.setRawPayload(dto.getRawPayload());
        result.setProcessedAt(new Date());
        result.setCreatedBy(userId);
        result.setCreatedAt(new Date());

        return testResultRepository.save(result);
    }

}