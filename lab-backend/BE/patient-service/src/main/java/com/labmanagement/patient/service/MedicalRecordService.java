package com.labmanagement.patient.service;

import com.labmanagement.patient.dto.MedicalRecordDetailDTO;
import com.labmanagement.patient.dto.MedicalRecordInputDTO;
import com.labmanagement.patient.dto.MedicalRecordOutputDTO;
import com.labmanagement.patient.dto.MedicalRecordUpdateDTO;
import com.labmanagement.patient.dto.PatientSummaryDTO;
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

    // Create
    public MedicalRecord createRecord(MedicalRecordInputDTO dto, String userId) {
        Map<String, String> errors = new HashMap<>();
        validateMedicalRecordInput(dto, errors);

        if (!errors.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, errors.toString());
        }

        // Build entity
        MedicalRecord record = new MedicalRecord();
        record.setPatientCode(dto.getPatientCode());
        record.setDiagnosis(dto.getDiagnosis());
        record.setClinicalNotes(dto.getClinicalNotes());
        record.setTestResultIds(dto.getTestResultIds() != null ? dto.getTestResultIds() : new ArrayList<>());

        Date visitDate = (dto.getVisitDate() != null)
                ? Date.from(dto.getVisitDate().atStartOfDay(ZoneId.systemDefault()).toInstant())
                : new Date();
        record.setVisitDate(visitDate);

        long count = recordRepository.count() + 1;
        record.setMedicalRecordCode(String.format("MR-%04d", count));
        record.setCreatedBy(userId);
        record.setCreatedAt(new Date());
        record.setIsDeleted(false);

        return recordRepository.save(record);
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
                    String patientCode = patientOpt.map(Patient::getPatientCode).orElse("UNKNOWN");
                    String fullName = patientOpt.map(Patient::getFullName).orElse("N/A");

                    // convert Date -> LocalDate + LocalDateTime
                    LocalDate visitDate = r.getVisitDate() == null ? null
                            : r.getVisitDate().toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate();
                    LocalDateTime createdAt = convertToLocalDateTime(r.getCreatedAt());
                    LocalDateTime updatedAt = convertToLocalDateTime(r.getUpdatedAt());

                    return MedicalRecordOutputDTO.builder()
                            .medicalRecordCode(r.getMedicalRecordCode())
                            .patientCode(patientCode)
                            .fullName(fullName)
                            .visitDate(visitDate)
                            .testResultIds(r.getTestResultIds())
                            .diagnosis(r.getDiagnosis())
                            .clinicalNotes(r.getClinicalNotes())
                            .updatedBy(r.getUpdatedBy())
                            .deleted(r.getIsDeleted())
                            .createdAt(createdAt)
                            .updatedAt(updatedAt)
                            .build();
                })
                .collect(Collectors.toList());

        Pageable pageable = PageRequest.of(page - 1, limit);
        return new PageImpl<>(dtoList, pageable, records.size());
    }

    // Get by ID
    public MedicalRecordDetailDTO getDetailedRecord(String recordId, String userId) {
        MedicalRecord record = recordRepository.findByIdAndIsDeletedFalse(recordId)
                .orElseThrow(() -> new IllegalArgumentException("Medical record not found"));

        // access log
        MedicalRecord.AccessLog log = new MedicalRecord.AccessLog();
        log.setAccessedBy(userId);
        log.setAccessedAt(new Date());
        log.setAction("view detail");
        record.getAccessLog().add(log);
        recordRepository.save(record);

        Patient patient = patientRepository.findByPatientCode(record.getPatientCode())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Patient not found"));

        // TODO: Test result
        return MedicalRecordDetailDTO.builder()
                .recordId(record.getId())
                .visitDate(record.getVisitDate() == null ? null
                        : record.getVisitDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate())
                .diagnosis(record.getDiagnosis())
                .clinicalNotes(record.getClinicalNotes())
                .patient(PatientSummaryDTO.from(patient))
                .createdAt(record.getCreatedAt())
                .createdBy(record.getCreatedBy())
                .updatedAt(record.getUpdatedAt())
                .updatedBy(record.getUpdatedBy())
                .build();
    }

    // Update
    public MedicalRecord updateRecord(String id, MedicalRecordUpdateDTO dto, String userId) {
        MedicalRecord record = recordRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Medical record not found"));

        Map<String, String> errors = new HashMap<>();
        List<String> changedFields = new ArrayList<>();

        // Validate từng trường nếu có giá trị mới
        if (dto.getDiagnosis() != null && !Objects.equals(record.getDiagnosis(), dto.getDiagnosis())) {
            validateDiagnosis(dto.getDiagnosis(), errors);
            if (errors.isEmpty()) {
                record.setDiagnosis(dto.getDiagnosis());
                changedFields.add("diagnosis");
            }
        }

        if (dto.getClinicalNotes() != null && !Objects.equals(record.getClinicalNotes(), dto.getClinicalNotes())) {
            record.setClinicalNotes(dto.getClinicalNotes());
            changedFields.add("clinicalNotes");
        }

        if (dto.getTestResultIds() != null && !dto.getTestResultIds().equals(record.getTestResultIds())) {
            validateTestResultIds(dto.getTestResultIds(), errors);
            if (errors.isEmpty()) {
                record.setTestResultIds(dto.getTestResultIds());
                changedFields.add("testResultIds");
            }
        }

        if (!errors.isEmpty()) {
            throw new IllegalArgumentException("Validation failed: " + errors);
        }

        if (changedFields.isEmpty()) {
            throw new IllegalArgumentException("No changes detected in request");
        }

        record.setUpdatedBy(userId);
        record.setUpdatedAt(new Date());

        MedicalRecord.UpdateHistory history = new MedicalRecord.UpdateHistory();
        history.setUpdatedBy(userId);
        history.setUpdatedAt(new Date());
        history.setChangedFields(changedFields);
        record.getUpdateHistory().add(history);

        MedicalRecord.AccessLog log = new MedicalRecord.AccessLog();
        log.setAccessedBy(userId);
        log.setAction("update");
        record.getAccessLog().add(log);

        return recordRepository.save(record);
    }

    // Soft delete
    public void deleteRecord(String id, String userId) {
        Optional<MedicalRecord> optional = recordRepository.findByIdAndIsDeletedFalse(id);
        if (optional.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Medical record not found or already deleted");
        }

        MedicalRecord record = optional.get();

        record.setIsDeleted(true);
        record.setDeletedAt(new Date());
        record.setDeletedBy(userId);

        MedicalRecord.UpdateHistory history = new MedicalRecord.UpdateHistory();
        history.setUpdatedBy(userId);
        history.setUpdatedAt(new Date());
        history.setChangedFields(List.of("isDeleted"));
        record.getUpdateHistory().add(history);

        recordRepository.save(record);
    }

    private LocalDateTime convertToLocalDateTime(Date date) {
        return date == null ? null
                : date.toInstant()
                        .atZone(java.time.ZoneId.systemDefault())
                        .toLocalDateTime();
    }

    // ========== Validation Methods ==========
    private void validateMedicalRecordInput(MedicalRecordInputDTO dto, Map<String, String> errors) {
        validatePatientCode(dto.getPatientCode(), errors);
        validateDiagnosis(dto.getDiagnosis(), errors);
        validateTestResultIds(dto.getTestResultIds(), errors);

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
