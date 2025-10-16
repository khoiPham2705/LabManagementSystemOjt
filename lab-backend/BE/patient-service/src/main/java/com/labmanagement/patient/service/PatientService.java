package com.labmanagement.patient.service;

import com.labmanagement.patient.dto.PatientInputDTO;
import com.labmanagement.patient.dto.PatientOutputDTO;
import com.labmanagement.patient.dto.PatientUpdateDTO;
import com.labmanagement.patient.model.Patient;
import com.labmanagement.patient.repository.PatientRepository;
import com.labmanagement.patient.model.PatientAccessLog;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
public class PatientService {

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private AuditService auditService;

    private static final String MODULE = "patient";

    /**
     * Create new patient
     */
    public Patient createPatient(PatientInputDTO dto) {
        // Check duplicate email
        Optional<Patient> duplicateEmail = patientRepository.findByEmailAndIsDeletedFalse(dto.getEmail());
        if (duplicateEmail.isPresent()) {
            throw new DuplicateKeyException("A patient with the same email already exists");
        }

        // Generate new patient code
        long count = patientRepository.count() + 1;
        String generatedCode = String.format("PAT%04d", count);

        Patient patient = new Patient();
        patient.setFullName(dto.getFullName());
        patient.setDateOfBirth(
                Date.from(dto.getDateOfBirth().atStartOfDay(ZoneId.systemDefault()).toInstant()));
        patient.setGender(dto.getGender());
        patient.setEmail(dto.getEmail());
        patient.setPhone(dto.getPhone());
        patient.setAddress(dto.getAddress());
        patient.setLastTestDate(
                Date.from(dto.getLastTestDate().atStartOfDay(ZoneId.systemDefault()).toInstant()));
        patient.setPatientCode(generatedCode);
        patient.setIsDeleted(false);
        patient.setDeletedAt(null);
        patient.setDeletedBy(null);

        return patientRepository.save(patient);
    }

    /**
     * Get all active patients
     */
    public List<PatientOutputDTO> getAllPatients() {
        auditService.recordAccess(MODULE, "anonymous", "view list", "Viewed all patients");

        return patientRepository.findAllByIsDeletedFalse()
                .stream()
                .map(this::mapToDTO)
                .toList();

    }

    /**
     * Get one patient by ID
     */
    public PatientOutputDTO getPatientById(String id, String userId) {
    return patientRepository.findByIdAndIsDeletedFalse(id)
            .map(patient -> {

                Patient.AccessLog log = new Patient.AccessLog();
                log.setAccessedBy(userId);
                log.setAccessedAt(new Date());
                log.setAction("view detail");

                patient.getAccessLog().add(log);
                patientRepository.save(patient);

                return mapToDTO(patient);
            })
            .orElse(null);
}

    public String generateNextPatientCode() {

        Patient latest = patientRepository.findTopByOrderByPatientCodeDesc();

        String prefix = "PAT";
        int nextNumber = 1;

        if (latest != null) {
            String latestCode = latest.getPatientCode();
            String numberPart = latestCode.replace(prefix, "");
            nextNumber = Integer.parseInt(numberPart) + 1;
        }

        return String.format("%s%04d", prefix, nextNumber);
    }

    /**
     * Update patient by ID
     */
    public Patient updatePatient(String id, PatientUpdateDTO dto) {
        Optional<Patient> optional = patientRepository.findByIdAndIsDeletedFalse(id);
        if (optional.isEmpty())
            throw new IllegalArgumentException("Patient not found");

        Patient patient = optional.get();

        if (dto.getEmail() != null && !dto.getEmail().isBlank()) {
            patientRepository.findByEmailAndIsDeletedFalse(dto.getEmail())
                    .filter(existing -> !existing.getId().equals(id))
                    .ifPresent(existing -> {
                        throw new RuntimeException("A patient with the same email already exists");
                    });
        }

        patient.setFullName(dto.getFullName());
        if (dto.getDateOfBirth() != null) {
            patient.setDateOfBirth(
                    Date.from(dto.getDateOfBirth()
                            .atStartOfDay(ZoneId.systemDefault())
                            .toInstant()));
        }
        patient.setGender(dto.getGender());
        patient.setEmail(dto.getEmail());
        patient.setPhone(dto.getPhone());
        patient.setAddress(dto.getAddress());

        return patientRepository.save(patient);
    }

    /**
     * Soft delete patient
     */
    public void softDeletePatient(String id, String deletedByParam) {
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Patient not found"));

        if (patient.getIsDeleted() != null && patient.getIsDeleted()) {
            throw new RuntimeException("Patient already deleted");
        }

        patient.setIsDeleted(true);
        patient.setDeletedAt(new Date());
        patient.setDeletedBy("anonymous");

        patientRepository.save(patient);
    }

    private LocalDateTime convertToLocalDateTime(Date date) {
        return date == null ? null
                : date.toInstant()
                        .atZone(ZoneId.systemDefault())
                        .toLocalDateTime();
    }

    private LocalDate convertToLocalDate(Date date) {
        return date == null ? null
                : date.toInstant()
                        .atZone(ZoneId.systemDefault())
                        .toLocalDate();
    }

    private PatientOutputDTO mapToDTO(Patient patient) {
        return PatientOutputDTO.builder()
                .PatientCode(patient.getPatientCode())
                .fullName(patient.getFullName())
                .dateOfBirth(convertToLocalDate(patient.getDateOfBirth()))
                .gender(patient.getGender())
                .email(patient.getEmail())
                .phone(patient.getPhone())
                .address(patient.getAddress())
                .lastTestDate(convertToLocalDate(patient.getLastTestDate()))
                .createdAt(convertToLocalDateTime(patient.getCreatedAt()))
                .updatedAt(convertToLocalDateTime(patient.getUpdatedAt()))
                .build();
    }

}
