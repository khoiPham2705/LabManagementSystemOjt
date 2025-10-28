package com.labmanagement.patient.service;

import com.labmanagement.patient.dto.PatientInputDTO;
import com.labmanagement.patient.dto.PatientOutputDTO;
import com.labmanagement.patient.dto.PatientUpdateDTO;
import com.labmanagement.patient.model.Patient;
import com.labmanagement.patient.repository.PatientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;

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
    public PatientOutputDTO createPatient(PatientInputDTO dto) {

        validatePatientInput(dto);

        Optional<Patient> duplicateEmail = patientRepository.findByEmailAndIsDeletedFalse(dto.getEmail());
        if (duplicateEmail.isPresent()) {

            throw new ResponseStatusException(HttpStatus.CONFLICT, "A patient with the same email already exists");
        }

        String generatedCode = generateNextPatientCode();

        Patient patient = new Patient();
        patient.setFullName(dto.getFullName());
        patient.setDateOfBirth(
                Date.from(dto.getDateOfBirth().atStartOfDay(ZoneId.systemDefault()).toInstant()));
        patient.setGender(dto.getGender());
        patient.setEmail(dto.getEmail());
        patient.setPhone(dto.getPhone());
        patient.setAddress(dto.getAddress());
        if (dto.getLastTestDate() != null) {
            patient.setLastTestDate(Date.from(dto.getLastTestDate().atStartOfDay(ZoneId.systemDefault()).toInstant()));
        }
        patient.setPatientCode(generatedCode);
        patient.setIsDeleted(false);
        patient.setDeletedAt(null);
        patient.setDeletedBy(null);

        Patient savedPatient = patientRepository.save(patient);

        return mapToOutputDTO(savedPatient);
    }

    /**
     * Get all active patients
     */
    public List<PatientOutputDTO> getAllPatients() {
        auditService.recordAccess(MODULE, "anonymous", "view list", "Viewed all patients");

        return patientRepository.findAllByIsDeletedFalse()
                .stream()
                .map(this::mapToOutputDTO)
                .toList();
    }

    /**
     * Get one patient by ID
     */
    public PatientOutputDTO getPatientById(String id, String userId) {
        return patientRepository.findByIdAndIsDeletedFalse(id)
                .map(patient -> {

                    auditService.recordAccess(MODULE, userId, "view detail",
                            "User viewed detail of patient: " + patient.getPatientCode());

                    return mapToOutputDTO(patient);
                })
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Patient not found or already deleted"));
    }

    public PatientOutputDTO getPatientByCode(String code) {
        return patientRepository.findByPatientCodeAndIsDeletedFalse(code)
                .map(this::mapToOutputDTO)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Patient with code " + code + " not found or is deleted."));
    }

    /**
     * Update patient by ID
     */
    public Patient updatePatient(String id, PatientUpdateDTO dto) {
        Optional<Patient> optional = patientRepository.findByIdAndIsDeletedFalse(id);
        if (optional.isEmpty())
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Patient not found");

        Patient patient = optional.get();

        Map<String, String> errors = new HashMap<>();
        if (dto.getFullName() != null)
            validateFullName(dto.getFullName(), errors);
        if (dto.getEmail() != null)
            validateEmail(dto.getEmail(), errors);
        if (dto.getPhone() != null)
            validatePhone(dto.getPhone(), errors);
        if (dto.getAddress() != null)
            validateAddress(dto.getAddress(), errors);
        if (dto.getDateOfBirth() != null)
            validateDateOfBirth(dto.getDateOfBirth().toString(), errors);

        if (!errors.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, errors.toString());
        }

        if (dto.getEmail() != null && !dto.getEmail().isBlank()) {
            patientRepository.findByEmailAndIsDeletedFalse(dto.getEmail())
                    .filter(existing -> !existing.getId().equals(id))
                    .ifPresent(existing -> {
                        throw new ResponseStatusException(HttpStatus.CONFLICT,
                                "A patient with the same email already exists");
                    });
        }

        if (dto.getFullName() != null)
            patient.setFullName(dto.getFullName());
        if (dto.getDateOfBirth() != null) {
            patient.setDateOfBirth(Date.from(dto.getDateOfBirth().atStartOfDay(ZoneId.systemDefault()).toInstant()));
        }
        if (dto.getGender() != null)
            patient.setGender(dto.getGender());
        if (dto.getEmail() != null)
            patient.setEmail(dto.getEmail());
        if (dto.getPhone() != null)
            patient.setPhone(dto.getPhone());
        if (dto.getAddress() != null)
            patient.setAddress(dto.getAddress());

        Patient savedPatient = patientRepository.save(patient);

        auditService.recordAccess(MODULE, "anonymous", "update",
                "Updated patient record for: " + savedPatient.getPatientCode());

        return savedPatient;
    }

    /**
     * Soft delete patient
     */
    public void softDeletePatient(String id, String deletedByParam) {

        String userId = deletedByParam != null ? deletedByParam : "anonymous";

        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Patient not found"));

        if (Boolean.TRUE.equals(patient.getIsDeleted())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Patient already deleted");
        }

        patient.setIsDeleted(true);
        patient.setDeletedAt(new Date());
        patient.setDeletedBy(userId);
        patient.setUpdatedAt(new Date());

        patientRepository.save(patient);

        auditService.recordAccess(
                MODULE,
                userId,
                "delete",
                "Soft deleted patient record for: " + patient.getPatientCode());

    }

    /**
     * Generate next patient code (PAT-XXXX)
     */
    public String generateNextPatientCode() {
        Patient latest = patientRepository.findTopByOrderByPatientCodeDesc();
        String prefix = "PAT-";
        int nextNumber = 1;

        if (latest != null) {
            String latestCode = latest.getPatientCode();
            String numberPart = latestCode.replace(prefix, "");
            nextNumber = Integer.parseInt(numberPart) + 1;
        }

        return String.format("%s%04d", prefix, nextNumber);
    }

    private LocalDateTime convertToLocalDateTime(Date date) {
        return date == null ? null
                : date.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
    }

    private LocalDate convertToLocalDate(Date date) {
        return date == null ? null
                : date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    private PatientOutputDTO mapToOutputDTO(Patient patient) {
        return PatientOutputDTO.builder()
                .patientCode(patient.getPatientCode())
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

    private void validatePatientInput(PatientInputDTO dto) {
        Map<String, String> errors = new HashMap<>();

        validateFullName(dto.getFullName(), errors);
        validateEmail(dto.getEmail(), errors);
        validatePhone(dto.getPhone(), errors);
        validateAddress(dto.getAddress(), errors);
        if (dto.getGender() == null)
            errors.put("gender", "Gender is required");
        if (dto.getDateOfBirth() != null)
            validateDateOfBirth(dto.getDateOfBirth().toString(), errors);
        else
            errors.put("dateOfBirth", "Date of birth is required");

        if (!errors.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, errors.toString());
        }
    }

    private void validateFullName(String fullName, Map<String, String> errors) {
        if (fullName == null || fullName.trim().isEmpty()) {
            errors.put("fullName", "Full name is required");
        } else if (!fullName.matches("^[a-zA-Z\\sÀ-ỹ]+$")) {
            errors.put("fullName", "Full name can only contain letters and spaces");
        }
    }

    private void validateEmail(String email, Map<String, String> errors) {
        if (email == null || email.trim().isEmpty()) {
            errors.put("email", "Email is required");
            return;
        }
        String regex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        if (!email.matches(regex)) {
            errors.put("email", "Invalid email format");
        }
    }

    private void validatePhone(String phone, Map<String, String> errors) {
        if (phone == null || phone.trim().isEmpty()) {
            errors.put("phone", "Phone number is required");
            return;
        }
        if (!phone.matches("^(\\+84|0)\\d{9,10}$")) {
            errors.put("phone", "Invalid phone number format (+84 or 0 followed by 9–10 digits)");
        }
    }

    private void validateAddress(String address, Map<String, String> errors) {
        if (address == null || address.trim().isEmpty()) {
            errors.put("address", "Address is required");
        } else if (address.length() > 200) {
            errors.put("address", "Address must not exceed 200 characters");
        }
    }

    private LocalDate validateDateOfBirth(String dateStr, Map<String, String> errors) {
        try {
            LocalDate dob = LocalDate.parse(dateStr.trim());
            LocalDate now = LocalDate.now();
            LocalDate min = LocalDate.of(1900, 1, 1);

            if (dob.isAfter(now)) {
                errors.put("dateOfBirth", "Date of birth cannot be in the future");
            } else if (dob.isBefore(min)) {
                errors.put("dateOfBirth", "Date of birth must be after 1900");
            }
            return dob;
        } catch (Exception e) {
            errors.put("dateOfBirth", "Invalid date format (expected yyyy-MM-dd)");
            return null;
        }
    }
}