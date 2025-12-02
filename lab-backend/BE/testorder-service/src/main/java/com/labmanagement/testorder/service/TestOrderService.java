package com.labmanagement.testorder.service;

import com.labmanagement.testorder.model.RawResultQueue;
import com.labmanagement.testorder.model.TestOrder;
import com.labmanagement.testorder.model.TestOrder.CommentEntry;
import com.labmanagement.testorder.repository.TestOrderRepository;
import com.labmanagement.testorder.repository.TestResultRepository;
import com.labmanagement.testorder.dto.TestOrderInputDTO;
import com.labmanagement.testorder.dto.TestOrderOutputDTO;
import com.labmanagement.testorder.dto.TestOrderUpdateDTO;
import com.labmanagement.testorder.dto.TestProcessDetailDTO;
import com.labmanagement.testorder.dto.TestResultAdjustmentDTO;
import com.labmanagement.testorder.dto.TestResultInputDTO;
import com.labmanagement.testorder.dto.TestResultOutputDTO;
import com.labmanagement.testorder.dto.TestResultReviewDTO;
import com.labmanagement.testorder.dto.MedicalRecordDetailsDTO;
import com.labmanagement.testorder.dto.PatientSummaryDTO;
import com.labmanagement.testorder.model.TestResult;
import com.labmanagement.testorder.dto.CommentCreateDTO;
import com.labmanagement.testorder.dto.CommentUpdateDTO;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.Objects;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.core.KafkaTemplate;

import java.util.HashMap;
import java.util.Map;
import java.util.Date;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Optional;
import java.util.Comparator;
import org.springframework.data.domain.Sort;

@Service
@Transactional
public class TestOrderService {

    private final TestOrderRepository testOrderRepository;
    private final PatientServiceClient patientServiceClient;
    private final TestResultRepository testResultRepository;
    private final ReportService reportService;
    private final TestResultService testResultService;
    private final Hl7ParserService hl7ParserService;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final EmailService emailService;
    private final GeminiServiceClient geminiService;

    private static final List<String> VALID_STATUSES = List.of("Pending", "Processing", "Completed", "Cancelled",
            "Reviewed", "AI Reviewed");

    public TestOrderService(TestOrderRepository testOrderRepository,
            PatientServiceClient patientServiceClient,
            TestResultRepository testResultRepository,
            ReportService reportService,
            TestResultService testResultService,
            Hl7ParserService hl7ParserService,
            KafkaTemplate<String, String> kafkaTemplate,
            EmailService emailService,
            GeminiServiceClient geminiService) {
        this.testOrderRepository = testOrderRepository;
        this.patientServiceClient = patientServiceClient;
        this.testResultRepository = testResultRepository;
        this.reportService = reportService;
        this.testResultService = testResultService;
        this.hl7ParserService = hl7ParserService;
        this.kafkaTemplate = kafkaTemplate;
        this.emailService = emailService;
        this.geminiService = geminiService;
    }

    private final ObjectMapper objectMapper = new ObjectMapper();

