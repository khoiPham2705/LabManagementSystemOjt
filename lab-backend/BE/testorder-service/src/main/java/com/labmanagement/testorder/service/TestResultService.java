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
import com.labmanagement.testorder.dto.PatientSummaryDTO;
import com.labmanagement.testorder.dto.TestResultReviewDTO;
import com.labmanagement.testorder.dto.TestResultAdjustmentDTO;
import com.labmanagement.testorder.dto.ReagentUsageDTO;
import com.labmanagement.testorder.dto.TestOrderOutputDTO;
import com.labmanagement.testorder.service.PatientServiceClient;

// Kafka/Event Imports
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.core.KafkaTemplate;

import jakarta.annotation.PostConstruct;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

// HAPI HL7 Imports
import ca.uhn.hl7v2.DefaultHapiContext;
import ca.uhn.hl7v2.HapiContext;
import ca.uhn.hl7v2.model.Message;
import ca.uhn.hl7v2.model.v251.message.ORU_R01;
import ca.uhn.hl7v2.model.v251.group.ORU_R01_PATIENT_RESULT;
import ca.uhn.hl7v2.model.v251.group.ORU_R01_OBSERVATION; 
import ca.uhn.hl7v2.model.v251.group.ORU_R01_ORDER_OBSERVATION;
import ca.uhn.hl7v2.model.v251.segment.NTE; 
import ca.uhn.hl7v2.model.v251.segment.OBX;
import ca.uhn.hl7v2.parser.PipeParser;
import ca.uhn.hl7v2.model.v251.datatype.CE; 
import ca.uhn.hl7v2.model.Varies; 
import ca.uhn.hl7v2.model.v251.datatype.FT; 
import ca.uhn.hl7v2.model.v251.datatype.IS;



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
    private final AuditService auditService;
    private final PatientServiceClient patientServiceClient;
    private final KafkaTemplate<String, String> kafkaTemplate;
    
    // HAPI Parser
    private final HapiContext context = new DefaultHapiContext();
    private final PipeParser parser = context.getPipeParser();
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    // Constants
    private static final String MR_UPDATE_TOPIC = "MEDICAL_RECORD_UPDATE_TOPIC";
    private static final String AI_REVIEW_USER = "SYSTEM_AI_ENGINE";
    private static final List<String> VALID_STATUSES = List.of("Pending", "Processing", "Completed", "Cancelled", "Reviewed", "AI Reviewed");


    // Constructor Injection for all dependencies
    public TestResultService(TestResultRepository testResultRepository,
                             TestOrderRepository testOrderRepository,
                             RawResultQueueRepository rawResultQueueRepository,
                             AuditService auditService,
                             PatientServiceClient patientServiceClient,
                             KafkaTemplate<String, String> kafkaTemplate) {
        this.testResultRepository = testResultRepository;
        this.testOrderRepository = testOrderRepository;
        this.rawResultQueueRepository = rawResultQueueRepository;
        this.auditService = auditService;
        this.patientServiceClient = patientServiceClient;
        this.kafkaTemplate = kafkaTemplate;
    }

   
    /**
     * (Hàm được gọi bởi Controller)
     * Lưu dữ liệu thô vào hàng đợi (raw_result_queue) và kích hoạt xử lý ngay lập tức.
     */
    public void saveRawResultToQueueAndProcess(RawResultInputDTO dto, String userId) throws Exception {
        
        if (!testOrderRepository.existsByOrderCodeAndIsDeletedFalse(dto.getOrderCode())) {
             throw new ResponseStatusException(HttpStatus.NOT_FOUND, 
                "Order " + dto.getOrderCode() + " not found. Cannot queue result.");
        }
        
        // 1. Lưu vào Hàng đợi
        RawResultQueue rawMessage = new RawResultQueue();
        rawMessage.setOrderCode(dto.getOrderCode());
        rawMessage.setRawPayload(dto.getRawPayload());
        rawMessage.setStatus("PROCESSING"); // Đánh dấu đang xử lý
        rawMessage.setReceivedAt(new Date());
        rawResultQueueRepository.save(rawMessage);
        
        // 2. Kích hoạt xử lý 
        try {
            // Phân tích HL7
            List<TestResultInputDTO> dtos = parseRawHl7Message(rawMessage);
            
            // Xử lý từng dòng kết quả
            for (TestResultInputDTO resultDto : dtos) {
                processAndSaveResult(resultDto, userId);
            }
            
            // Cập nhật Queue (Thành công)
            rawMessage.setStatus("PROCESSED");
            rawMessage.setProcessedAttemptAt(new Date());
            
        } catch (Exception e) {
            // Cập nhật Queue (Thất bại) 
            rawMessage.setStatus("QUARANTINED");
            rawMessage.setErrorMessage(e.getMessage());
            rawMessage.setProcessedAttemptAt(new Date());
            System.err.println("Failed to process message " + rawMessage.getId() + ": " + e.getMessage());
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to parse or process HL7 data: " + e.getMessage(), e);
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
                List<TestResultInputDTO> dtos = parseRawHl7Message(rawMessage);
                
  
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
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Associated Test Order not found."));

        List<String> requiredTestTypes = order.getTestTypes();
        if (requiredTestTypes == null || !requiredTestTypes.contains(dto.getTestType())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    String.format("The test type '%s' was not requested for Order %s.",
                            dto.getTestType(), dto.getOrderCode()));
        }

        // 3. Map DTO to Entity
        TestResult result = new TestResult();
        result.setResultCode(generateNextResultCode());
        result.setOrderCode(dto.getOrderCode());
        result.setTestType(dto.getTestType());
        result.setValue(dto.getValue());
        result.setReferenceRange(dto.getReferenceRange());
        result.setInterpretation(dto.getInterpretation());
        result.setInstrumentUsed(dto.getInstrumentUsed());
        
   
        if (dto.getReagentsUsed() != null) {
            List<TestResult.ReagentUsage> reagentEntities = dto.getReagentsUsed().stream()
                .map(reagentDto -> {
                    TestResult.ReagentUsage entity = new TestResult.ReagentUsage();
                    entity.setReagentName(reagentDto.getReagentName());
                    entity.setReagentLot(reagentDto.getReagentLot());
                    entity.setQuantityUsed(reagentDto.getQuantityUsed());
                    entity.setUnitOfMeasure(reagentDto.getUnitOfMeasure());
                    return entity;
                })
                .collect(Collectors.toList());
            result.setReagentsUsed(reagentEntities);
        }

        result.setRawPayload(dto.getRawPayload());
        result.setProcessedAt(new Date());
        result.setCreatedBy(userId);
        result.setCreatedAt(new Date());
        
        TestResult savedResult = testResultRepository.save(result);


        if (order.getTestResultIds() == null) {
            order.setTestResultIds(new ArrayList<>());
        }
        order.getTestResultIds().add(savedResult.getId()); 

        if (order.getStatus().equals("Pending")) {
            order.setStatus("Processing");
        }
        testOrderRepository.save(order);

  
        checkOrderCompletion(order);

  
        publishMedicalRecordUpdateEvent(order.getMedicalRecordCode(), savedResult.getId());
        
        

        return mapToOutputDTO(savedResult);
    }
    


    public TestOrderOutputDTO reviewResults(String orderId, TestResultReviewDTO dto, String userId) {
        
        TestOrder order = testOrderRepository.findByIdAndIsDeletedFalse(orderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Test Order not found."));

        if (order.getIsDeleted() || !order.getStatus().equals("Completed")) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Order must be in 'Completed' status to be reviewed.");
        }
        
        List<String> orderAuditLog = new ArrayList<>();
        
        if (dto.getAdjustments() != null) {
            for (TestResultAdjustmentDTO adjustment : dto.getAdjustments()) {
                
                TestResult result = testResultRepository.findById(adjustment.getResultId())
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                                "Test Result ID " + adjustment.getResultId() + " not found."));

                boolean hasValueChange = adjustment.getNewValue() != null;
                boolean hasInterpretationChange = adjustment.getNewInterpretation() != null;

                if (hasValueChange || hasInterpretationChange) {
                    List<String> resultChangedFields = new ArrayList<>();
                    String oldValue = result.getValue();
                    String oldInterpretation = result.getInterpretation();
                    
                    if (hasValueChange) {
                        result.setValue(adjustment.getNewValue());
                        resultChangedFields.add("value");
                    }
                    if (hasInterpretationChange) {
                        result.setInterpretation(adjustment.getNewInterpretation());
                        resultChangedFields.add("interpretation");
                    }

                    orderAuditLog.add(
                            String.format("Result %s (ID:%s) changed: Value (%s -> %s) | Interpretation (%s -> %s).",
                                    result.getTestType(), result.getResultCode(),
                                    hasValueChange ? oldValue : "N/C", result.getValue(),
                                    hasInterpretationChange ? oldInterpretation : "N/C", result.getInterpretation()));
                    
                    result.setUpdatedBy(userId);
                    result.setUpdatedAt(new Date());
                    TestResult.UpdateHistory history = new TestResult.UpdateHistory();
                    history.setUpdatedBy(userId);
                    history.setChangedFields(resultChangedFields); 
                    if (result.getUpdateHistory() == null) result.setUpdateHistory(new ArrayList<>());
                    result.getUpdateHistory().add(history);
                    
                    testResultRepository.save(result);
                }
            }
        }
        
        order.setStatus(dto.getReviewStatus()); // "Reviewed"
        order.setUpdatedBy(userId);
        order.setUpdatedAt(new Date());
        testOrderRepository.save(order);

        auditService.recordAccess("test-order", userId, "review",
                "Order " + order.getOrderCode() + " status updated to " + dto.getReviewStatus() +
                        ". Adjustments count: " + orderAuditLog.size());

        PatientSummaryDTO livePatient = patientServiceClient.getPatientByCode(order.getPatientCode()).orElse(null);
        return mapToOutputDTO(order, livePatient); 
    }

    // =========================================================================
    // MILESTONE 4: AI AUTO REVIEW (3.5.2.4)
    // =========================================================================
    
    public TestOrderOutputDTO aiReviewResults(String orderId) {
        //todo
        return null;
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
            } catch (NumberFormatException ignored) { }
        }
        return String.format("%s%04d", prefix, nextNumber); 
    }

    // Mapping cho TestResult (Nội bộ)
    public TestResultOutputDTO mapToOutputDTO(TestResult result) {
        
        List<ReagentUsageDTO> reagentDtos = Collections.emptyList();
        if (result.getReagentsUsed() != null) {
            reagentDtos = result.getReagentsUsed().stream()
                .map(entity -> {
                    ReagentUsageDTO dto = new ReagentUsageDTO();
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
                .interpretation(result.getInterpretation())
                .instrumentUsed(result.getInstrumentUsed())
                .reagentsUsed(reagentDtos) 
                .createdBy(result.getCreatedBy())
                .createdAt(result.getCreatedAt())
                .build();
    }
    

    public TestOrderOutputDTO mapToOutputDTO(TestOrder order, PatientSummaryDTO livePatientData) {
        String phone = livePatientData != null ? livePatientData.getPhone() : null;
        String email = livePatientData != null ? livePatientData.getEmail() : null;

        return TestOrderOutputDTO.builder()
                .id(order.getId())
                .orderCode(order.getOrderCode())
                .patientCode(order.getPatientCode())
                .medicalRecordCode(order.getMedicalRecordCode())
                .patientName(order.getPatientName())
                .gender(order.getGender())
                .age(order.getAge())
                .dateOfBirth(order.getDateOfBirth())
                .status(order.getStatus())
                .testTypes(order.getTestTypes())
                .comment(order.getComment())
                .patientPhone(phone)
                .patientEmail(email)
                .testResultIds(order.getTestResultIds())
                .createdBy(order.getCreatedBy())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .build();
    }

    private void checkOrderCompletion(TestOrder order) {
        int requiredCount = order.getTestTypes().size();
        int savedResultCount = order.getTestResultIds() != null ? order.getTestResultIds().size() : 0;

        if (savedResultCount >= requiredCount && order.getStatus().equals("Processing")) {
            order.setStatus("Completed");
            order.setCompletedAt(new Date()); 
            testOrderRepository.save(order);
            
            auditService.recordAccess("test-order", "SYSTEM", "complete",
                    "All results received for Order: " + order.getOrderCode());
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
            System.err.println("CRITICAL: Failed to send Kafka message for MR update (MRCode: " + medicalRecordCode + "): " + e.getMessage());
        }
    }

   
    
    private List<TestResultInputDTO> parseRawHl7Message(RawResultQueue rawMessage) throws Exception {
        
        List<TestResultInputDTO> results = new ArrayList<>();
        String hl7String = rawMessage.getRawPayload();
        String orderCode = rawMessage.getOrderCode(); 
        
        Message message = parser.parse(hl7String);
        
        if (!(message instanceof ORU_R01)) {
            throw new Exception("Invalid HL7 message type. Expected ORU_R01.");
        }
        ORU_R01 oruMessage = (ORU_R01) message;

        for (ORU_R01_PATIENT_RESULT patientResult : oruMessage.getPATIENT_RESULTAll()) {
            for (ORU_R01_ORDER_OBSERVATION orderObservation : patientResult.getORDER_OBSERVATIONAll()) {
                
                for (ORU_R01_OBSERVATION obsGroup : orderObservation.getOBSERVATIONAll()) {
                    
                    TestResultInputDTO dto = new TestResultInputDTO();
                    OBX obx = obsGroup.getOBX(); 
                    
              
                    String testName = obx.getObx3_ObservationIdentifier().getText().getValue();
                    String value = obx.getObx5_ObservationValue(0).getData().toString();
                    String range = obx.getObx7_ReferencesRange().getValue();
                    String flag = (obx.getObx8_AbnormalFlags() != null && obx.getObx8_AbnormalFlags().length > 0) 
                                    ? obx.getObx8_AbnormalFlags(0).getValue() : null; 
                    
                    dto.setOrderCode(orderCode);
                    dto.setTestType(testName);
                    dto.setValue(value);
                    dto.setReferenceRange(range);
                    dto.setInterpretation(flag); 
                    dto.setRawPayload(hl7String); 
                    
                
                    List<ReagentUsageDTO> parsedReagents = new ArrayList<>();
                    List<NTE> nteSegments = obsGroup.getNTEAll(); // Lấy tất cả NTEs cho OBX này

                    for (NTE nte : nteSegments) {
                        
                       
                        String fullComment = Arrays.stream(nte.getNte3_Comment())
                                                 .map(FT::getValue) 
                                                 .filter(Objects::nonNull)
                                                 .collect(Collectors.joining("|")); 

                   
                        
                        if (fullComment.startsWith("REAGENT_NAME:")) {
                            ReagentUsageDTO reagentDto = parseReagentFromNTE(fullComment);
                            if (reagentDto != null) {
                                parsedReagents.add(reagentDto);
                            }
                        }
                    }
                    
                    dto.setReagentsUsed(parsedReagents);
                    results.add(dto);
                }
            }
        }
        
        if (results.isEmpty()) {
            throw new Exception("HL7 message processed, but no OBX (Result) segments were found.");
        }
        
        return results;
    }
    
    
    private ReagentUsageDTO parseReagentFromNTE(String nteComment) {
        try {
            Map<String, String> parts = new HashMap<>();
            // Tách bằng dấu |
            for (String part : nteComment.split("\\|")) {
                String[] kv = part.split(":", 2); 
                if (kv.length == 2) {
                    parts.put(kv[0], kv[1]);
                }
            }
            
            String name = parts.get("REAGENT_NAME");
            String lot = parts.get("LOT");
            Double qty = Double.parseDouble(parts.get("QTY"));
            String unit = parts.get("UNIT");

            if (name != null && lot != null && qty != null && unit != null) {
                return new ReagentUsageDTO(name, lot, qty, unit);
            }
        } catch (Exception e) {
            System.err.println("Failed to parse Reagent NTE string: " + nteComment);
        }
        return null;
    }
}