package com.labmanagement.patient.repository;

import com.labmanagement.patient.model.Patient;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PatientRepository extends MongoRepository<Patient, String> {


    Optional<Patient> findByEmailAndIsDeletedFalse(String email);


    Optional<Patient> findByEmailAndIdNotAndIsDeletedFalse(String email, String id);


    List<Patient> findAllByIsDeletedFalse();

    Optional<Patient> findByPatientCodeAndIsDeletedFalse(String id);

    Patient findTopByOrderByPatientCodeDesc();

    Optional<Patient> findByPatientCode(String patientCode);

    Optional<Patient> findByIdAndIsDeletedFalse(String id);

    
 
}
