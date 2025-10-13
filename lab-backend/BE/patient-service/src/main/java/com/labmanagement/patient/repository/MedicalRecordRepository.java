package com.labmanagement.patient.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import com.labmanagement.patient.model.MedicalRecord;
import java.util.List;
import java.util.Optional;

@Repository
public interface MedicalRecordRepository extends MongoRepository<MedicalRecord, String> {
    List<MedicalRecord> findByPatientIdAndIsDeletedFalse(String patientId);
    Optional<MedicalRecord> findByIdAndIsDeletedFalse(String id);
}
