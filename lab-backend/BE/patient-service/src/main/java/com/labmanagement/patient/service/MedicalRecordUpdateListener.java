package com.labmanagement.patient.service;

import com.labmanagement.patient.model.MedicalRecord;
import com.labmanagement.patient.repository.MedicalRecordRepository;
import com.labmanagement.patient.dto.MedicalRecordEventPayload;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.kafka.annotation.KafkaListener;

import java.util.ArrayList;
import java.util.Map;

@Component
public class MedicalRecordUpdateListener {

    private final MedicalRecordRepository medicalRecordRepository;
    private final ObjectMapper objectMapper;

    public MedicalRecordUpdateListener(MedicalRecordRepository medicalRecordRepository, ObjectMapper objectMapper) {
        this.medicalRecordRepository = medicalRecordRepository;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "MEDICAL_RECORD_UPDATE_TOPIC", groupId = "mr-processor-group")
    @Transactional
    public void handleTestResultProcessedEvent(String messageJson) {

        String mrCode = null;
        String newResultId = null;

        try {

            MedicalRecordEventPayload eventPayload = objectMapper.readValue(messageJson,
                    MedicalRecordEventPayload.class);

            mrCode = eventPayload.getMedicalRecordCode();
            newResultId = eventPayload.getNewResultId();

            if (mrCode == null || newResultId == null) {
                System.err
                        .println("ERROR: Cannot process Kafka Event: Missing MR Code or Result ID in payload. Payload: "
                                + messageJson);
                return;
            }

            MedicalRecord record = medicalRecordRepository.findByMedicalRecordCodeAndIsDeletedFalse(mrCode)
                    .orElse(null);

            if (record != null) {

                if (record.getTestResultIds() == null) {
                    record.setTestResultIds(new ArrayList<>());
                }

                if (!record.getTestResultIds().contains(newResultId)) {
                    record.getTestResultIds().add(newResultId);
                }

                medicalRecordRepository.save(record);

                System.out.println("SUCCESS: Medical Record " + mrCode + " updated with new Result ID: " + newResultId);
            } else {

                System.err.println("WARNING: Medical Record not found for code: " + mrCode + ". Update aborted.");
            }
        } catch (Exception e) {

            System.err.println("CRITICAL KAFKA ERROR: Failed to process payload. Error: " + e.getMessage());
        }
    }

    @KafkaListener(topics = "TEST_ORDER_UPDATE_TOPIC", groupId = "mr-processor-group") 
    @Transactional
    public void handleTestOrderCreatedEvent(String messageJson) {

        String mrCode = null;
        String newOrderId = null;

        try {

            Map<String, String> eventPayload = objectMapper.readValue(messageJson, Map.class);

            mrCode = eventPayload.get("medicalRecordCode");
            newOrderId = eventPayload.get("newTestOrderId");

            if (mrCode == null || newOrderId == null) {
                System.err.println("ERROR: Payload missing data: " + messageJson);
                return;
            }

            MedicalRecord record = medicalRecordRepository.findByMedicalRecordCodeAndIsDeletedFalse(mrCode)
                    .orElse(null);

            if (record != null) {

                if (record.getTestOrderIds() == null) {
                    record.setTestOrderIds(new ArrayList<>());
                }

                if (!record.getTestOrderIds().contains(newOrderId)) {
                    record.getTestOrderIds().add(newOrderId);

                    medicalRecordRepository.save(record);
                    System.out.println("SUCCESS: Linked Order " + newOrderId + " to MR " + mrCode);
                }

            } else {
                System.err.println("WARNING: Medical Record not found: " + mrCode);
            }
        } catch (Exception e) {
            System.err.println("CRITICAL ERROR: " + e.getMessage());
        }
    }
}
