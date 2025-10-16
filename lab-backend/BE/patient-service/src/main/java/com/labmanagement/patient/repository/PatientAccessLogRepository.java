package com.labmanagement.patient.repository;

import com.labmanagement.patient.model.PatientAccessLog;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface PatientAccessLogRepository extends MongoRepository<PatientAccessLog, String> {
}
