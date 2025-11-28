package com.labmanagement.testorder.service;

import com.labmanagement.testorder.repository.RawResultQueueRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

@Service
@RequiredArgsConstructor
@Slf4j
public class DataCleanupService {

    private final RawResultQueueRepository rawResultQueueRepository;

    // ==============================================================
    // 1. AUTO DELETE 
    // ==============================================================
    // Run every 2am
    @Scheduled(cron = "0 0 2 * * ?") 
    public void runScheduledCleanup() {
        log.info("AUTO-CLEANUP: Starting daily job...");
        performCleanup(30); // Hardcode 30 ngày cho Auto
    }

    // ==============================================================
    // 2. MANUAL DELETE 
    // ==============================================================
    public void triggerManualCleanup(int daysToKeep) {
        log.info("MANUAL-CLEANUP: Triggered by user. Days to keep: {}", daysToKeep);
        
        if (daysToKeep < 0) {
            throw new IllegalArgumentException("Days to keep cannot be negative.");
        }
        
        performCleanup(daysToKeep);
    }

    // ==============================================================
    // 3. CORE LOGIC 
    // ==============================================================
    @Transactional
    protected void performCleanup(int daysToKeep) {
        try {
            //  (Threshold)
            LocalDateTime limitTime = LocalDateTime.now().minusDays(daysToKeep);
            Date thresholdDate = Date.from(limitTime.atZone(ZoneId.systemDefault()).toInstant());

            log.info("Cleaning up Raw Results received before: {}", thresholdDate);

            rawResultQueueRepository.deleteByReceivedAtBeforeAndStatus(thresholdDate, "PROCESSED");

            log.info("Cleanup completed successfully.");
        } catch (Exception e) {
            log.error("Cleanup failed due to error: {}", e.getMessage(), e);
            throw e; 
        }
    }
}