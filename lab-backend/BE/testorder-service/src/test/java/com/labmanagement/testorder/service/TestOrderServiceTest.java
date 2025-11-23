package com.labmanagement.testorder.service;

import com.labmanagement.testorder.dto.TestOrderOutputDTO;
import com.labmanagement.testorder.dto.TestResultInputDTO;
import com.labmanagement.testorder.model.TestOrder;
import com.labmanagement.testorder.model.TestResult;
import com.labmanagement.testorder.repository.TestOrderRepository;
import com.labmanagement.testorder.repository.TestResultRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TestOrderServiceTest {

    @Mock private TestOrderRepository testOrderRepository;
    @Mock private TestResultRepository testResultRepository;
    @Mock private Hl7ParserService hl7ParserService;
    @Mock private TestResultService testResultService;
    @Mock private PatientServiceClient patientServiceClient;
    @Mock private ReportService reportService;
    
    // ⛔ ĐÃ XÓA: @Mock private AuditService auditService;

    @InjectMocks
    private TestOrderService testOrderService;

    @Test
    void testReviewOrderWithHl7_Success() throws Exception {
        // 1. Arrange
        String orderId = "ORDER-ID-1";
        String payload = "Dummy HL7";
        
        TestOrder order = new TestOrder();
        order.setOrderCode("ORD-001");
        order.setStatus("Completed");
        order.setTestResultIds(new ArrayList<>(List.of("OLD-RES-1")));

        when(testOrderRepository.findByIdAndIsDeletedFalse(orderId)).thenReturn(Optional.of(order));
        when(hl7ParserService.extractOrderCode(payload)).thenReturn("ORD-001");
        
        TestResultInputDTO newDto = new TestResultInputDTO();
        newDto.setTestType("WBC");
        when(hl7ParserService.parseRawHl7Message(any())).thenReturn(List.of(newDto));

        TestResult newResultEntity = new TestResult();
        newResultEntity.setId("NEW-RES-1");
        
        // Mock saveNewResult (3 tham số)
        when(testResultService.saveNewResult(eq(newDto), anyString(), eq(order))).thenReturn(newResultEntity);
        
        when(testOrderRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        // 2. Act
        TestOrderOutputDTO result = testOrderService.reviewOrderWithHl7(orderId, payload, "doctor", "Reviewed");

        // 3. Assert
        // Kiểm tra xóa kết quả cũ
        verify(testResultRepository, times(1)).deleteAllById(List.of("OLD-RES-1"));
        
        // Kiểm tra lưu kết quả mới
        verify(testResultService, times(1)).saveNewResult(any(), any(), any());
        
        // Kiểm tra cập nhật ID vào Order
        assertEquals(1, result.getTestResultIds().size());
        assertEquals("NEW-RES-1", result.getTestResultIds().get(0));
        assertEquals("Reviewed", result.getStatus());
    }
}