package com.labmanagement.testorder.service;

import com.labmanagement.testorder.model.RawResultQueue;
import com.labmanagement.testorder.model.TestOrder;
import com.labmanagement.testorder.model.TestResult;
import com.labmanagement.testorder.dto.TestResultInputDTO;

import com.labmanagement.testorder.repository.TestResultRepository;

import jakarta.annotation.PostConstruct;

import com.labmanagement.testorder.repository.RawResultQueueRepository;
import com.labmanagement.testorder.repository.TestOrderRepository;
import com.labmanagement.testorder.dto.TestResultOutputDTO;


import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;





import java.util.Date;
import java.util.List;
import java.util.ArrayList;
import java.util.Optional;

@Service
public class TestResultService {
    private final TestResultRepository testResultRepository;
    private final TestOrderRepository testOrderRepository;
    private final RawResultQueueRepository rawResultQueueRepository;


    public TestResultService(TestResultRepository testResultRepository, TestOrderRepository testOrderRepository, RawResultQueueRepository rawResultQueueRepository) {
        this.testResultRepository = testResultRepository;
        this.testOrderRepository = testOrderRepository;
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

   
        TestOrder order = testOrderRepository.findByOrderCodeAndIsDeletedFalse(dto.getOrderCode())
                .orElseThrow(
                        () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Associated Test Order not found."));

  
        TestResult result = new TestResult();

        List<String> requiredTestTypes = order.getTestTypes();

   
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


        if (order.getTestResultIds() == null) {
            order.setTestResultIds(new ArrayList<>());
        }
        order.getTestResultIds().add(savedResult.getId());


        if (order.getStatus().equals("Pending")) {
            order.setStatus("Processing");
        }
        testOrderRepository.save(order);

        checkOrderCompletion(order);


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

     
        int requiredCount = order.getTestTypes().size();

        int savedResultCount = order.getTestResultIds() != null ? order.getTestResultIds().size() : 0;

        if (savedResultCount >= requiredCount && !order.getStatus().equals("Cancelled")) {

       

            order.setStatus("Completed");
            order.setCompletedAt(new Date()); 
            testOrderRepository.save(order);

    
     
        }
    }

}
