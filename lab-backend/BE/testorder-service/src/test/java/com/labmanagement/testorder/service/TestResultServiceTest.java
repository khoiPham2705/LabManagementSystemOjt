package com.labmanagement.testorder.service;

import com.labmanagement.testorder.dto.InstrumentResponseDTO;
import com.labmanagement.testorder.dto.ReagentDetailDTO;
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

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TestResultServiceTest {

    @Mock private TestResultRepository testResultRepository;
    @Mock private TestOrderRepository testOrderRepository;
    @Mock private InstrumentServiceClient instrumentClient;
    @Mock private FlaggingService flaggingService;
    // Các mock khác không quan trọng trong test case này có thể bỏ qua hoặc mock leniency

    @InjectMocks
    private TestResultService testResultService;

    @Test
    void testSaveNewResult_ShouldLookupIdAndAutoFillReagents() {
        // 1. Arrange (Chuẩn bị dữ liệu vào)
        TestResultInputDTO input = new TestResultInputDTO();
        input.setOrderCode("ORD-001");
        input.setTestType("MCV");
        input.setValue("85");
        input.setInstrumentUsed("Blood Analyzer X"); // Tên máy từ HL7
        
        TestOrder mockOrder = new TestOrder(); // Order giả để truyền vào

        // --- Mocking Instrument Client ---
        // Giả lập: Tìm thấy máy có ID và 1 Reagent ID
        InstrumentResponseDTO mockInstrument = new InstrumentResponseDTO();
        mockInstrument.setId("INST-ID-123");
        mockInstrument.setName("Blood Analyzer X");
        mockInstrument.setReagentIds(List.of("REAG-ID-999")); 
        
        when(instrumentClient.findInstrumentByName("Blood Analyzer X")).thenReturn(mockInstrument);
        
        // --- Mocking Reagent Detail (Gọi sang Kho) ---
        ReagentDetailDTO mockReagentDetail = new ReagentDetailDTO();
        ReagentDetailDTO.LotNumberObj mockLot = new ReagentDetailDTO.LotNumberObj();
        mockLot.setLotNumber("LOT-ABC");
        mockReagentDetail.setLotNumber(mockLot);
        
        when(instrumentClient.getReagentById("REAG-ID-999")).thenReturn(mockReagentDetail);

        // --- Mocking Repository ---
        when(testResultRepository.save(any(TestResult.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // 2. Act (Chạy hàm)
        TestResult savedResult = testResultService.saveNewResult(input, "user-test", mockOrder);

        // 3. Assert (Kiểm tra logic)
        assertNotNull(savedResult);
        
        // ✅ Kiểm tra xem Tên máy đã được đổi thành ID chưa (hoặc giữ cả 2 tùy logic của bạn)
        assertEquals("INST-ID-123", savedResult.getInstrumentId()); 
        assertEquals("Blood Analyzer X", savedResult.getInstrumentUsed());
        
        // ✅ Kiểm tra xem Reagent có được tự động thêm vào không
        assertEquals(1, savedResult.getReagentsUsed().size());
        assertEquals("REAG-ID-999", savedResult.getReagentsUsed().get(0).getReagentId());
        
        // ✅ Kiểm tra xem có lấy được số Lot từ kho không
        assertEquals("LOT-ABC", savedResult.getReagentsUsed().get(0).getReagentLot());
    }
}