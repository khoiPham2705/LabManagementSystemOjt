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
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TestResultServiceTest {

    @Mock private TestResultRepository testResultRepository;
    @Mock private TestOrderRepository testOrderRepository;
    @Mock private WebClient warehouseClient;
    @Mock private WebClient instrumentClient;
    @Mock private FlaggingService flaggingService;
    
    @Mock private WebClient.RequestHeadersUriSpec requestHeadersUriSpec;
    @Mock private WebClient.RequestHeadersSpec requestHeadersSpec;
    @Mock private WebClient.ResponseSpec responseSpec;
    
    // ⛔ ĐÃ XÓA: AuditService, InventoryServiceClient

    @InjectMocks
    private TestResultService testResultService;

    @Test
    void testSaveNewResult_ShouldAutoFillReagents_WhenInstrumentFoundById() {
        // 1. Arrange
        TestResultInputDTO input = new TestResultInputDTO();
        input.setOrderCode("ORD-001");
        input.setTestType("MCV");
        input.setValue("85");
        input.setInstrumentId("INST-001"); // HL7 gửi ID
        input.setInstrumentUsed("Analyzer X");
        input.setReagentsUsed(null); // Không gửi Reagent -> Cần Auto-fill
        
        TestOrder mockOrder = new TestOrder();

        // Mock 1: Tìm máy theo ID -> Trả về cấu hình có Reagent ID
        InstrumentResponseDTO mockInstrument = new InstrumentResponseDTO();
        mockInstrument.setId("INST-001");
        mockInstrument.setReagentIds(List.of("REAG-ID-999")); 
        
        when(warehouseClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(anyString())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(InstrumentResponseDTO.class)).thenReturn(Mono.just(mockInstrument));
        
        // Mock 2: Lấy chi tiết thuốc thử (Số Lot) bằng WebClient
        ReagentDetailDTO mockReagentDetail = new ReagentDetailDTO();
        mockReagentDetail.setName("Glucose Auto");
        ReagentDetailDTO.LotNumberObj lotObj = new ReagentDetailDTO.LotNumberObj();
        lotObj.setLotNumber("LOT-AUTO-1");
        mockReagentDetail.setLotNumber(lotObj);
        
        when(instrumentClient.get()).thenReturn(requestHeadersUriSpec);
        when(responseSpec.bodyToMono(ReagentDetailDTO.class)).thenReturn(Mono.just(mockReagentDetail)); 

        // Mock 3: Save DB
        when(testResultRepository.save(any(TestResult.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // 2. Act
        TestResult result = testResultService.saveNewResult(input, "user-test", mockOrder);

        // 3. Assert
        assertNotNull(result);
        assertEquals("INST-001", result.getInstrumentId());
        
        // Kiểm tra Auto-fill
        assertNotNull(result.getReagentsUsed());
        assertEquals(1, result.getReagentsUsed().size());
        
        var savedReagent = result.getReagentsUsed().get(0);
        assertEquals("REAG-ID-999", savedReagent.getReagentId());
        assertEquals("Glucose Auto", savedReagent.getReagentName()); 
        assertEquals("LOT-AUTO-1", savedReagent.getReagentLot());
        
        // Verify
        verify(warehouseClient, times(1)).get();
        verify(instrumentClient, times(1)).get();
    }
}