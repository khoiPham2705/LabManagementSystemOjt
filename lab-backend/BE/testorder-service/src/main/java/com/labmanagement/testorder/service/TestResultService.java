package com.labmanagement.testorder.service;

import com.labmanagement.testorder.model.RawResultQueue;
import com.labmanagement.testorder.model.TestOrder;
import com.labmanagement.testorder.model.TestResult;
import com.labmanagement.testorder.dto.TestOrderInputDTO;
import com.labmanagement.testorder.dto.TestResultInputDTO;

import com.labmanagement.testorder.repository.TestResultRepository;

import jakarta.annotation.PostConstruct;

import com.labmanagement.testorder.repository.RawResultQueueRepository;
import com.labmanagement.testorder.repository.TestOrderRepository;
import com.labmanagement.testorder.dto.TestResultOutputDTO;

import org.bouncycastle.util.test.Test;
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
public class TestResultService {
    private final TestResultRepository testResultRepository;
    private final TestOrderRepository testOrderRepository;
    private final RawResultQueueRepository rawResultQueueRepository;

    @Autowired
    private AuditService auditService;

    public TestResultService(TestResultRepository testResultRepository, TestOrderRepository testOrderRepository,
            AuditService auditService, RawResultQueueRepository rawResultQueueRepository) {
        this.testResultRepository = testResultRepository;
        this.testOrderRepository = testOrderRepository;
        this.auditService = auditService;
        this.rawResultQueueRepository = rawResultQueueRepository;
    }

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
        return TestResultOutputDTO.builder()
                .id(result.getId())
                .resultCode(result.getResultCode())
                .orderCode(result.getOrderCode())
                .testType(result.getTestType())
                .value(result.getValue())
                .referenceRange(result.getReferenceRange())
                .interpretation(result.getInterpretation())
                .instrumentUsed(result.getInstrumentUsed())
                .reagentBatch(result.getReagentBatch())
                .reagentLot(result.getReagentLot())
                .createdBy(result.getCreatedBy())
                .createdAt(result.getCreatedAt())
                .build();
    }

    public TestResultOutputDTO processAndSaveResult(TestResultInputDTO dto, String userId) {

        // 1. Kiểm tra Order tồn tại
        TestOrder order = testOrderRepository.findByOrderCodeAndIsDeletedFalse(dto.getOrderCode())
                .orElseThrow(
                        () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Associated Test Order not found."));

        // 2. Map DTO to Entity
        TestResult result = new TestResult();

        List<String> requiredTestTypes = order.getTestTypes();

        // Kiểm tra nếu testType của kết quả gửi đến KHÔNG nằm trong danh sách yêu cầu
        if (requiredTestTypes == null || !requiredTestTypes.contains(dto.getTestType())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    String.format("The test type '%s' was not requested for Order %s.",
                            dto.getTestType(), dto.getOrderCode()));
        }

        result.setResultCode(generateNextResultCode());
        result.setOrderCode(dto.getOrderCode());
        result.setTestType(dto.getTestType());
        result.setValue(dto.getValue());
        result.setReferenceRange(dto.getReferenceRange());
        result.setInterpretation(dto.getInterpretation());
        result.setInstrumentUsed(dto.getInstrumentUsed());
        result.setReagentBatch(dto.getReagentBatch());
        result.setReagentLot(dto.getReagentLot());
        result.setRawPayload(dto.getRawPayload());
        result.setProcessedAt(new Date());
        result.setCreatedBy(userId);
        result.setCreatedAt(new Date());

        TestResult savedResult = testResultRepository.save(result);

        // 3. CẬP NHẬT TEST ORDER VỚI ID KẾT QUẢ MỚI (FIXED LOGIC)
        if (order.getTestResultIds() == null) {
            order.setTestResultIds(new ArrayList<>());
        }
        order.getTestResultIds().add(savedResult.getId());

        // Cập nhật trạng thái Order (nếu Pending, chuyển sang Processing)
        if (order.getStatus().equals("Pending")) {
            order.setStatus("Processing");
        }
        testOrderRepository.save(order);

        checkOrderCompletion(order);

        // 4. Audit
        auditService.recordAccess("test-result", userId, "add",
                "Processed and saved new result line: " + savedResult.getResultCode() +
                        " linked to Order: " + order.getOrderCode());

        return mapToOutputDTO(savedResult);
    }

    @PostConstruct
    public void processQueuedMessages() {

        List<String> statusesToProcess = List.of("PENDING", "FAILED");
        List<RawResultQueue> messagesToProcess = rawResultQueueRepository.findByStatusIn(statusesToProcess);

        System.out.println("Processing " + messagesToProcess.size() + " messages from the recovery queue...");

        for (RawResultQueue rawMessage : messagesToProcess) {
            try {

                TestResultInputDTO dto = new TestResultInputDTO();

                rawMessage.setStatus("PROCESSED");
                rawMessage.setProcessedAttemptAt(new Date());

            } catch (Exception e) {

                rawMessage.setStatus("QUARANTINED");
                rawMessage.setErrorMessage(e.getMessage());
                rawMessage.setProcessedAttemptAt(new Date());
                System.err.println("Failed to process message " + rawMessage.getId() + ": " + e.getMessage());
            } finally {

                rawResultQueueRepository.save(rawMessage);
            }
        }
    }

    public void checkOrderCompletion(TestOrder order) {

        // 1. Lấy tổng số loại xét nghiệm được yêu cầu (N)
        int requiredCount = order.getTestTypes().size();

        // 2. Lấy số lượng kết quả đã lưu thành công (M)
        // Trường testResultIds trong Order chứa ID của các TestResult đã lưu.
        int savedResultCount = order.getTestResultIds() != null ? order.getTestResultIds().size() : 0;

        // 3. So sánh: M == N VÀ Trạng thái không phải là CANCELLED
        if (savedResultCount >= requiredCount && !order.getStatus().equals("Cancelled")) {

            // 💡 LƯU Ý: Nếu M > N, có lỗi trong luồng HL7

            order.setStatus("Completed");
            order.setCompletedAt(new Date()); // Ghi lại thời gian hoàn thành
            testOrderRepository.save(order);

            // Ghi log sự kiện quan trọng này
            auditService.recordAccess("test-order", "SYSTEM", "complete",
                    "All results received for Order: " + order.getOrderCode());
        }
    }

}