    private static final String MR_UPDATE_TOPIC = "TEST_ORDER_UPDATE_TOPIC";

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

    }

    public String generateNextOrderCode() {
        Optional<TestOrder> latest = testOrderRepository.findTopByOrderByOrderCodeDesc();
        String prefix = "ORD-";
        int nextNumber = 1;
        if (latest.isPresent() && latest.get().getOrderCode() != null) {
            String code = latest.get().getOrderCode();
            if (code.startsWith(prefix)) {
                try {
                    String numberPart = code.substring(prefix.length());
                    nextNumber = Integer.parseInt(numberPart) + 1;
                } catch (NumberFormatException ignored) {

                }
            }
        }
        return String.format("%s%04d", prefix, nextNumber);
    }

    // =========================================================================

    public TestOrderOutputDTO mapToOutputDTO(TestOrder order, PatientSummaryDTO livePatientData) {

        String phone = livePatientData != null ? livePatientData.getPhone() : null;
        String email = livePatientData != null ? livePatientData.getEmail() : null;

        List<TestResult> actualResults = (order.getTestResultIds() == null || order.getTestResultIds().isEmpty())
                ? Collections.emptyList()
                : testResultRepository.findAllById(order.getTestResultIds());

        List<TestProcessDetailDTO> processDetails = new ArrayList<>();

        if (order.getTestTypes() != null) {
            for (String requiredTest : order.getTestTypes()) {

                
                Optional<TestResult> match = actualResults.stream()
                        .filter(r -> r.getTestType().equalsIgnoreCase(requiredTest))
                        .max(Comparator.comparing(TestResult::getCreatedAt));

                if (match.isPresent()) {
                   
                    TestResult res = match.get();
                    processDetails.add(TestProcessDetailDTO.builder()
                            
                            .testType(requiredTest)
                            .status("Completed")
                            .orderCode(order.getOrderCode())
                            .createdAt(order.getCreatedAt()) 
                            .createdBy(order.getCreatedBy())

                            
                            .resultId(res.getId())
                            .value(res.getValue())
                            .unitOfMeasure(res.getUnitOfMeasure())
                            .referenceRange(res.getReferenceRange())
                            .flag(res.getFlag())
                            .instrumentName(res.getInstrumentUsed())
                            .runAt(res.getProcessedAt()) 
                            .runBy(order.getRunBy())
                            .build());
                } else {
                   
                    processDetails.add(TestProcessDetailDTO.builder()
                            .testType(requiredTest)
                            .status("Pending")
                            .orderCode(order.getOrderCode())
                            .createdAt(order.getCreatedAt())
                            .createdBy(order.getCreatedBy())

                            
                            .value(null)
                            .flag(null)
                            .build());
                }
            }
        }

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

                .testDetails(processDetails)

                .comments(order.getComments())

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

        if (patientOpt.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "{patientCode=Patient not found}");
        }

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
        order.setRunBy(dto.getRunBy());
        order.setCreatedBy(userId);
        order.setCreatedAt(new Date());
        order.setIsDeleted(false);

        TestOrder savedOrder = testOrderRepository.save(order);

        publishMedicalRecordUpdateEvent(order.getMedicalRecordCode(), savedOrder.getId());

        return mapToOutputDTO(savedOrder, patient);
    }

    public Page<TestOrderOutputDTO> getAllTestOrder(
            String search, String sortBy, String sortOrder,
            Date startDate, Date endDate, int page, int limit, String userId) {

        Sort.Direction direction = "desc".equalsIgnoreCase(sortOrder) ? Sort.Direction.DESC : Sort.Direction.ASC;
        String sortField = (sortBy != null && !sortBy.isEmpty()) ? sortBy : "createdAt";
        Pageable pageable = PageRequest.of(page > 0 ? page - 1 : 0, limit, Sort.by(direction, sortField));

        Page<TestOrder> pageResult = testOrderRepository.findByIsDeletedFalse(pageable);

        List<TestOrderOutputDTO> dtoList = pageResult.getContent().stream()
                .filter(r -> !r.getIsDeleted())

                .map(order -> {
                    PatientSummaryDTO livePatient = null;
                    try {
                        livePatient = patientServiceClient.getPatientByCode(order.getPatientCode()).orElse(null);
                    } catch (Exception ex) {

                    }
                    return mapToOutputDTO(order, livePatient);
                })
                .toList();

        return new PageImpl<>(dtoList, pageable, pageResult.getTotalElements());
    }

    public TestOrderOutputDTO getDetailedTestOrder(String id, String userId) {

        TestOrder order = testOrderRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Test Order not found or already deleted."));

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

    }

    public TestOrderOutputDTO reviewOrderWithHl7(String orderId, String rawPayload, String userId, String newStatus) {

        TestOrder order = testOrderRepository.findByIdAndIsDeletedFalse(orderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Test Order not found."));

        if (!List.of("Completed", "Reviewed", "AI Reviewed", "Processing").contains(order.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Order status is not valid for review operation.");
        }

        String codeFromHl7;
        try {
            codeFromHl7 = hl7ParserService.extractOrderCode(rawPayload);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid HL7 content: " + e.getMessage());
        }

        if (!codeFromHl7.equals(order.getOrderCode())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    String.format("HL7 Order Code (%s) does not match the current Order (%s).",
                            codeFromHl7, order.getOrderCode()));
        }

        RawResultQueue tempQueueMessage = new RawResultQueue();
        tempQueueMessage.setRawPayload(rawPayload);
        tempQueueMessage.setOrderCode(order.getOrderCode());

        List<TestResultInputDTO> newResultDTOs;
        try {
            newResultDTOs = hl7ParserService.parseRawHl7Message(tempQueueMessage);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Failed to parse new HL7 payload: " + e.getMessage(), e);
        }

        List<String> updatedResultIds = new ArrayList<>(
                order.getTestResultIds() != null ? order.getTestResultIds() : new ArrayList<>());
        boolean hasChanges = false;

        for (TestResultInputDTO dto : newResultDTOs) {
            try {

                dto.setOrderCode(order.getOrderCode());

                TestResultOutputDTO savedResult = testResultService.processAndSaveResult(dto, userId);

                if (!updatedResultIds.contains(savedResult.getId())) {
                    updatedResultIds.add(savedResult.getId());
                }
                hasChanges = true;

            } catch (IllegalArgumentException e) {
                System.out.println("Review skip: " + e.getMessage());
            }
        }

        if (!hasChanges) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "No valid results found in HL7 to update (maybe Test Types didn't match Order).");
        }

        order.setStatus(newStatus);

        TestOrder.UpdateHistory history = new TestOrder.UpdateHistory();
        history.setUpdatedBy(userId);
        history.setUpdatedAt(new Date());
        history.setChangedFields(List.of("status", "results_reviewed_via_hl7"));

        if (order.getUpdateHistory() == null)
            order.setUpdateHistory(new ArrayList<>());
        order.getUpdateHistory().add(history);

        TestOrder savedOrder = testOrderRepository.save(order);

        PatientSummaryDTO livePatient = patientServiceClient.getPatientByCode(order.getPatientCode()).orElse(null);
        return mapToOutputDTO(savedOrder, livePatient);
    }

    public TestOrderOutputDTO addComment(String orderId, CommentCreateDTO dto, String userId) {
        TestOrder order = testOrderRepository.findByIdAndIsDeletedFalse(orderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Test Order not found."));

        if (order.getComments() == null) {
            order.setComments(new ArrayList<>());
        }

        CommentEntry newComment;

        if (dto.getParentId() != null && !dto.getParentId().isBlank()) {
            String parentId = dto.getParentId();

            boolean parentExists = order.getComments().stream()
                    .filter(Objects::nonNull)
                    .anyMatch(c -> c.getCommentId() != null && c.getCommentId().equals(parentId));

            if (!parentExists) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Parent comment not found in this order.");
            }

            newComment = new CommentEntry(dto.getMessage(), userId, parentId);
        }

        else {
            newComment = new CommentEntry(dto.getMessage(), userId);
        }

        order.getComments().add(newComment);
        testOrderRepository.save(order);

        PatientSummaryDTO livePatient = patientServiceClient.getPatientByCode(order.getPatientCode()).orElse(null);
        return mapToOutputDTO(order, livePatient);
    }

    public TestOrderOutputDTO modifyComment(String orderId, String commentId, CommentUpdateDTO dto, String userId) {
        TestOrder order = testOrderRepository.findByIdAndIsDeletedFalse(orderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Test Order not found."));

        CommentEntry commentToModify = order.getComments().stream()
                .filter(Objects::nonNull)
                .filter(c -> c.getCommentId() != null && c.getCommentId().equals(commentId))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Comment not found with ID: " + commentId));

        String newMessage = dto.getMessage();
        commentToModify.setMessage(newMessage);
        testOrderRepository.save(order);

        PatientSummaryDTO livePatient = patientServiceClient.getPatientByCode(order.getPatientCode()).orElse(null);
        return mapToOutputDTO(order, livePatient);
    }

    @Transactional
    public TestOrderOutputDTO reviewResultsManual(String orderId, TestResultReviewDTO dto, String userId) {

        TestOrder order = testOrderRepository.findByIdAndIsDeletedFalse(orderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Test Order not found."));

        if (!List.of("Completed", "Reviewed", "AI Reviewed", "Processing").contains(order.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Order is not ready for review (must be Completed/Processing).");
        }

        List<String> changedFields = new ArrayList<>();
        boolean dataChanged = false;

        if (dto.getAdjustments() != null && !dto.getAdjustments().isEmpty()) {

            List<TestResult> currentResults = (order.getTestResultIds() == null || order.getTestResultIds().isEmpty())
                    ? new ArrayList<>()
                    : testResultRepository.findAllById(order.getTestResultIds());

            for (TestResultAdjustmentDTO adj : dto.getAdjustments()) {

                Optional<TestResult> match = currentResults.stream()
                        .filter(r -> r.getId().equals(adj.getResultId()))
                        .findFirst();

                if (match.isPresent()) {
                    TestResult res = match.get();
                    boolean rowChanged = false;

                    if (adj.getNewValue() != null && !adj.getNewValue().equals(res.getValue())) {
                        res.setValue(adj.getNewValue());
                        rowChanged = true;
                    }

                    if (adj.getNewFlag() != null && !adj.getNewFlag().equals(res.getFlag())) {
                        res.setFlag(adj.getNewFlag());
                        rowChanged = true;
                    }

                    if (rowChanged) {
                        res.setUpdatedBy(userId);
                        res.setUpdatedAt(new Date());
                        testResultRepository.save(res);
                        dataChanged = true;
                    }
                }
            }

            if (dataChanged) {
                changedFields.add("manual_result_adjustment");
            }
        }

        String newStatus = "Reviewed";
        if (newStatus != null && !newStatus.equals(order.getStatus())) {

            if (!VALID_STATUSES.contains(newStatus)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid review status provided.");
            }

            order.setStatus(newStatus);
            changedFields.add("status");
        }
        TestOrder savedOrder = order;
        if (!changedFields.isEmpty()) {
            TestOrder.UpdateHistory history = new TestOrder.UpdateHistory();
            history.setUpdatedBy(userId);
            history.setUpdatedAt(new Date());
            history.setChangedFields(changedFields);

            if (order.getUpdateHistory() == null)
                order.setUpdateHistory(new ArrayList<>());
            order.getUpdateHistory().add(history);

            order.setUpdatedBy(userId);
            order.setUpdatedAt(new Date());
            savedOrder = testOrderRepository.save(order);
        }

        if ("Reviewed".equals(savedOrder.getStatus()) && !Boolean.TRUE.equals(savedOrder.getIsReportSent())) {
            try {
                emailReportToPatient(savedOrder.getId(), userId);
                savedOrder = testOrderRepository.findById(savedOrder.getId()).orElse(savedOrder);
                
            } catch (Exception e) {
                System.err.println("⚠️ Failed to auto-send email: " + e.getMessage());
            }
        }

        PatientSummaryDTO patient = patientServiceClient.getPatientByCode(order.getPatientCode()).orElse(null);
        return mapToOutputDTO(savedOrder, patient);
    }

    public void deleteComment(String orderId, String commentId, String userId) {
        TestOrder order = testOrderRepository.findByIdAndIsDeletedFalse(orderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Test Order not found."));

        CommentEntry commentToDelete = order.getComments().stream()
                .filter(Objects::nonNull)
                .filter(c -> c.getCommentId() != null && c.getCommentId().equals(commentId))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Comment not found with ID: " + commentId));

        List<CommentEntry> commentsToRemove = new ArrayList<>();
        commentsToRemove.add(commentToDelete);

        if (commentToDelete.getParentId() == null) {

            order.getComments().stream()
                    .filter(Objects::nonNull)
                    .filter(c -> c.getParentId() != null && commentId.equals(c.getParentId()))
                    .forEach(commentsToRemove::add);
        }

        boolean removed = order.getComments().removeAll(commentsToRemove);

        if (removed) {
            testOrderRepository.save(order);

        }
    }

    public boolean hasActiveTestOrders(String medicalRecordCode) {
        if (medicalRecordCode == null || medicalRecordCode.isBlank()) {
            return false;
        }
        return testOrderRepository.existsByMedicalRecordCodeAndStatusInAndIsDeletedFalse(
                medicalRecordCode, List.of("Pending", "Processing"));

    }

    public Map<String, Object> downloadExcelReport(String userId) {

        List<String> orderIdsToExport = new ArrayList<>();
        List<TestOrder> orders = testOrderRepository.findTop10ByIsDeletedFalseOrderByCreatedAtDesc();
        orders.forEach(order -> orderIdsToExport.add(order.getId()));

        byte[] excelBytes = reportService.generateExcelReportBytes(orderIdsToExport, userId);

        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String filename = "Test_Orders_Export_" + timestamp + ".xlsx";

        return Map.of(
                "filename", filename,
                "data", excelBytes);
    }

    /**
     * Xử lý logic và trả về dữ liệu PDF để tải về ngay (SRS 3.5.4.2)
     */
    public Map<String, Object> generatePdfReportForDownload(String orderId) {

        TestOrder order = testOrderRepository.findByIdAndIsDeletedFalse(orderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Test Order not found."));

        if (!List.of("Completed", "Reviewed", "AI Reviewed").contains(order.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Order must be Completed, Reviewed, or AI Reviewed to be printed.");
        }

        PatientSummaryDTO patient = patientServiceClient.getPatientByCode(order.getPatientCode())
                .orElseThrow(
                        () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Associated patient data not found."));

        byte[] pdfBytes = reportService.generatePdfReportBytes(order, patient);

        String patientNameSafe = order.getPatientName().replaceAll("[^a-zA-Z0-9]", "_");
        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String filename = "Detail-" + patientNameSafe + "-" + timestamp + ".pdf";

        return Map.of(
                "filename", filename,
                "data", pdfBytes);
    }

    private void publishMedicalRecordUpdateEvent(String medicalRecordCode, String newTestOrderId) {
        if (medicalRecordCode == null || medicalRecordCode.isBlank()) {
            return;
        }

        try {
            Map<String, String> eventPayload = new HashMap<>();
            eventPayload.put("medicalRecordCode", medicalRecordCode);
            eventPayload.put("newTestOrderId", newTestOrderId);

            String jsonPayload = objectMapper.writeValueAsString(eventPayload);

            kafkaTemplate.send(MR_UPDATE_TOPIC, medicalRecordCode, jsonPayload);

        } catch (Exception e) {
            System.err.println("CRITICAL: Failed to send Kafka message for MR update (MRCode: " + medicalRecordCode
                    + "): " + e.getMessage());
        }
    }

    @Transactional
    public void emailReportToPatient(String orderId, String userId) {
        
        // 1. Lấy thông tin Order
        TestOrder order = testOrderRepository.findByIdAndIsDeletedFalse(orderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Test Order not found."));

        if (!List.of("Completed", "Reviewed", "AI Reviewed").contains(order.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Order is not ready to be sent.");
        }

        if (Boolean.TRUE.equals(order.getIsReportSent())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, 
                "Report for this order has ALREADY been sent to patient on " + order.getReportSentAt());
        }

        // 2. Lấy thông tin Patient
        PatientSummaryDTO patient = patientServiceClient.getPatientByCode(order.getPatientCode())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Patient data not found."));

        // Validate Email
        if (patient.getEmail() == null || patient.getEmail().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Patient does not have an email address.");
        }

  
        byte[] pdfBytes = reportService.generatePdfReportBytes(order, patient);
        
        order.setIsReportSent(true);
        order.setReportSentAt(new Date());
        testOrderRepository.save(order);

        String patientNameSafe = order.getPatientName().replaceAll("[^a-zA-Z0-9]", "_");
        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String filename = "Detail-" + patientNameSafe + "-" + timestamp + ".pdf";

    
        String subject = "Test Results Notification - " + order.getPatientName() + " [" + order.getOrderCode() + "]";
        
        String body = "Dear " + order.getPatientName() + ",\n\n" +
                      "Please find the attached PDF file containing your medical test results.\n\n" +
                      "Medical Record Code: " + order.getMedicalRecordCode() + "\n" +
                      "Test Date: " + order.getCreatedAt() + "\n\n" +
                      "If you have any questions, please contact our support team.\n\n" +
                      "Best regards,\n" +
                      "Laboratory Department";

        // Send
        emailService.sendEmailWithAttachment(patient.getEmail(), subject, body, pdfBytes, filename);
        
    }

    @Transactional
    public TestOrderOutputDTO aiReviewResults(String orderId, String userId) {
        // 1. Lấy Order và Kết quả
        TestOrder order = testOrderRepository.findByIdAndIsDeletedFalse(orderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
        
        List<TestResult> results = testResultRepository.findAllById(order.getTestResultIds());
        PatientSummaryDTO patient = patientServiceClient.getPatientByCode(order.getPatientCode()).orElse(null);

        // 2. Xây dựng Prompt (Kịch bản cho AI)
        StringBuilder prompt = new StringBuilder();
        prompt.append("Act as a Senior Laboratory Doctor. Analyze the following blood test results for a ");
        prompt.append(order.getAge()).append(" year old ").append(order.getGender()).append(" patient.\n\n");
        
        prompt.append("Results:\n");
        for (TestResult r : results) {
            prompt.append("- ").append(r.getTestType()).append(": ")
                  .append(r.getValue()).append(" ").append(r.getUnitOfMeasure())
                  .append(" (Ref: ").append(r.getReferenceRange()).append(")");
            if (r.getFlag() != null && !r.getFlag().equals("N")) {
                prompt.append(" [FLAG: ").append(r.getFlag()).append("]");
            }
            prompt.append("\n");
        }
        
        prompt.append("\nProvide a short summary (max 100 words) of the patient's health status and any potential diagnosis based ONLY on these values. Start with 'AI Analysis:'.");

        // 3. Gọi Gemini
        String aiAnalysis = geminiService.analyzeTestResults(prompt.toString());

        // 4. Lưu kết quả phân tích (Ví dụ: Lưu vào Comment hoặc cập nhật trạng thái)
        CommentEntry aiComment = new CommentEntry(aiAnalysis, "SYSTEM_AI");
        if (order.getComments() == null) order.setComments(new ArrayList<>());
        order.getComments().add(aiComment);
        
        // Đổi trạng thái
        order.setStatus("AI Reviewed");
        
        // Update History
        TestOrder.UpdateHistory history = new TestOrder.UpdateHistory();
        history.setUpdatedBy(userId);
        history.setUpdatedAt(new Date());
        history.setChangedFields(List.of("status", "ai_analysis_added"));
        if (order.getUpdateHistory() == null) order.setUpdateHistory(new ArrayList<>());
        order.getUpdateHistory().add(history);

        TestOrder savedOrder = testOrderRepository.save(order);
        
        return mapToOutputDTO(savedOrder, patient);
    }

}