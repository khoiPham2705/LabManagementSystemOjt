package com.labmanagement.patient.service;

import com.labmanagement.patient.dto.PatientInputDTO;
import com.labmanagement.patient.dto.PatientOutputDTO;
import com.labmanagement.patient.model.Patient;
import com.labmanagement.patient.repository.PatientRepository;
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
        return patientRepository.findAllByIsDeletedFalse()
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    /**
     * Get one patient by ID
     */
    public PatientOutputDTO getPatientById(String id) {
        return patientRepository.findByIdAndIsDeletedFalse(id)
                .map(this::mapToDTO)
                .orElse(null);
    }

    /**
     * Update patient by ID
     */
    public Patient updatePatient(String id, Patient data) {
        Optional<Patient> optionalPatient = patientRepository.findByIdAndIsDeletedFalse(id);
        if (optionalPatient.isEmpty()) {
            return null;
        }

        Patient patient = optionalPatient.get();

        if (data.getEmail() != null && !data.getEmail().equals(patient.getEmail())) {
            Optional<Patient> duplicate = patientRepository.findByEmailAndIdNotAndIsDeletedFalse(data.getEmail(), id);
            if (duplicate.isPresent()) {
                throw new DuplicateKeyException("A patient with the same email already exists");
            }
        }

        patient.setFullName(data.getFullName() != null ? data.getFullName() : patient.getFullName());
        patient.setDateOfBirth(data.getDateOfBirth() != null ? data.getDateOfBirth() : patient.getDateOfBirth());
        patient.setGender(data.getGender() != null ? data.getGender() : patient.getGender());
        patient.setEmail(data.getEmail() != null ? data.getEmail() : patient.getEmail());
        patient.setPhone(data.getPhone() != null ? data.getPhone() : patient.getPhone());
        patient.setAddress(data.getAddress() != null ? data.getAddress() : patient.getAddress());
        patient.setLastTestDate(data.getLastTestDate() != null ? data.getLastTestDate() : patient.getLastTestDate());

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
