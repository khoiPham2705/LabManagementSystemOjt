package com.labmanagement.testorder.service;

import com.labmanagement.testorder.repository.RawResultQueueRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DataCleanupServiceTest {

    @Mock
    private RawResultQueueRepository rawResultQueueRepository;

    @InjectMocks
    private DataCleanupService dataCleanupService;

    @Test
    @DisplayName("performCleanup should execute delete without exception")
    void testPerformCleanup_NoException() {
        assertDoesNotThrow(() -> dataCleanupService.performCleanup(10));

        verify(rawResultQueueRepository, times(1))
                .deleteByReceivedAtBeforeAndStatus(any(Date.class), eq("PROCESSED"));
    }

    @Test
    @DisplayName("performCleanup should throw when repository throws")
    void testPerformCleanup_ThrowsException() {
        doThrow(new RuntimeException("DB ERROR"))
                .when(rawResultQueueRepository)
                .deleteByReceivedAtBeforeAndStatus(any(Date.class), eq("PROCESSED"));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> dataCleanupService.performCleanup(5));

        assertEquals("DB ERROR", ex.getMessage());
    }

    @Test
    @DisplayName("performCleanup with 0 days should still call repository")
    void testPerformCleanup_ZeroDays() {
        assertDoesNotThrow(() -> dataCleanupService.performCleanup(0));

        ArgumentCaptor<Date> dateCaptor = ArgumentCaptor.forClass(Date.class);
        verify(rawResultQueueRepository).deleteByReceivedAtBeforeAndStatus(dateCaptor.capture(), eq("PROCESSED"));

        assertNotNull(dateCaptor.getValue()); // ensure a date was passed
    }

    @Test
    @DisplayName("Manual cleanup should reject negative numbers")
    void testTriggerManualCleanup_InvalidInput() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> dataCleanupService.triggerManualCleanup(-1));

        assertEquals("Days to keep cannot be negative.", ex.getMessage());
    }

    @Test
    @DisplayName("Manual cleanup should call performCleanup")
    void testTriggerManualCleanup_Valid() {
        DataCleanupService spySvc = spy(dataCleanupService);
        doNothing().when(spySvc).performCleanup(7);

        spySvc.triggerManualCleanup(7);

        verify(spySvc, times(1)).performCleanup(7);
    }

    @Test
    @DisplayName("Manual cleanup with 0 days should call performCleanup")
    void testTriggerManualCleanup_ZeroDays() {
        DataCleanupService spySvc = spy(dataCleanupService);
        doNothing().when(spySvc).performCleanup(0);

        spySvc.triggerManualCleanup(0);

        verify(spySvc, times(1)).performCleanup(0);
    }
}
