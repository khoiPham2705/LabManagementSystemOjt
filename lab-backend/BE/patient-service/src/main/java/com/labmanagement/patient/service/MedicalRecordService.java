package com.labmanagement.patient.service;

import com.labmanagement.patient.dto.MedicalRecordDetailDTO;
import com.labmanagement.patient.dto.MedicalRecordInputDTO;
import com.labmanagement.patient.dto.MedicalRecordOutputDTO;
import com.labmanagement.patient.dto.MedicalRecordUpdateDTO;
import com.labmanagement.patient.dto.PatientSummaryDTO;
import com.labmanagement.patient.dto.TestResultDetailDTO;
import com.labmanagement.patient.dto.MedicalRecordSimpleDTO;

import com.labmanagement.patient.model.MedicalRecord;
import com.labmanagement.patient.model.Patient;
import com.labmanagement.patient.repository.MedicalRecordRepository;
import com.labmanagement.patient.repository.PatientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;

import java.time.ZoneId;
import java.time.LocalDate;


import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class MedicalRecordService {

    @Autowired
    private MedicalRecordRepository recordRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private AuditService auditService;

    @Autowired
    private TestOrderServiceClient testOrderServiceClient;

    // Create
    public MedicalRecordOutputDTO createRecord(MedicalRecordInputDTO dto, String userId) {

        Map<String, String> errors = new HashMap<>();
        validateMedicalRecordInput(dto, errors);

        if (!errors.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, errors.toString());
        }

        Patient livePatient = patientRepository.findByPatientCode(dto.getPatientCode())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Patient not found."));

        MedicalRecord record = new MedicalRecord();
        record.setPatientCode(dto.getPatientCode());
        record.setDiagnosis(dto.getDiagnosis());
        record.setClinicalNotes(dto.getClinicalNotes());

        Date visitDate = (dto.getVisitDate() != null)
                ? Date.from(dto.getVisitDate().atStartOfDay(ZoneId.systemDefault()).toInstant())
                : new Date();
        record.setVisitDate(visitDate);
        long count = recordRepository.count() + 1;
        record.setMedicalRecordCode(String.format("MR-%04d", count));
        record.setCreatedBy(userId);
        record.setCreatedAt(new Date());
        record.setIsDeleted(false);

        MedicalRecord savedRecord = recordRepository.save(record);

        return mapToOutputDTO(savedRecord, livePatient);
    }

    // Get all (search, filter, sort)
    public Page<MedicalRecordOutputDTO> getAllRecords(
            String search,
            String sortBy,
            String sortOrder,
            Date startDate,
            Date endDate,
            int page,
            int limit,
            String userId) {

        auditService.recordAccess(
                "medical-records",
                userId,
                "view list",
                "User viewed the list of medical records");

        List<MedicalRecord> records = recordRepository.findAll()
                .stream()
                .filter(r -> !r.getIsDeleted())
                .toList();

        // Search filter
        if (search != null && !search.isBlank()) {
            String lower = search.toLowerCase();
            records = records.stream()
                    .filter(r -> (r.getDiagnosis() != null && r.getDiagnosis().toLowerCase().contains(lower)) ||
                            (r.getClinicalNotes() != null && r.getClinicalNotes().toLowerCase().contains(lower)))
                    .toList();
        }

        // Date range filter
        if (startDate != null || endDate != null) {
            records = records.stream().filter(r -> {
                Date v = r.getVisitDate();
                return (startDate == null || !v.before(startDate))
                        && (endDate == null || !v.after(endDate));
            }).toList();
        }

        // Sort
        Comparator<MedicalRecord> comparator;
        switch (sortBy) {
            case "diagnosis" -> comparator = Comparator.comparing(MedicalRecord::getDiagnosis,
                    Comparator.nullsLast(String::compareToIgnoreCase));
            case "patientCode" -> comparator = Comparator.comparing(r -> {
                return patientRepository.findById(r.getPatientCode())
                        .map(Patient::getPatientCode)
                        .orElse("");
            }, String.CASE_INSENSITIVE_ORDER);
            case "createdAt" -> comparator = Comparator.comparing(MedicalRecord::getCreatedAt);
            default -> comparator = Comparator.comparing(MedicalRecord::getVisitDate);
        }

        if ("desc".equalsIgnoreCase(sortOrder))
            comparator = comparator.reversed();
        records = records.stream().sorted(comparator).toList();

        // Pagination
        int start = Math.min((page - 1) * limit, records.size());
        int end = Math.min(start + limit, records.size());
        List<MedicalRecord> paged = records.subList(start, end);

        // Convert to DTO
        List<MedicalRecordOutputDTO> dtoList = paged.stream()
                .map((MedicalRecord r) -> {

                    var patientOpt = patientRepository.findByPatientCode(r.getPatientCode());
                    Patient livePatientData = patientOpt.orElse(null);

                    return mapToOutputDTO(r, livePatientData);
                })
                .collect(Collectors.toList());

        Pageable pageable = PageRequest.of(page - 1, limit);
        return new PageImpl<>(dtoList, pageable, records.size());
    }

    // Get medicalrecord by patient code
    public List<MedicalRecordSimpleDTO> getRecordByPatientCode(String patientCode){
        if (patientCode == null || patientCode.isBlank()) {
            return Collections.emptyList();
        }
        
        List<MedicalRecord> records = recordRepository.findByPatientCodeAndIsDeletedFalse(patientCode);

        return records.stream()
            .map(record -> new MedicalRecordSimpleDTO(
                record.getMedicalRecordCode(),
                record.getCreatedAt()
            ))
            .collect(Collectors.toList());
    }

    // Get by ID
    public MedicalRecordDetailDTO getDetailedRecord(String recordId, String userId) {

        MedicalRecord record = recordRepository.findByIdAndIsDeletedFalse(recordId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Medical record not found or already deleted."));

        auditService.recordAccess("medical-records", userId, "view detail",
                "User viewed detail of record: " + record.getMedicalRecordCode());

        Patient patient = patientRepository.findByPatientCode(record.getPatientCode())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Patient not found"));

        List<TestResultDetailDTO> testResults = Collections.emptyList();
        if (record.getTestResultIds() != null && !record.getTestResultIds().isEmpty()) {
            try {

                testResults = testOrderServiceClient.getTestResultsByIds(record.getTestResultIds());
            } catch (Exception e) {

                System.err.println("CRITICAL: Failed to fetch Test Results from testorder-service: " + e.getMessage());

            }
        }

        return MedicalRecordDetailDTO.builder()
                .recordId(record.getId())
                .recordCode(record.getMedicalRecordCode())
                .visitDate(convertToLocalDate(record.getVisitDate()))
                .diagnosis(record.getDiagnosis())
                .clinicalNotes(record.getClinicalNotes())
                .patient(PatientSummaryDTO.from(patient))

                .testResults(testResults)

                .createdAt(record.getCreatedAt())
                .createdBy(record.getCreatedBy())
                .updatedAt(record.getUpdatedAt())
                .updatedBy(record.getUpdatedBy())
                .build();
    }

    public MedicalRecord updateRecord(String id, MedicalRecordUpdateDTO dto, String userId) {

        MedicalRecord record = recordRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Medical record not found"));

        Map<String, String> errors = new HashMap<>();
        List<String> changedFields = new ArrayList<>();

        String newDiagnosis = dto.getDiagnosis() != null ? dto.getDiagnosis().trim() : null;
        if (newDiagnosis != null) {

            if (!newDiagnosis.isEmpty() && !Objects.equals(record.getDiagnosis(), newDiagnosis)) {
                validateDiagnosis(newDiagnosis, errors);

                if (errors.isEmpty()) {
                    record.setDiagnosis(newDiagnosis);
                    changedFields.add("diagnosis");
                }
            } else if (newDiagnosis.isEmpty()) {
                errors.put("diagnosis", "Diagnosis cannot be empty or whitespace.");
            }
        }

        String newClinicalNotes = dto.getClinicalNotes() != null ? dto.getClinicalNotes().trim() : null;
        if (newClinicalNotes != null && !Objects.equals(record.getClinicalNotes(), newClinicalNotes)) {
            record.setClinicalNotes(newClinicalNotes);
            changedFields.add("clinicalNotes");
        }

        if (dto.getVisitDate() != null) {
            LocalDate newVisitDate = dto.getVisitDate();

            LocalDate currentVisitDate = record.getVisitDate() != null
                    ? record.getVisitDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate()
                    : null;

            if (!Objects.equals(currentVisitDate, newVisitDate)) {
                if (newVisitDate.isAfter(LocalDate.now())) {
                    errors.put("visitDate", "Visit date cannot be in the future.");
                }

                if (!errors.containsKey("visitDate")) {
                    Date dateToSave = Date.from(newVisitDate.atStartOfDay(ZoneId.systemDefault()).toInstant());

                    record.setVisitDate(dateToSave);
                    changedFields.add("visitDate");
                }
            }
        }

        if (dto.getTestResultIds() != null && !dto.getTestResultIds().equals(record.getTestResultIds())) {
            validateTestResultIds(dto.getTestResultIds(), errors);
            if (errors.isEmpty()) {
                record.setTestResultIds(dto.getTestResultIds());
                changedFields.add("testResultIds");
            }
        }

        if (!errors.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Validation failed: " + errors.toString());
        }

        if (changedFields.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No changes detected in request");
        }

        record.setUpdatedBy(userId);
        record.setUpdatedAt(new Date());

        MedicalRecord.UpdateHistory history = new MedicalRecord.UpdateHistory();
        history.setUpdatedBy(userId);
        history.setUpdatedAt(new Date());
        history.setChangedFields(changedFields);
        record.getUpdateHistory().add(history);

        auditService.recordAccess("medical-records", userId, "update",
                "Modified fields: " + String.join(", ", changedFields) + " for record: "
                        + record.getMedicalRecordCode());

        return recordRepository.save(record);
    }

    // Soft delete
    public void deleteRecord(String id, String userId) {

        Optional<MedicalRecord> optional = recordRepository.findById(id);

        if (optional.isEmpty()) {

            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Medical record not found.");
        }

        MedicalRecord record = optional.get();

        if (Boolean.TRUE.equals(record.getIsDeleted())) {

            throw new ResponseStatusException(HttpStatus.CONFLICT, "Medical record is already deleted.");
        }

        String mrCode = record.getMedicalRecordCode();
        
    
        if (testOrderServiceClient.hasActiveTestOrders(mrCode)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, 
                "Cannot delete: Medical record is linked to ongoing or pending test orders.");
        }

        record.setIsDeleted(true);
        record.setDeletedAt(new Date());
        record.setDeletedBy(userId);
        record.setUpdatedAt(new Date());

        MedicalRecord.UpdateHistory history = new MedicalRecord.UpdateHistory();
        history.setUpdatedBy(userId);
        history.setUpdatedAt(record.getUpdatedAt());
        history.setChangedFields(List.of("isDeleted"));

        if (record.getUpdateHistory() == null) {
            record.setUpdateHistory(new ArrayList<>());
        }
        record.getUpdateHistory().add(history);

        recordRepository.save(record);

        auditService.recordAccess("medical-records", userId, "delete",
                "Soft deleted record: " + record.getMedicalRecordCode());
    }

    public MedicalRecordOutputDTO getMedicalRecordByCode(String code) {

        MedicalRecord record = recordRepository.findByMedicalRecordCodeAndIsDeletedFalse(code)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Medical Record with code " + code + " not found or is deleted."));

        Patient livePatientData = patientRepository.findByPatientCode(record.getPatientCode())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Patient associated with Medical Record " + code + " not found."));

        return mapToOutputDTO(record, livePatientData);
    }

    private LocalDateTime convertToLocalDateTime(Date date) {
        return date == null ? null
                : date.toInstant()
                        .atZone(java.time.ZoneId.systemDefault())
                        .toLocalDateTime();
    }

    private LocalDate convertToLocalDate(Date date) {
        return date == null ? null
                : date.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate();
    }

    public MedicalRecordOutputDTO mapToOutputDTO(MedicalRecord record, Patient livePatientData) {

        String fullName = livePatientData.getFullName();
        String patientCode = livePatientData.getPatientCode();

        return MedicalRecordOutputDTO.builder()
                .medicalRecordId(record.getId())
                .medicalRecordCode(record.getMedicalRecordCode())
                .patientCode(patientCode)
                .fullName(fullName)
                .visitDate(convertToLocalDate(record.getVisitDate()))
                .testResultIds(record.getTestResultIds())
                .diagnosis(record.getDiagnosis())
                .clinicalNotes(record.getClinicalNotes())
                .updatedBy(record.getUpdatedBy())
                .deleted(record.getIsDeleted())
                .createdAt(convertToLocalDateTime(record.getCreatedAt()))
                .updatedAt(convertToLocalDateTime(record.getUpdatedAt()))
                .build();
    }

    // ========== Validation Methods ==========
    private void validateMedicalRecordInput(MedicalRecordInputDTO dto, Map<String, String> errors) {
        validatePatientCode(dto.getPatientCode(), errors);
        validateDiagnosis(dto.getDiagnosis(), errors);

        if (dto.getVisitDate() == null) {
            errors.put("visitDate", "Visit date is required");
        } else if (dto.getVisitDate().isAfter(LocalDate.now())) {
            errors.put("visitDate", "Visit date cannot be in the future");
        }
    }

    private void validatePatientCode(String patientCode, Map<String, String> errors) {
        if (patientCode == null || patientCode.isBlank()) {
            errors.put("patientCode", "Patient code is required");
            return;
        }

        if (!patientCode.matches("^PAT-\\d{4}$")) {
            errors.put("patientCode", "Invalid patient code format. Expected format: PAT-XXXX");
            return;
        }

        if (patientRepository.findByPatientCodeAndIsDeletedFalse(patientCode).isEmpty()) {
            errors.put("patientCode", "Patient not found or deleted");
        }
    }

    private void validateDiagnosis(String diagnosis, Map<String, String> errors) {
        if (diagnosis == null || diagnosis.trim().isEmpty()) {
            errors.put("diagnosis", "Diagnosis is required");
        } else if (diagnosis.length() < 3) {
            errors.put("diagnosis", "Diagnosis must be at least 3 characters long");
        }
    }

    private void validateTestResultIds(List<String> testResultIds, Map<String, String> errors) {
        if (testResultIds == null)
            return;
        if (testResultIds.stream().anyMatch(String::isBlank)) {
            errors.put("testResultIds", "Test result IDs cannot contain empty values");
        }
    }

}
