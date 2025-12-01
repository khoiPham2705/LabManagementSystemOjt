package com.example.iam.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AuditLogServiceTest {

    @InjectMocks
    private AuditLogService auditLogService;

    private Map<String, Object> testData;

    @BeforeEach
    void setUp() {
        auditLogService = new AuditLogService();
        
        testData = new HashMap<>();
        testData.put("id", "123");
        testData.put("name", "Test");
    }

    @Test
    void shouldLogRoleCreatedSuccessfully() {
        // Arrange
        String userId = "admin123";
        String userEmail = "admin@example.com";
        String roleId = "role123";
        String roleName = "Manager";
        String roleCode = "MANAGER";

        // Act & Assert - Should not throw exception
        assertDoesNotThrow(() -> {
            auditLogService.logRoleCreated(userId, userEmail, roleId, roleName, roleCode, testData);
        });
    }

    @Test
    void shouldLogRoleUpdatedSuccessfully() {
        // Arrange
        String userId = "admin123";
        String userEmail = "admin@example.com";
        String roleId = "role123";
        String roleName = "Manager";
        Map<String, Object> beforeData = new HashMap<>();
        beforeData.put("name", "Old Name");
        Map<String, Object> afterData = new HashMap<>();
        afterData.put("name", "New Name");

        // Act & Assert
        assertDoesNotThrow(() -> {
            auditLogService.logRoleUpdated(userId, userEmail, roleId, roleName, beforeData, afterData);
        });
    }

    @Test
    void shouldLogRoleDeletedSuccessfully() {
        // Arrange
        String userId = "admin123";
        String userEmail = "admin@example.com";
        String roleId = "role123";
        String roleName = "Manager";

        // Act & Assert
        assertDoesNotThrow(() -> {
            auditLogService.logRoleDeleted(userId, userEmail, roleId, roleName, testData);
        });
    }

    @Test
    void shouldLogDefaultRoleChangedSuccessfully() {
        // Arrange
        String userId = "admin123";
        String userEmail = "admin@example.com";
        String oldDefaultRoleId = "oldRole123";
        String newDefaultRoleId = "newRole456";
        String newDefaultRoleName = "User";

        // Act & Assert
        assertDoesNotThrow(() -> {
            auditLogService.logDefaultRoleChanged(userId, userEmail, oldDefaultRoleId, newDefaultRoleId, newDefaultRoleName);
        });
    }

    @Test
    void shouldLogDefaultRoleChangedWithNullOldRoleSuccessfully() {
        // Arrange
        String userId = "admin123";
        String userEmail = "admin@example.com";
        String newDefaultRoleId = "newRole456";
        String newDefaultRoleName = "User";

        // Act & Assert
        assertDoesNotThrow(() -> {
            auditLogService.logDefaultRoleChanged(userId, userEmail, null, newDefaultRoleId, newDefaultRoleName);
        });
    }

    @Test
    void shouldLogUserCreatedSuccessfully() {
        // Arrange
        String adminUserId = "admin123";
        String adminEmail = "admin@example.com";
        String userId = "user123";
        String userEmail = "user@example.com";

        // Act & Assert
        assertDoesNotThrow(() -> {
            auditLogService.logUserCreated(adminUserId, adminEmail, userId, userEmail, testData);
        });
    }

    @Test
    void shouldLogUserUpdatedSuccessfully() {
        // Arrange
        String adminUserId = "admin123";
        String adminEmail = "admin@example.com";
        String userId = "user123";
        String userEmail = "user@example.com";
        Map<String, Object> beforeData = new HashMap<>();
        beforeData.put("fullName", "Old Name");
        Map<String, Object> afterData = new HashMap<>();
        afterData.put("fullName", "New Name");

        // Act & Assert
        assertDoesNotThrow(() -> {
            auditLogService.logUserUpdated(adminUserId, adminEmail, userId, userEmail, beforeData, afterData);
        });
    }

    @Test
    void shouldLogUserDeletedSuccessfully() {
        // Arrange
        String adminUserId = "admin123";
        String adminEmail = "admin@example.com";
        String userId = "user123";
        String userEmail = "user@example.com";

        // Act & Assert
        assertDoesNotThrow(() -> {
            auditLogService.logUserDeleted(adminUserId, adminEmail, userId, userEmail, testData);
        });
    }

    @Test
    void shouldLogUserRegisteredSuccessfully() {
        // Arrange
        String userId = "user123";
        String userEmail = "user@example.com";

        // Act & Assert
        assertDoesNotThrow(() -> {
            auditLogService.logUserRegistered(userId, userEmail);
        });
    }

    @Test
    void shouldLogEmailVerifiedSuccessfully() {
        // Arrange
        String userId = "user123";
        String userEmail = "user@example.com";

        // Act & Assert
        assertDoesNotThrow(() -> {
            auditLogService.logEmailVerified(userId, userEmail);
        });
    }

    @Test
    void shouldLogPasswordResetRequestedSuccessfully() {
        // Arrange
        String userId = "user123";
        String userEmail = "user@example.com";

        // Act & Assert
        assertDoesNotThrow(() -> {
            auditLogService.logPasswordResetRequested(userId, userEmail);
        });
    }

    @Test
    void shouldLogPasswordResetCompletedSuccessfully() {
        // Arrange
        String userId = "user123";
        String userEmail = "user@example.com";

        // Act & Assert
        assertDoesNotThrow(() -> {
            auditLogService.logPasswordResetCompleted(userId, userEmail);
        });
    }

    @Test
    void shouldHandleNullDataGracefully() {
        // Arrange
        String userId = "admin123";
        String userEmail = "admin@example.com";
        String roleId = "role123";
        String roleName = "Manager";
        String roleCode = "MANAGER";

        // Act & Assert - Should handle null data without exception
        assertDoesNotThrow(() -> {
            auditLogService.logRoleCreated(userId, userEmail, roleId, roleName, roleCode, null);
        });
    }

    @Test
    void shouldHandleComplexObjectsInAuditLog() {
        // Arrange
        String userId = "admin123";
        String userEmail = "admin@example.com";
        String roleId = "role123";
        String roleName = "Manager";
        
        Map<String, Object> complexData = new HashMap<>();
        complexData.put("privileges", new String[]{"READ", "WRITE", "DELETE"});
        complexData.put("metadata", Map.of("createdBy", "system", "version", 1));

        // Act & Assert
        assertDoesNotThrow(() -> {
            auditLogService.logRoleDeleted(userId, userEmail, roleId, roleName, complexData);
        });
    }
}
