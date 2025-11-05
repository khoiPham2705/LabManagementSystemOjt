package com.labmanagement.testorder.service;

import com.labmanagement.testorder.model.TestOrder;
import com.labmanagement.testorder.repository.TestOrderRepository;
import com.labmanagement.testorder.repository.TestResultRepository;
import com.labmanagement.testorder.dto.TestOrderInputDTO;
import com.labmanagement.testorder.dto.TestOrderOutputDTO;
import com.labmanagement.testorder.dto.TestOrderUpdateDTO;
import com.labmanagement.testorder.dto.TestResultAdjustmentDTO;
import com.labmanagement.testorder.dto.TestResultReviewDTO;
import com.labmanagement.testorder.dto.MedicalRecordDetailsDTO;
import com.labmanagement.testorder.dto.PatientSummaryDTO;
import com.labmanagement.testorder.model.TestResult;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.Objects;

import java.util.HashMap;
import java.util.Map;
import java.util.Date;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.ArrayList;
import java.util.Optional;
import java.util.Comparator;

@Service
public class TestOrderService {

    private final TestOrderRepository testOrderRepository;
    private final PatientServiceClient patientServiceClient;
    private final TestResultRepository testResultRepository;
    private final AuditService auditService;

    private static final String AI_REVIEW_USER = "SYSTEM_AI_ENGINE";
    private static final List<String> VALID_STATUSES = List.of("Pending", "Completed", "Cancelled");

    public TestOrderService(TestOrderRepository testOrderRepository,
            PatientServiceClient patientServiceClient,
            TestResultRepository testResultRepository,
            AuditService auditService) {
        this.testOrderRepository = testOrderRepository;
        this.patientServiceClient = patientServiceClient;
        this.testResultRepository = testResultRepository;
        this.auditService = auditService;
    }

    private void validateTestOrderInput(TestOrderInputDTO dto, Map<String, String> errors,
            Optional<PatientSummaryDTO> patientOpt,
            Optional<MedicalRecordDetailsDTO> mrDetailsOpt) {

        if (patientOpt.isEmpty()) {
            errors.put("patientCode", "The patient code does not exist or is deleted.");
        } else {
            if (dto.getMedicalRecordCode() != null && !dto.getMedicalRecordCode().isBlank()) {

                String patientCodeInDTO = dto.getPatientCode();

                if (mrDetailsOpt.isEmpty()) {
                    errors.put("medicalRecordCode", "Associated Medical Record does not exist.");
                } else {
                    String mrOwnerPatientCode = mrDetailsOpt.get().getPatientCode();

                    if (!patientCodeInDTO.equals(mrOwnerPatientCode)) {
                        errors.put("medicalRecordCode",
                                String.format("Medical Record %s does not belong to Patient %s.",
                                        dto.getMedicalRecordCode().trim(), patientCodeInDTO));
                    }
                }
            }
        }

        if (dto.getComment() != null) {
            if (dto.getComment().stream().anyMatch(String::isBlank)) {
                errors.put("comment", "Comments cannot contain empty or blank messages.");
            }
        }
        
    }

    public String generateNextOrderCode() {
        Optional<TestOrder> latest = testOrderRepository.findTopByOrderByOrderCodeDesc();
        String prefix = "ORD-";
        int nextNumber = 1;
        if (latest.isPresent() && latest.get().getOrderCode() != null) {
            try {
                String latestCode = latest.get().getOrderCode();
                String numberPart = latestCode.replace(prefix, "");

                nextNumber = Integer.parseInt(numberPart) + 1;
            } catch (NumberFormatException ignored) {
            }
        }
        return String.format("%s%04d", prefix, nextNumber);
    }

    // =========================================================================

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

    public TestOrderOutputDTO createTestOrder(TestOrderInputDTO dto, String userId) {

        Map<String, String> errors = new HashMap<>();

        Optional<PatientSummaryDTO> patientOpt = patientServiceClient.getPatientByCode(dto.getPatientCode());
        Optional<MedicalRecordDetailsDTO> mrDetailsOpt = Optional.empty();

        if (dto.getMedicalRecordCode() != null && !dto.getMedicalRecordCode().isBlank()) {
            try {
                mrDetailsOpt = patientServiceClient.getMedicalRecordDetailsByCode(dto.getMedicalRecordCode());
            } catch (RuntimeException e) {
                errors.put("medicalRecordCode", "Error communicating with Medical Record Service for validation.");
            }
        }

        validateTestOrderInput(dto, errors, patientOpt, mrDetailsOpt);

        if (!errors.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, errors.toString());
        }

        PatientSummaryDTO patient = patientOpt.get();

