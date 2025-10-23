package com.labmanagement.testorder.service;

import com.labmanagement.testorder.model.TestOrder;
import com.labmanagement.testorder.repository.TestOrderRepository;
import com.labmanagement.testorder.dto.TestOrderInputDTO;
import com.labmanagement.testorder.dto.TestOrderOutputDTO;
import com.labmanagement.testorder.dto.TestOrderUpdateDTO;
import com.labmanagement.testorder.dto.PatientSummaryDTO;
import com.labmanagement.testorder.service.PatientServiceClient;
import com.labmanagement.testorder.service.AuditService;

import org.springframework.beans.factory.annotation.Autowired;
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
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.ArrayList;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.Comparator;

@Service
public class TestOrderService {

    private final TestOrderRepository testOrderRepository;
    private final PatientServiceClient patientServiceClient;

    @Autowired
    private AuditService auditService;

    private static final List<String> VALID_STATUSES = List.of("Pending", "Completed", "Cancelled");

    public TestOrderService(TestOrderRepository testOrderRepository, PatientServiceClient patientServiceClient) {
        this.testOrderRepository = testOrderRepository;
        this.patientServiceClient = patientServiceClient;
    }

    private void validateTestOrderInput(TestOrderInputDTO dto, Map<String, String> errors) {
        if (!patientServiceClient.getPatientByCode(dto.getPatientCode()).isPresent()) {
            errors.put("patientCode", "The patient code does not exist or is deleted.");
        }
        if (dto.getComment() != null) {
            if (dto.getComment().stream().anyMatch(String::isBlank)) {
                errors.put("comment", "Comments cannot contain empty or blank messages.");
            }
        }
        if (dto.getStatus() != null && !VALID_STATUSES.contains(dto.getStatus())) {
            errors.put("status", "Status must be one of: " + VALID_STATUSES);
        }
    }

    public String generateNextOrderCode() {
        Optional<TestOrder> latest = testOrderRepository.findTopByOrderByOrderCodeDesc();
        String prefix = "TO-";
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
                .patientName(order.getPatientName())
                .gender(order.getGender())
                .age(order.getAge())
                .dateOfBirth(order.getDateOfBirth())
                .status(order.getStatus())
                .testTypes(order.getTestTypes())
                .comment(order.getComment())

                .patientPhone(phone)
                .patientEmail(email)

                .createdBy(order.getCreatedBy())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .build();
    }

    public TestOrderOutputDTO createTestOrder(TestOrderInputDTO dto, String userId) {

        Map<String, String> errors = new HashMap<>();
        validateTestOrderInput(dto, errors);

        if (!errors.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, errors.toString());
        }

        Optional<PatientSummaryDTO> patientOpt = patientServiceClient.getPatientByCode(dto.getPatientCode());
        PatientSummaryDTO patient = patientOpt.get();

        LocalDate dob = patient.getDateOfBirth().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        long age = ChronoUnit.YEARS.between(dob, LocalDate.now());

        TestOrder order = new TestOrder();

        order.setOrderCode(generateNextOrderCode());
        order.setPatientCode(dto.getPatientCode());
        order.setPatientName(patient.getFullName());
        order.setDateOfBirth(patient.getDateOfBirth());
        order.setAge((int) age);
        order.setGender(patient.getGender());
        order.setTestTypes(dto.getTestTypes());
        order.setComment(dto.getComment() != null ? dto.getComment() : new ArrayList<>());
        order.setStatus(dto.getStatus() != null ? dto.getStatus() : "Pending");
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

        // 5. Pagination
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

        List<Object> testResults = new ArrayList<>();

        if ("Completed".equalsIgnoreCase(order.getStatus()) && order.getTestResultId() != null) {

            if (testResults.isEmpty()) {

                throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Test Order found but contains no corresponding test result data.");
            }
        }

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
}