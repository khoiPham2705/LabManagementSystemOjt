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
    
    @InjectMocks
    private TestOrderService testOrderService;

    @Test
    void testReviewOrderWithHl7_ShouldReplaceOldResults() throws Exception {
        // 1. Arrange
        String orderId = "ORDER-ID-1";
        String payload = "Dummy HL7";
        
        // Giả lập Order cũ (đã Completed)
        TestOrder existingOrder = new TestOrder();
        existingOrder.setOrderCode("ORD-001");
        existingOrder.setStatus("Completed");
        existingOrder.setTestResultIds(new ArrayList<>(List.of("RES-OLD-1", "RES-OLD-2")));
        
        when(testOrderRepository.findByIdAndIsDeletedFalse(orderId)).thenReturn(Optional.of(existingOrder));
        
        // Giả lập Parser
        when(hl7ParserService.extractOrderCode(payload)).thenReturn("ORD-001"); // Khớp order code
        
        // Giả lập kết quả mới từ HL7
        TestResultInputDTO newDto = new TestResultInputDTO();
        newDto.setTestType("WBC");
        when(hl7ParserService.parseRawHl7Message(any())).thenReturn(List.of(newDto));

        // Giả lập lưu kết quả mới
        TestResult newResultEntity = new TestResult();
        newResultEntity.setId("RES-NEW-1");
        when(testResultService.saveNewResult(eq(newDto), anyString(), any())).thenReturn(newResultEntity);
        
        // Giả lập lưu Order
        when(testOrderRepository.save(any(TestOrder.class))).thenAnswer(i -> i.getArgument(0));

        // 2. Act
        TestOrderOutputDTO output = testOrderService.reviewOrderWithHl7(orderId, payload, "doctor", "Reviewed");

        // 3. Assert
        
        // ✅ Kiểm tra xem đã gọi lệnh xóa các kết quả cũ chưa
        verify(testResultRepository, times(1)).deleteAllById(List.of("RES-OLD-1", "RES-OLD-2"));
        
        // ✅ Kiểm tra xem đã lưu kết quả mới chưa
        verify(testResultService, times(1)).saveNewResult(any(), any(), any());
        
        // ✅ Kiểm tra xem Order có được cập nhật ID mới không
        assertEquals(1, output.getTestResultIds().size());
        assertEquals("RES-NEW-1", output.getTestResultIds().get(0));
        assertEquals("Reviewed", output.getStatus());
    }
}