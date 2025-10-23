package com.labmanagement.testorder.service;

import com.labmanagement.testorder.model.TestOrderAccessLog;
import com.labmanagement.testorder.repository.TestOrderAccessLogRepository;
import org.springframework.stereotype.Service;

@Service
public class AuditService {
    private final TestOrderAccessLogRepository logRepository;

    public AuditService(TestOrderAccessLogRepository logRepository) {
        this.logRepository = logRepository;
    }

    public void recordAccess(String module, String userId, String action, String description) {

        if (userId == null || userId.isBlank()) {
            userId = "anonymous";
        }
        TestOrderAccessLog log = new TestOrderAccessLog(module, userId, action, description);
        logRepository.save(log);
    }
}