        LocalDate dob = patient.getDateOfBirth().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        long age = ChronoUnit.YEARS.between(dob, LocalDate.now());

        TestOrder order = new TestOrder();
        order.setOrderCode(generateNextOrderCode());
        order.setPatientCode(dto.getPatientCode());

        order.setMedicalRecordCode(dto.getMedicalRecordCode());

        order.setPatientName(patient.getFullName());
        order.setDateOfBirth(patient.getDateOfBirth());
        order.setAge((int) age);
        order.setGender(patient.getGender());
        order.setTestTypes(dto.getTestTypes());
        order.setComment(dto.getComment() != null ? dto.getComment() : new ArrayList<>());
        order.setRunAt(dto.getRunAt());
        order.setRunBy(dto.getRunBy());
        order.setCreatedBy(userId);
        order.setCreatedAt(new Date());
        order.setIsDeleted(false);

        TestOrder savedOrder = testOrderRepository.save(order);

        return mapToOutputDTO(savedOrder, patient);
    }

    public Page<TestOrderOutputDTO> getAllTestOrder(
            String search,
            String sortBy,
            String sortOrder,
            Date startDate,
            Date endDate,
            int page,
            int limit,
            String userId) {

        auditService.recordAccess("testorder", userId, "view list", "User viewed the list of test order");

        List<TestOrder> orders = testOrderRepository.findAll()
                .stream()
                .filter(r -> !r.getIsDeleted())
                .toList();

        if (search != null && !search.isBlank()) {
            String lower = search.toLowerCase();
            orders = orders.stream()
                    .filter(r -> (r.getOrderCode() != null && r.getOrderCode().toLowerCase().contains(lower)) ||
                            (r.getPatientName() != null && r.getPatientName().toLowerCase().contains(lower)))
                    .toList();
        }

        if (startDate != null || endDate != null) {
            orders = orders.stream().filter(r -> {
                Date c = r.getCreatedAt();
                return (startDate == null || !c.before(startDate))
                        && (endDate == null || !c.after(endDate));
            }).toList();
        }

        Comparator<TestOrder> comparator;
        switch (sortBy) {
            case "orderCode" -> comparator = Comparator.comparing(TestOrder::getOrderCode,
                    Comparator.nullsLast(String::compareToIgnoreCase));

            case "patientCode" -> comparator = Comparator.comparing(TestOrder::getPatientCode,
                    Comparator.nullsLast(String::compareToIgnoreCase));

            case "patientName" -> comparator = Comparator.comparing(TestOrder::getPatientName,
                    Comparator.nullsLast(String::compareToIgnoreCase));

            case "status" -> comparator = Comparator.comparing(TestOrder::getStatus,
                    Comparator.nullsLast(String::compareToIgnoreCase));

            case "createdAt" ->
                comparator = Comparator.comparing(TestOrder::getCreatedAt, Comparator.nullsLast(Date::compareTo));
            default ->
                comparator = Comparator.comparing(TestOrder::getCreatedAt, Comparator.nullsLast(Date::compareTo));
        }

        if ("desc".equalsIgnoreCase(sortOrder))
            comparator = comparator.reversed();
        orders = orders.stream().sorted(comparator).toList();

        if (orders.isEmpty()) {

        }

        int start = Math.min((page - 1) * limit, orders.size());
        int end = Math.min(start + limit, orders.size());
        List<TestOrder> paged = orders.subList(start, end);

        List<TestOrderOutputDTO> dtoList = paged.stream()
                .map(order -> {
                    PatientSummaryDTO livePatient = null;
                    try {

                        livePatient = patientServiceClient.getPatientByCode(order.getPatientCode())
                                .orElse(null);
                    } catch (RuntimeException ex) {

                        System.err.println(
                                "Error fetching live data for order " + order.getOrderCode() + ": " + ex.getMessage());

                        livePatient = null;
                    }

                    return mapToOutputDTO(order, livePatient);
                })
                .toList();

        Pageable pageable = PageRequest.of(page - 1, limit);
        return new PageImpl<>(dtoList, pageable, orders.size());
    }

    public TestOrderOutputDTO getDetailedTestOrder(String id, String userId) {

        TestOrder order = testOrderRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Test Order not found or already deleted."));

        auditService.recordAccess("testorder", userId, "view detail",
                "User viewed detail of order: " + order.getOrderCode());

        PatientSummaryDTO livePatient = patientServiceClient.getPatientByCode(order.getPatientCode())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Patient record associated with this order was not found."));

        

        TestOrderOutputDTO output = mapToOutputDTO(order, livePatient);

        return output;
    }

    public TestOrderOutputDTO modifyTestOrder(String id, TestOrderUpdateDTO dto, String userId) {

        TestOrder order = testOrderRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Test Order not found."));

        Map<String, String> errors = new HashMap<>();
        List<String> changedFields = new ArrayList<>();

        if (dto.getPatientName() != null) {
            String newName = dto.getPatientName().trim();

            if (newName.isEmpty()) {
                errors.put("patientName", "Patient name cannot be empty when provided for update.");
            }

            else if (!Objects.equals(newName, order.getPatientName())) {

                order.setPatientName(newName);
                changedFields.add("patientName");
            }
        }

        if (dto.getDateOfBirth() != null && !Objects.equals(dto.getDateOfBirth(), order.getDateOfBirth())) {

            LocalDate dobNew = dto.getDateOfBirth().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

            if (dobNew.isAfter(LocalDate.now())) {
                errors.put("dateOfBirth", "Date of birth cannot be in the future.");
            }

            if (!errors.containsKey("dateOfBirth")) {

                long newAge = ChronoUnit.YEARS.between(dobNew, LocalDate.now());

                order.setDateOfBirth(dto.getDateOfBirth());
                order.setAge((int) newAge);

                changedFields.add("dateOfBirth");
                changedFields.add("age");
            }
        }

        // Gender
        if (dto.getGender() != null && !Objects.equals(dto.getGender(), order.getGender())) {
            order.setGender(dto.getGender());
            changedFields.add("gender");
        }

        // Status
        if (dto.getStatus() != null && !Objects.equals(dto.getStatus(), order.getStatus())) {
            if (!VALID_STATUSES.contains(dto.getStatus())) {
                errors.put("status", "Invalid status. Must be one of: " + VALID_STATUSES);
            }

            else if (order.getStatus().equals("Completed") && !dto.getStatus().equals("Completed")) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Cannot revert status of a completed order.");
            }

            else {
                order.setStatus(dto.getStatus());
                changedFields.add("status");

                // Nếu chuyển sang Completed, set RunAt/RunBy
                if ("Completed".equals(dto.getStatus())) {
                    order.setRunAt(new Date());
                    order.setRunBy(userId);
                    changedFields.add("runAt");
                    changedFields.add("runBy");
                }
            }
        }

        // Test Types
        if (dto.getTestTypes() != null && !Objects.equals(dto.getTestTypes(), order.getTestTypes())) {
            order.setTestTypes(dto.getTestTypes());
            changedFields.add("testTypes");
        }

        if (dto.getCommentToAdd() != null && !dto.getCommentToAdd().isBlank()) {
            if (order.getComment() == null)
                order.setComment(new ArrayList<>());
            order.getComment().add(dto.getCommentToAdd());
            changedFields.add("comment");
        }

        if (!errors.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, errors.toString());
        }

        if (changedFields.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No changes detected in request.");
        }

        if (dto.getMedicalRecordCode() != null) {
            String newMrCode = dto.getMedicalRecordCode().trim();

            if (newMrCode.isEmpty()) {
                errors.put("medicalRecordCode", "Medical Record Code cannot be empty.");
            }

            else if (!errors.containsKey("medicalRecordCode")
                    && !Objects.equals(newMrCode, order.getMedicalRecordCode())) {
                order.setMedicalRecordCode(newMrCode);
                changedFields.add("medicalRecordCode");
            }
        }

        order.setUpdatedBy(userId);
        order.setUpdatedAt(new Date());

        TestOrder.UpdateHistory history = new TestOrder.UpdateHistory();
        history.setUpdatedBy(userId);
        history.setUpdatedAt(order.getUpdatedAt());
        history.setChangedFields(changedFields);

        if (order.getUpdateHistory() == null)
            order.setUpdateHistory(new ArrayList<>());
        order.getUpdateHistory().add(history);

        TestOrder savedOrder = testOrderRepository.save(order);

        PatientSummaryDTO livePatient = patientServiceClient.getPatientByCode(order.getPatientCode())
                .orElse(null);

        auditService.recordAccess("testorder", userId, "modify",
                "Modified fields: " + String.join(", ", changedFields) + " for order: " + order.getOrderCode());

        return mapToOutputDTO(savedOrder, livePatient);
    }

    public void deleteTestOrder(String id, String userId) {

        TestOrder order = testOrderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Test Order not found."));

        if (order.getIsDeleted()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Test Order is already deleted.");
        }

        order.setIsDeleted(true);
        order.setDeletedAt(new Date());
        order.setDeletedBy(userId);
        order.setUpdatedAt(new Date());

        TestOrder.UpdateHistory history = new TestOrder.UpdateHistory();
        history.setUpdatedBy(userId);
        history.setUpdatedAt(order.getUpdatedAt());
        history.setChangedFields(List.of("isDeleted"));

        if (order.getUpdateHistory() == null)
            order.setUpdateHistory(new ArrayList<>());
        order.getUpdateHistory().add(history);

        testOrderRepository.save(order);

        auditService.recordAccess("testorder", userId, "delete",
                "Soft deleted Test Order: " + order.getOrderCode());
    }

    public TestOrderOutputDTO reviewResults(String orderId, TestResultReviewDTO dto, String userId) {

        TestOrder order = testOrderRepository.findByIdAndIsDeletedFalse(orderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Test Order not found."));

        if (order.getIsDeleted() || !order.getStatus().equals("Completed")) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Order must be in 'Completed' status to be reviewed.");
        }

        List<String> orderAuditLog = new ArrayList<>(); // Đổi tên biến để tránh nhầm lẫn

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
                                    result.getTestType(),
                                    result.getResultCode(),

                                  
                                    hasValueChange ? oldValue : "N/C",
                                    result.getValue(),

                                   
                                    hasInterpretationChange ? oldInterpretation : "N/C",
                                    result.getInterpretation()));

                 
                    result.setUpdatedBy(userId);
                    result.setUpdatedAt(new Date());

                    TestResult.UpdateHistory history = new TestResult.UpdateHistory();
                    history.setUpdatedBy(userId);
                    history.setChangedFields(resultChangedFields); 
                    if (result.getUpdateHistory() == null)
                        result.setUpdateHistory(new ArrayList<>());
                    result.getUpdateHistory().add(history);

                    testResultRepository.save(result); 
                }
            }
        }

        order.setStatus(dto.getReviewStatus());
        order.setUpdatedBy(userId);
        order.setUpdatedAt(new Date());
        testOrderRepository.save(order);

        auditService.recordAccess("test-order", userId, "review",
                "Order " + order.getOrderCode() + " status updated to " + dto.getReviewStatus() +
                        ". Adjustments count: " + orderAuditLog.size());

        PatientSummaryDTO livePatient = patientServiceClient.getPatientByCode(order.getPatientCode()).orElse(null);
        return mapToOutputDTO(order, livePatient);
    }

    public TestOrderOutputDTO aiReviewResults(String orderId) {
        TestOrder order = testOrderRepository.findByIdAndIsDeletedFalse(orderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Test Order not found."));

        if (order.getIsDeleted() || !order.getStatus().equals("Completed")) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Order must be in 'Completed' status to initiate AI review.");
        }

        List<String> orderAuditLog = new ArrayList<>();

        List<TestResult> resultsToReview = testResultRepository.findAllById(order.getTestResultIds());

        for (TestResult result : resultsToReview) {
            

            try {
                double value = Double.parseDouble(result.getValue());
                String newValue = String.format("%.1f", value); 
         
                if (!result.getValue().equals(newValue)) {
                    String oldValue = result.getValue();
                    String oldInterpretation = result.getInterpretation();
                    List<String> resultChangedFields = new ArrayList<>();

               
                    result.setValue(newValue);
                    result.setInterpretation(oldInterpretation + " (AI Normalized)");
                    result.setUpdatedBy(AI_REVIEW_USER);
                    result.setUpdatedAt(new Date());
                    
                    resultChangedFields.add("value");
                    resultChangedFields.add("interpretation");

             
                    TestResult.UpdateHistory history = new TestResult.UpdateHistory();
                    history.setUpdatedBy(AI_REVIEW_USER);
                    history.setChangedFields(resultChangedFields);
                    if (result.getUpdateHistory() == null) result.setUpdateHistory(new ArrayList<>());
                    result.getUpdateHistory().add(history);

                    testResultRepository.save(result);

                
                    orderAuditLog.add(String.format("AI adjusted Result %s: Value (%s -> %s).",
                                    result.getResultCode(), oldValue, newValue));
                }
            } catch (NumberFormatException e) {
               
            }
        }
        
        String newStatus = "AI Reviewed";
        order.setStatus(newStatus);
        order.setUpdatedBy(AI_REVIEW_USER);
        order.setUpdatedAt(new Date());
        testOrderRepository.save(order);


        String auditDetail = "AI Engine reviewed order " + order.getOrderCode() + 
                             ". Status set to " + newStatus + 
                             ". Adjustments made: " + orderAuditLog.size();
        
        auditService.recordAccess("test-order", AI_REVIEW_USER, "ai_review", auditDetail);

        PatientSummaryDTO livePatient = patientServiceClient.getPatientByCode(order.getPatientCode()).orElse(null);
        return mapToOutputDTO(order, livePatient);
        
    }
    
}