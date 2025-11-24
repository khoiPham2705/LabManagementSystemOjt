package com.labmanagement.testorder.service;

import com.labmanagement.testorder.dto.InstrumentResponseDTO;
import com.labmanagement.testorder.dto.ReagentDetailDTO;
import com.labmanagement.testorder.dto.TestResultInputDTO;
import com.labmanagement.testorder.model.TestOrder;
import com.labmanagement.testorder.model.TestResult;
import com.labmanagement.testorder.repository.RawResultQueueRepository;
import com.labmanagement.testorder.repository.TestOrderRepository;
import com.labmanagement.testorder.repository.TestResultRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TestResultServiceTest {

    @Mock private TestResultRepository testResultRepository;
    @Mock private TestOrderRepository testOrderRepository;
    @Mock private RawResultQueueRepository rawResultQueueRepository;
    @Mock private PatientServiceClient patientServiceClient;
    @Mock private KafkaTemplate<String, String> kafkaTemplate;
    @Mock private FlaggingService flaggingService;
    @Mock private Hl7ParserService hl7ParserService;
    @Mock private InstrumentServiceClient instrumentClient;

    @InjectMocks
    private TestResultService testResultService;

    private TestOrder mockOrder;

    @BeforeEach
    void setUp() {
        mockOrder = new TestOrder();
        mockOrder.setOrderCode("ORD-001");
        mockOrder.setPatientCode("PAT-001");
        mockOrder.setGender("Male");
    }

    /**
     * Test Case: HL7 KHÔNG gửi Reagent -> Hệ thống KHÔNG tự điền (Vì đã bỏ logic Auto-fill)
     */
    @Test
    void testSaveNewResult_ShouldKeepReagentsEmpty_WhenHl7Missing() {
        // 1. Arrange
        TestResultInputDTO input = new TestResultInputDTO();
        input.setOrderCode("ORD-001");
        input.setTestType("MCV");
        input.setValue("85");
        input.setInstrumentId("INST-001");
        input.setInstrumentUsed("Analyzer X");
        
        // QUAN TRỌNG: Không có Reagent từ HL7
        input.setReagentsUsed(null); 

        // Mock Instrument: Dù tìm thấy máy có cấu hình Reagent...
        InstrumentResponseDTO mockInstrument = new InstrumentResponseDTO();
        mockInstrument.setId("INST-001");
        mockInstrument.setReagentIds(List.of("REAG-999")); 
        
        when(instrumentClient.getInstrumentById("INST-001")).thenReturn(mockInstrument);

        // Mock Repository
        when(testResultRepository.save(any(TestResult.class))).thenAnswer(i -> i.getArgument(0));

        // 2. Act
        TestResult result = testResultService.saveNewResult(input, "user-test", mockOrder);

        // 3. Assert
        assertNotNull(result);
        
        // ✅ Kiểm tra: Reagent list phải RỖNG (0)
        assertTrue(result.getReagentsUsed().isEmpty(), "Reagents should be empty when not provided in HL7");
        
        // Verify: Đảm bảo KHÔNG gọi hàm lấy chi tiết Reagent từ kho
        verify(instrumentClient, never()).getReagentById(anyString());
    }

    /**
     * Test Case: HL7 CÓ gửi Reagent -> Hệ thống lưu đúng Reagent đó
     */
    @Test
    void testSaveNewResult_ShouldSaveReagents_WhenProvidedInHl7() {
        // 1. Arrange
        TestResultInputDTO input = new TestResultInputDTO();
        input.setOrderCode("ORD-001");
        
        // Giả lập HL7 gửi Reagent lên
        var reagentDto = new com.labmanagement.testorder.dto.ReagentUsageDTO();
        reagentDto.setReagentId("REAG-HL7");
        reagentDto.setReagentName("Glucose HL7");
        reagentDto.setReagentLot("LOT-HL7"); // Có số Lot sẵn
        input.setReagentsUsed(List.of(reagentDto));

        // Mock Repository
        when(testResultRepository.save(any(TestResult.class))).thenAnswer(i -> i.getArgument(0));

        // 2. Act
        TestResult result = testResultService.saveNewResult(input, "user-test", mockOrder);

        // 3. Assert
        assertNotNull(result);
        assertEquals(1, result.getReagentsUsed().size());
        
        var saved = result.getReagentsUsed().get(0);
        assertEquals("REAG-HL7", saved.getReagentId());
        assertEquals("Glucose HL7", saved.getReagentName());
        assertEquals("LOT-HL7", saved.getReagentLot());
        
        // Verify: Không cần gọi kho vì HL7 đã đủ thông tin
        verify(instrumentClient, never()).getReagentById(anyString());
    }
}