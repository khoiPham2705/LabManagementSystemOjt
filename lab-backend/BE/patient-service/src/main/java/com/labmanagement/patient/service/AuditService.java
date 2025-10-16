package com.labmanagement.patient.service;

import com.labmanagement.patient.model.PatientAccessLog;
import com.labmanagement.patient.repository.PatientAccessLogRepository;
import org.springframework.stereotype.Service;

@Service
public class AuditService {

    private final PatientAccessLogRepository logRepository;

    public AuditService(PatientAccessLogRepository logRepository) {
        this.logRepository = logRepository;
    }

    public void recordAccess(String module, String userId, String action, String description) {

        if (userId == null || userId.isBlank()) {
            userId = "anonymous";
        }
        PatientAccessLog log = new PatientAccessLog(module, userId, action, description);
        logRepository.save(log);
    }
}
