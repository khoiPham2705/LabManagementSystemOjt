package com.example.iam.service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Centralized Audit Logging Service
 * All logs are written to a unified file for monitoring service to collect
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuditLogService {
    
    private static final String AUDIT_LOGGER_NAME = "IAM-AUDIT";
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private final ObjectMapper objectMapper;
    
    public AuditLogService() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
    }
    
    /**
     * Log role creation event
     */
    public void logRoleCreated(String userId, String userEmail, String roleId, String roleName, String roleCode, Object roleData) {
        AuditLog auditLog = AuditLog.builder()
            .timestamp(LocalDateTime.now())
            .action("ROLE_CREATED")
            .entityType("ROLE")
            .entityId(roleId)
            .userId(userId)
            .userEmail(userEmail)
            .details("Created role: " + roleName + " (" + roleCode + ")")
            .afterData(toJson(roleData))
            .build();
        
        log.info("[{}] {}", AUDIT_LOGGER_NAME, toJson(auditLog));
    }
    
    /**
     * Log role update event with before/after data
     */
    public void logRoleUpdated(String userId, String userEmail, String roleId, String roleName, Object beforeData, Object afterData) {
        AuditLog auditLog = AuditLog.builder()
            .timestamp(LocalDateTime.now())
            .action("ROLE_UPDATED")
            .entityType("ROLE")
            .entityId(roleId)
            .userId(userId)
            .userEmail(userEmail)
            .details("Updated role: " + roleName)
            .beforeData(toJson(beforeData))
            .afterData(toJson(afterData))
            .build();
        
        log.info("[{}] {}", AUDIT_LOGGER_NAME, toJson(auditLog));
    }
    
    /**
     * Log role deletion event
     */
    public void logRoleDeleted(String userId, String userEmail, String roleId, String roleName, Object roleData) {
        AuditLog auditLog = AuditLog.builder()
            .timestamp(LocalDateTime.now())
            .action("ROLE_DELETED")
            .entityType("ROLE")
            .entityId(roleId)
            .userId(userId)
            .userEmail(userEmail)
            .details("Deleted role: " + roleName)
            .beforeData(toJson(roleData))
            .build();
        
        log.info("[{}] {}", AUDIT_LOGGER_NAME, toJson(auditLog));
    }
    
    /**
     * Log default role change event
     */
    public void logDefaultRoleChanged(String userId, String userEmail, String oldDefaultRoleId, String newDefaultRoleId, String newDefaultRoleName) {
        AuditLog auditLog = AuditLog.builder()
            .timestamp(LocalDateTime.now())
            .action("DEFAULT_ROLE_CHANGED")
            .entityType("ROLE")
            .entityId(newDefaultRoleId)
            .userId(userId)
            .userEmail(userEmail)
            .details("Changed default role to: " + newDefaultRoleName)
            .beforeData(oldDefaultRoleId != null ? "{\"oldDefaultRoleId\":\"" + oldDefaultRoleId + "\"}" : null)
            .afterData("{\"newDefaultRoleId\":\"" + newDefaultRoleId + "\"}")
            .build();
        
        log.info("[{}] {}", AUDIT_LOGGER_NAME, toJson(auditLog));
    }
    
    /**
     * Log user creation event
     */
    public void logUserCreated(String adminUserId, String adminEmail, String userId, String userEmail, Object userData) {
        AuditLog auditLog = AuditLog.builder()
            .timestamp(LocalDateTime.now())
            .action("USER_CREATED")
            .entityType("USER")
            .entityId(userId)
            .userId(adminUserId)
            .userEmail(adminEmail)
            .details("Created user: " + userEmail)
            .afterData(toJson(userData))
            .build();
        
        log.info("[{}] {}", AUDIT_LOGGER_NAME, toJson(auditLog));
    }
    
    /**
     * Log user update event
     */
    public void logUserUpdated(String adminUserId, String adminEmail, String userId, String userEmail, Object beforeData, Object afterData) {
        AuditLog auditLog = AuditLog.builder()
            .timestamp(LocalDateTime.now())
            .action("USER_UPDATED")
            .entityType("USER")
            .entityId(userId)
            .userId(adminUserId)
            .userEmail(adminEmail)
            .details("Updated user: " + userEmail)
            .beforeData(toJson(beforeData))
            .afterData(toJson(afterData))
            .build();
        
        log.info("[{}] {}", AUDIT_LOGGER_NAME, toJson(auditLog));
    }
    
    /**
     * Log user deletion event
     */
    public void logUserDeleted(String adminUserId, String adminEmail, String userId, String userEmail, Object userData) {
        AuditLog auditLog = AuditLog.builder()
            .timestamp(LocalDateTime.now())
            .action("USER_DELETED")
            .entityType("USER")
            .entityId(userId)
            .userId(adminUserId)
            .userEmail(adminEmail)
            .details("Deleted user: " + userEmail)
            .beforeData(toJson(userData))
            .build();
        
        log.info("[{}] {}", AUDIT_LOGGER_NAME, toJson(auditLog));
    }
    
    /**
     * Log user registration event
     */
    public void logUserRegistered(String userId, String userEmail) {
        AuditLog auditLog = AuditLog.builder()
            .timestamp(LocalDateTime.now())
            .action("USER_REGISTERED")
            .entityType("USER")
            .entityId(userId)
            .userId(userId)
            .userEmail(userEmail)
            .details("User registered: " + userEmail)
            .build();
        
        log.info("[{}] {}", AUDIT_LOGGER_NAME, toJson(auditLog));
    }
    
    /**
     * Log email verification event
     */
    public void logEmailVerified(String userId, String userEmail) {
        AuditLog auditLog = AuditLog.builder()
            .timestamp(LocalDateTime.now())
            .action("EMAIL_VERIFIED")
            .entityType("USER")
            .entityId(userId)
            .userId(userId)
            .userEmail(userEmail)
            .details("Email verified: " + userEmail)
            .build();
        
        log.info("[{}] {}", AUDIT_LOGGER_NAME, toJson(auditLog));
    }
    
    /**
     * Log password reset request event
     */
    public void logPasswordResetRequested(String userId, String userEmail) {
        AuditLog auditLog = AuditLog.builder()
            .timestamp(LocalDateTime.now())
            .action("PASSWORD_RESET_REQUESTED")
            .entityType("USER")
            .entityId(userId)
            .userId(userId)
            .userEmail(userEmail)
            .details("Password reset requested: " + userEmail)
            .build();
        
        log.info("[{}] {}", AUDIT_LOGGER_NAME, toJson(auditLog));
    }
    
    /**
     * Log password reset completed event
     */
    public void logPasswordResetCompleted(String userId, String userEmail) {
        AuditLog auditLog = AuditLog.builder()
            .timestamp(LocalDateTime.now())
            .action("PASSWORD_RESET_COMPLETED")
            .entityType("USER")
            .entityId(userId)
            .userId(userId)
            .userEmail(userEmail)
            .details("Password reset completed: " + userEmail)
            .build();
        
        log.info("[{}] {}", AUDIT_LOGGER_NAME, toJson(auditLog));
    }
    
    private String toJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            return "{}";
        }
    }
    
    /**
     * Internal Audit Log structure
     */
    @lombok.Data
    @lombok.Builder
    private static class AuditLog {
        private LocalDateTime timestamp;
        private String action;
        private String entityType;
        private String entityId;
        private String userId;
        private String userEmail;
        private String details;
        private String beforeData;
        private String afterData;
    }
}
