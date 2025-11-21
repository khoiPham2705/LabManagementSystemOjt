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
import com.labmanagement.testorder.dto.TestResultReviewDTO;
import com.labmanagement.testorder.dto.MedicalRecordDetailsDTO;
import com.labmanagement.testorder.dto.PatientSummaryDTO;
import com.labmanagement.testorder.model.TestResult;
import com.labmanagement.testorder.dto.CommentCreateDTO;
import com.labmanagement.testorder.dto.CommentUpdateDTO;
import com.labmanagement.testorder.service.Hl7ParserService;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.Objects;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.core.KafkaTemplate;

import jakarta.annotation.PostConstruct;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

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

@Service
public class TestOrderService {

    private final TestOrderRepository testOrderRepository;
    private final PatientServiceClient patientServiceClient;
    private final TestResultRepository testResultRepository;
    private final AuditService auditService;
    private final ReportService reportService;
    private final TestResultService testResultService;
    private final Hl7ParserService hl7ParserService;
    private final KafkaTemplate<String, String> kafkaTemplate;

    private static final List<String> VALID_STATUSES = List.of("Pending", "Processing", "Completed", "Cancelled",
            "Reviewed", "AI Reviewed");

    public TestOrderService(TestOrderRepository testOrderRepository,
            PatientServiceClient patientServiceClient,
            TestResultRepository testResultRepository,
            AuditService auditService,
            ReportService reportService,
            TestResultService testResultService,
            Hl7ParserService hl7ParserService,
            KafkaTemplate<String, String> kafkaTemplate) {
        this.testOrderRepository = testOrderRepository;
        this.patientServiceClient = patientServiceClient;
        this.testResultRepository = testResultRepository;
        this.auditService = auditService;
        this.reportService = reportService;
        this.testResultService = testResultService;
        this.hl7ParserService = hl7ParserService;
        this.kafkaTemplate = kafkaTemplate;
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

        List<TestResult> actualResults = (order.getTestResultIds() == null || order.getTestResultIds().isEmpty())
        ? Collections.emptyList()
        : testResultRepository.findAllById(order.getTestResultIds());

        List<TestProcessDetailDTO> processDetails = new ArrayList<>();

        if (order.getTestTypes() != null) {
            for (String requiredTest : order.getTestTypes()) {
                
                // Tìm xem test này đã có kết quả chưa?
                Optional<TestResult> match = actualResults.stream()
                        .filter(r -> r.getTestType().equalsIgnoreCase(requiredTest))
                        .max(Comparator.comparing(TestResult::getCreatedAt));

                if (match.isPresent()) {
                    // === TRƯỜNG HỢP: ĐÃ CÓ KẾT QUẢ ===
                    TestResult res = match.get();
                    processDetails.add(TestProcessDetailDTO.builder()
                            .testType(requiredTest)
                            .status("Completed")
                            .orderCode(order.getOrderCode())
                            .createdAt(order.getCreatedAt()) // Vẫn hiện ngày tạo
                            .createdBy(order.getCreatedBy())
                            
                            // Dữ liệu kết quả
                            .resultId(res.getId())
                            .value(res.getValue())
                            .unitOfMeasure(res.getUnitOfMeasure())
                            .referenceRange(res.getReferenceRange())
                            .flag(res.getFlag())
                            .instrumentName(res.getInstrumentUsed())
                            .runAt(res.getProcessedAt()) // Hoặc order.getRunAt()
                            .runBy(order.getRunBy())
                            .build());
                } else {
                    // === TRƯỜNG HỢP: CHƯA CÓ KẾT QUẢ (PENDING) ===
                    processDetails.add(TestProcessDetailDTO.builder()
                            .testType(requiredTest)
                            .status("Pending")
                            .orderCode(order.getOrderCode())
                            .createdAt(order.getCreatedAt())
                            .createdBy(order.getCreatedBy())
                            
                            // Các trường kết quả để null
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

    public TestOrderOutputDTO reviewOrderWithHl7(String orderId, String rawPayload, String userId, String newStatus) {

        TestOrder order = testOrderRepository.findByIdAndIsDeletedFalse(orderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Test Order not found."));

        if (!List.of("Completed", "Reviewed", "AI Reviewed").contains(order.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Order must be in 'Completed', 'Reviewed', or 'AI Reviewed' status to be corrected.");
        }

        String codeFromHl7;
        try {
            codeFromHl7 = hl7ParserService.extractOrderCode(rawPayload);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Could not extract Order Code from new HL7.", e);
        }

        if (!codeFromHl7.equals(order.getOrderCode())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    String.format("HL7 mismatch. Order is %s, but HL7 payload is for %s.", order.getOrderCode(),
                            codeFromHl7));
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

        List<String> oldResultIds = order.getTestResultIds() != null ? new ArrayList<>(order.getTestResultIds())
                : new ArrayList<>();

        if (!oldResultIds.isEmpty()) {
            testResultRepository.deleteAllById(oldResultIds);
        }

        List<String> newResultIds = new ArrayList<>();
        for (TestResultInputDTO dto : newResultDTOs) {
            dto.setOrderCode(order.getOrderCode());

            TestResult savedResult = testResultService.saveNewResult(dto, userId, order);
            newResultIds.add(savedResult.getId());
        }

        order.setTestResultIds(newResultIds);
        order.setStatus(newStatus);
        order.setUpdatedBy(userId);
        order.setUpdatedAt(new Date());

        TestOrder.UpdateHistory history = new TestOrder.UpdateHistory();
        history.setUpdatedBy(userId);
        history.setUpdatedAt(order.getUpdatedAt());
        history.setChangedFields(List.of("status", "testResultIds_corrected"));
        if (order.getUpdateHistory() == null)
            order.setUpdateHistory(new ArrayList<>());
        order.getUpdateHistory().add(history);

        TestOrder savedOrder = testOrderRepository.save(order);

        auditService.recordAccess("test-order-review", userId, "review_with_hl7",
                String.format("Order %s corrected with new HL7. Deleted %d old results, added %d new results.",
                        order.getOrderCode(), oldResultIds.size(), newResultIds.size()));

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

        auditService.recordAccess("test-order-comment", userId, "add_comment",
                String.format("Added comment %s to Order %s. (Parent: %s)",
                        newComment.getCommentId(), order.getOrderCode(), newComment.getParentId()));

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

        auditService.recordAccess("test-order-comment", userId, "modify_comment",
                String.format("Modified comment %s on Order %s. New message: '%s'",
                        commentId, order.getOrderCode(), newMessage));

        PatientSummaryDTO livePatient = patientServiceClient.getPatientByCode(order.getPatientCode()).orElse(null);
        return mapToOutputDTO(order, livePatient);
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

            auditService.recordAccess("test-order-comment", userId, "delete_comment",
                    String.format("Deleted comment %s (Message: '%s') and %d replies from Order %s.",
                            commentId, commentToDelete.getMessage(), commentsToRemove.size() - 1,
                            order.getOrderCode()));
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

        auditService.recordAccess("test-order-report", userId, "export_excel_download",
                "User downloaded Excel export for " + orderIdsToExport.size() + " orders.");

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
            System.err.println("CRITICAL: Failed to send Kafka message for MR update (MRCode: " + medicalRecordCode + "): " + e.getMessage());
        }
    }

}