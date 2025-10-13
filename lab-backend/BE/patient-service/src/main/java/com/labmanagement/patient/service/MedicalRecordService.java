package com.labmanagement.patient.service;

import com.labmanagement.patient.dto.MedicalRecordDetailDTO;
import com.labmanagement.patient.dto.MedicalRecordInputDTO;
import com.labmanagement.patient.dto.MedicalRecordUpdateDTO;
import com.labmanagement.patient.dto.PatientSummaryDTO;
import com.labmanagement.patient.model.MedicalRecord;
import com.labmanagement.patient.model.Patient;
import com.labmanagement.patient.repository.MedicalRecordRepository;
import com.labmanagement.patient.repository.PatientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import java.time.ZoneId;
import java.time.LocalDate;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class MedicalRecordService {

    @Autowired
    private MedicalRecordRepository recordRepository;

    @Autowired
    private PatientRepository patientRepository;

    // Create
    public MedicalRecord createRecord(MedicalRecord record) {
        // --- Validation ---
        if (record.getPatientId() == null || record.getPatientId().isBlank()) {
            throw new IllegalArgumentException("patientId is required");
        }

        if (record.getDiagnosis() == null || record.getDiagnosis().isBlank()) {
            throw new IllegalArgumentException("diagnosis is required");
        }

        // - Check patient existence 
        var patient = patientRepository.findByIdAndIsDeletedFalse(record.getPatientId());
        if (patient.isEmpty()) {
            throw new IllegalArgumentException("Patient not found or deleted");
        }

        // Default values 
        if (record.getVisitDate() == null) {
            record.setVisitDate(new Date());
        }

        record.setIsDeleted(false);

        //  Logging info 
        record.setCreatedBy("anonymous");
        record.setCreatedAt(new Date());

        //  Save record 
        return recordRepository.save(record);
    }

    //  Get all (search, filter, sort)
    public Page<MedicalRecord> getAllRecords(
            String search,
            String sortBy,
            String sortOrder,
            Date startDate,
            Date endDate,
            int page,
            int limit) {
        Pageable pageable = PageRequest.of(page - 1, limit,
                "desc".equalsIgnoreCase(sortOrder)
                        ? Sort.by(sortBy).descending()
                        : Sort.by(sortBy).ascending());

        List<MedicalRecord> records = recordRepository.findAll()
                .stream()
                .filter(r -> !r.getIsDeleted())
                .toList();

        if (search != null && !search.isBlank()) {
            String lower = search.toLowerCase();
            records = records.stream()
                    .filter(r -> (r.getDiagnosis() != null && r.getDiagnosis().toLowerCase().contains(lower)) ||
                            (r.getClinicalNotes() != null && r.getClinicalNotes().toLowerCase().contains(lower)) ||
                            (r.getPatientId() != null && r.getPatientId().toLowerCase().contains(lower)))
                    .toList();
        }

        if (startDate != null || endDate != null) {
            records = records.stream().filter(r -> {
                Date v = r.getVisitDate();
                return (startDate == null || !v.before(startDate))
                        && (endDate == null || !v.after(endDate));
            }).toList();
        }

        Comparator<MedicalRecord> comparator = Comparator.comparing(MedicalRecord::getVisitDate);
        if ("desc".equalsIgnoreCase(sortOrder))
            comparator = comparator.reversed();
        records = records.stream().sorted(comparator).toList();

        int start = Math.min((page - 1) * limit, records.size());
        int end = Math.min(start + limit, records.size());
        List<MedicalRecord> paged = records.subList(start, end);

        paged.forEach(r -> {
            MedicalRecord.AccessLog log = new MedicalRecord.AccessLog();
            log.setAccessedBy("anonymous");
            log.setAction("view");
            r.getAccessLog().add(log);
            recordRepository.save(r);
        });

        return new PageImpl<>(paged, pageable, records.size());
    }

    //  Get by ID
    public MedicalRecordDetailDTO getDetailedRecord(String recordId, String userId) {
        MedicalRecord record = recordRepository.findByIdAndIsDeletedFalse(recordId)
                .orElseThrow(() -> new IllegalArgumentException("Medical record not found"));

        // access log
        MedicalRecord.AccessLog log = new MedicalRecord.AccessLog();
        log.setAccessedBy(userId);
        log.setAccessedAt(new Date());
        log.setAction("view");
        record.getAccessLog().add(log);
        recordRepository.save(record);


        Patient patient = patientRepository.findById(record.getPatientId())
                .orElseThrow(() -> new IllegalArgumentException("Patient not found"));

        //TODO: Test result
        return MedicalRecordDetailDTO.builder()
                .recordId(record.getId())
                .visitDate(record.getVisitDate() == null ? null :
                    record.getVisitDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate())
                .diagnosis(record.getDiagnosis())
                .clinicalNotes(record.getClinicalNotes())
                .patient(PatientSummaryDTO.from(patient))
                .createdAt(record.getCreatedAt())
                .createdBy(record.getCreatedBy())
                .updatedAt(record.getUpdatedAt())
                .updatedBy(record.getUpdatedBy())
                .build();
    }

    //  Update
    public MedicalRecord updateRecord(String id, MedicalRecordUpdateDTO data, String userId) {
        Optional<MedicalRecord> optional = recordRepository.findByIdAndIsDeletedFalse(id);
        if (optional.isEmpty())
            throw new IllegalArgumentException("Medical record not found");

        MedicalRecord record = optional.get();
        List<String> changedFields = new ArrayList<>();

        // Validation 
        if (data.getDiagnosis() != null && data.getDiagnosis().isBlank()) {
            throw new IllegalArgumentException("Diagnosis cannot be blank");
        }


        if (data.getDiagnosis() != null && !Objects.equals(record.getDiagnosis(), data.getDiagnosis())) {
            record.setDiagnosis(data.getDiagnosis());
            changedFields.add("diagnosis");
        }

        if (data.getClinicalNotes() != null && !Objects.equals(record.getClinicalNotes(), data.getClinicalNotes())) {
            record.setClinicalNotes(data.getClinicalNotes());
            changedFields.add("clinicalNotes");
        }

        if (data.getTestResultIds() != null && !data.getTestResultIds().isEmpty()) {
            record.setTestResultIds(data.getTestResultIds());
            changedFields.add("testResultIds");
        }

        if (changedFields.isEmpty()) {
            throw new IllegalArgumentException("No changes detected in the request");
        }

        // audit
        record.setUpdatedBy(userId);
        record.setUpdatedAt(new Date());

        MedicalRecord.UpdateHistory history = new MedicalRecord.UpdateHistory();
        history.setUpdatedBy(userId);
        history.setUpdatedAt(new Date());
        history.setChangedFields(changedFields);

        record.getUpdateHistory().add(history);

        // log access 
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
            throw new IllegalArgumentException("Medical record not found or already deleted");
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

}
