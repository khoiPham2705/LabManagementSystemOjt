package com.labmanagement.patient.service;

import com.labmanagement.patient.model.Patient;
import com.labmanagement.patient.repository.PatientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PatientService {

    @Autowired
    private PatientRepository patientRepository;

    /**
     * Create new patient
     */
    public Patient createPatient(Patient data) {
        // Check duplicate email
        Optional<Patient> duplicateEmail = patientRepository.findByEmail(data.getEmail());
        if (duplicateEmail.isPresent()) {
            throw new DuplicateKeyException("A patient with the same email already exists");
        }

        return patientRepository.save(data);
    }

    /**
     * Get all patients
     */
    public List<Patient> getAllPatients() {
        return patientRepository.findAll();
    }

    /**
     * Get one patient by ID
     */
    public Patient getPatientById(String id) {
        return patientRepository.findById(id).orElse(null);
    }

    /**
     * Update patient by ID
     */
    public Patient updatePatient(String id, Patient data) {
        Optional<Patient> optionalPatient = patientRepository.findById(id);
        if (optionalPatient.isEmpty()) return null;

        Patient patient = optionalPatient.get();

        // Check for duplicate email (if changed)
        if (data.getEmail() != null && !data.getEmail().equals(patient.getEmail())) {
            Optional<Patient> duplicate = patientRepository.findByEmailAndIdNot(data.getEmail(), id);
            if (duplicate.isPresent()) {
                throw new DuplicateKeyException("A patient with the same email already exists");
            }
        }

        // Update allowed fields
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
     * Delete patient by ID
     */
    public boolean deletePatient(String id) {
        if (!patientRepository.existsById(id)) return false;
        patientRepository.deleteById(id);
        return true;
    }

   
}
