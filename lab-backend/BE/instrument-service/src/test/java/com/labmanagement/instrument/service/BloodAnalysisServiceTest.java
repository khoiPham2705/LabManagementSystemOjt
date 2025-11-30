package com.labmanagement.instrument.service;

import com.labmanagement.instrument.client.TestOrderClient;
import com.labmanagement.instrument.client.WarehouseClient;
import com.labmanagement.instrument.dto.*;
import com.labmanagement.instrument.model.BloodAnalysis;
import com.labmanagement.instrument.repository.BloodAnalysisRepository;
import com.labmanagement.instrument.util.BloodAnalysisValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BloodAnalysisServiceTest {

    @Mock
    private BloodAnalysisRepository bloodAnalysisRepository;

    @Mock
    private TestOrderClient testOrderClient;

    @Mock
    private WarehouseClient warehouseClient;

    @Mock
    private ReagentService reagentService;

    @Mock
    private Hl7BuilderService hl7BuilderService;

    @Mock
    private KafkaTemplate<String, String> kafkaTemplate;

    @InjectMocks
    private BloodAnalysisService bloodAnalysisService;

    private BloodAnalysisInputDTO testInputDTO;
    private TestOrderResponseDTO testOrderResponse;
    private InstrumentResponseDTO testInstrumentResponse;
    private UnitResponseDTO testUnitResponse;
    private ReagentOutputDTO testReagentOutput;
    private BloodAnalysis testBloodAnalysis;

    @BeforeEach
    void setUp() {
        testInputDTO = new BloodAnalysisInputDTO();
        testInputDTO.setOrderId("6927e1babd028408bfe7d0cb");
        testInputDTO.setTestType("CBC");
        testInputDTO.setValue("150");
        testInputDTO.setInstrumentId("692ab6906b0d0d5397d0acef");
        testInputDTO.setUnitOfMeasureId("691029969e0011a9315e73a1");
        testInputDTO.setQuantityUsed("2.5");
        testInputDTO.setReagentId("6915a69c8b38ff10f6e83e83");

        testOrderResponse = new TestOrderResponseDTO();
        testOrderResponse.setOrderId("6927e1babd028408bfe7d0cb");
        testOrderResponse.setOrderCode("ORD-0034");
        testOrderResponse.setTestTypes(Arrays.asList("CBC", "BMP"));

        testInstrumentResponse = new InstrumentResponseDTO();
        testInstrumentResponse.setId("692ab6906b0d0d5397d0acef");
        testInstrumentResponse.setName("Test Instrument");
        testInstrumentResponse.setReagentIds(Arrays.asList("6915a69c8b38ff10f6e83e83", "6915a69c8b38ff10f6e83e84"));

        testUnitResponse = new UnitResponseDTO();
        testUnitResponse.setId("691029969e0011a9315e73a1");
        testUnitResponse.setUnit("mg/dL");

        LotNumberOutputDTO lotNumber = LotNumberOutputDTO.builder()
                .id("6915a69c8b38ff10f6e83e85")
                .lotNumber("LOT-001")
                .build();

        testReagentOutput = ReagentOutputDTO.builder()
                .id("6915a69c8b38ff10f6e83e83")
                .name("Test Reagent")
                .lotNumberId("6915a69c8b38ff10f6e83e85")
                .lotNumber(lotNumber)
                .build();

        ReagentResponseDTO reagentResponse = ReagentResponseDTO.builder()
                .id("6915a69c8b38ff10f6e83e83")
                .name("Test Reagent")
                .lotNumberId("6915a69c8b38ff10f6e83e85")
                .lotNumber("LOT-001")
                .build();

        testBloodAnalysis = BloodAnalysis.builder()
                .id("6915a69c8b38ff10f6e83e86")
                .orderId("6927e1babd028408bfe7d0cb")
                .orderCode("ORD-001")
                .testType("CBC")
                .instrumentId("692ab6906b0d0d5397d0acef")
                .instrumentUsed("Test Instrument")
                .value("150")
                .quantityUsed(2.5)
                .unitOfMeasureId("691029969e0011a9315e73a1")
                .unit("mg/dL")
                .reagentsUsed(Collections.singletonList(reagentResponse))
                .isDeleted(false)
                .build();
    }

    @Test
    void recordBloodAnalysis_Success() throws Exception {
        when(testOrderClient.getTestOrderById("6927e1babd028408bfe7d0cb")).thenReturn(testOrderResponse);
        when(warehouseClient.getInstrumentById("692ab6906b0d0d5397d0acef")).thenReturn(testInstrumentResponse);
        when(warehouseClient.getUnitById("691029969e0011a9315e73a1")).thenReturn(testUnitResponse);
        when(reagentService.getReagentById("6915a69c8b38ff10f6e83e83")).thenReturn(testReagentOutput);
        when(bloodAnalysisRepository.save(any(BloodAnalysis.class))).thenReturn(testBloodAnalysis);
        when(hl7BuilderService.buildOruFromBloodAnalysis(
                anyString(), anyString(), anyString(), anyString(), anyString(),
                anyString(), anyString(), anyString(), anyDouble(), anyString()))
                .thenReturn("HL7_MESSAGE");

        BloodAnalysisOutputDTO result = bloodAnalysisService.recordBloodAnalysis(testInputDTO);

        assertNotNull(result);
        assertEquals("6915a69c8b38ff10f6e83e86", result.getId());
        assertEquals("6927e1babd028408bfe7d0cb", result.getOrderId());
        assertEquals("CBC", result.getTestType());
        verify(bloodAnalysisRepository, times(1)).save(any(BloodAnalysis.class));
        verify(kafkaTemplate, times(1)).send(nullable(String.class), anyString(), anyString());
    }

    @Test
    void recordBloodAnalysis_ValidationError_MissingOrderId() {
        testInputDTO.setOrderId(null);

        assertThrows(BloodAnalysisValidationException.class, 
            () -> bloodAnalysisService.recordBloodAnalysis(testInputDTO));
        verify(bloodAnalysisRepository, never()).save(any(BloodAnalysis.class));
    }

    @Test
    void recordBloodAnalysis_ValidationError_MissingTestType() {
        testInputDTO.setTestType(null);

        assertThrows(BloodAnalysisValidationException.class, 
            () -> bloodAnalysisService.recordBloodAnalysis(testInputDTO));
    }

    @Test
    void recordBloodAnalysis_ValidationError_MissingValue() {
        testInputDTO.setValue(null);

        assertThrows(BloodAnalysisValidationException.class, 
            () -> bloodAnalysisService.recordBloodAnalysis(testInputDTO));
    }

    @Test
    void recordBloodAnalysis_ValidationError_MissingInstrumentId() {
        testInputDTO.setInstrumentId(null);

        assertThrows(BloodAnalysisValidationException.class, 
            () -> bloodAnalysisService.recordBloodAnalysis(testInputDTO));
    }

    @Test
    void recordBloodAnalysis_ValidationError_MissingUnitOfMeasureId() {
        testInputDTO.setUnitOfMeasureId(null);

        assertThrows(BloodAnalysisValidationException.class, 
            () -> bloodAnalysisService.recordBloodAnalysis(testInputDTO));
    }

    @Test
    void recordBloodAnalysis_ValidationError_InvalidQuantityUsed() {
        testInputDTO.setQuantityUsed("invalid");

        when(testOrderClient.getTestOrderById("6927e1babd028408bfe7d0cb")).thenReturn(testOrderResponse);
        when(warehouseClient.getInstrumentById("692ab6906b0d0d5397d0acef")).thenReturn(testInstrumentResponse);
        when(warehouseClient.getUnitById("691029969e0011a9315e73a1")).thenReturn(testUnitResponse);

        assertThrows(BloodAnalysisValidationException.class, 
            () -> bloodAnalysisService.recordBloodAnalysis(testInputDTO));
    }

    @Test
    void recordBloodAnalysis_ValidationError_OrderNotFound() {
        when(testOrderClient.getTestOrderById("6927e1babd028408bfe7d0cb")).thenThrow(new RuntimeException("Order not found"));

        assertThrows(BloodAnalysisValidationException.class, 
            () -> bloodAnalysisService.recordBloodAnalysis(testInputDTO));
    }

    @Test
    void recordBloodAnalysis_ValidationError_InstrumentNotFound() {
        when(testOrderClient.getTestOrderById("6927e1babd028408bfe7d0cb")).thenReturn(testOrderResponse);
        when(warehouseClient.getInstrumentById("692ab6906b0d0d5397d0acef")).thenThrow(new RuntimeException("Instrument not found"));

        assertThrows(BloodAnalysisValidationException.class, 
            () -> bloodAnalysisService.recordBloodAnalysis(testInputDTO));
    }

    @Test
    void recordBloodAnalysis_ValidationError_UnitNotFound() {
        when(testOrderClient.getTestOrderById("6927e1babd028408bfe7d0cb")).thenReturn(testOrderResponse);
        when(warehouseClient.getInstrumentById("692ab6906b0d0d5397d0acef")).thenReturn(testInstrumentResponse);
        when(warehouseClient.getUnitById("691029969e0011a9315e73a1")).thenThrow(new RuntimeException("Unit not found"));

        assertThrows(BloodAnalysisValidationException.class, 
            () -> bloodAnalysisService.recordBloodAnalysis(testInputDTO));
    }

    @Test
    void recordBloodAnalysis_ValidationError_TestTypeNotInOrder() {
        testInputDTO.setTestType("WBG");

        when(testOrderClient.getTestOrderById("6927e1babd028408bfe7d0cb")).thenReturn(testOrderResponse);
        when(warehouseClient.getInstrumentById("692ab6906b0d0d5397d0acef")).thenReturn(testInstrumentResponse);
        when(warehouseClient.getUnitById("691029969e0011a9315e73a1")).thenReturn(testUnitResponse);

        assertThrows(BloodAnalysisValidationException.class, 
            () -> bloodAnalysisService.recordBloodAnalysis(testInputDTO));
    }

    @Test
    void recordBloodAnalysis_ValidationError_ReagentNotInInstrument() {
        testInputDTO.setReagentId("6915a69c8b38ff10f6e83e99");

        when(testOrderClient.getTestOrderById("6927e1babd028408bfe7d0cb")).thenReturn(testOrderResponse);
        when(warehouseClient.getInstrumentById("692ab6906b0d0d5397d0acef")).thenReturn(testInstrumentResponse);
        when(warehouseClient.getUnitById("691029969e0011a9315e73a1")).thenReturn(testUnitResponse);

        assertThrows(BloodAnalysisValidationException.class, 
            () -> bloodAnalysisService.recordBloodAnalysis(testInputDTO));
    }

    @Test
    void recordBloodAnalysis_ValidationError_ReagentNotFound() {
        when(testOrderClient.getTestOrderById("6927e1babd028408bfe7d0cb")).thenReturn(testOrderResponse);
        when(warehouseClient.getInstrumentById("692ab6906b0d0d5397d0acef")).thenReturn(testInstrumentResponse);
        when(warehouseClient.getUnitById("691029969e0011a9315e73a1")).thenReturn(testUnitResponse);
        when(reagentService.getReagentById("6915a69c8b38ff10f6e83e83")).thenReturn(null);

        assertThrows(BloodAnalysisValidationException.class, 
            () -> bloodAnalysisService.recordBloodAnalysis(testInputDTO));
    }

    @Test
    void recordBloodAnalysis_Success_WithoutSpecificReagent() throws Exception {
        testInputDTO.setReagentId(null);

        ReagentOutputDTO reagent2 = ReagentOutputDTO.builder()
                .id("6915a69c8b38ff10f6e83e84")
                .name("Reagent 2")
                .lotNumberId("6915a69c8b38ff10f6e83e87")
                .lotNumber(LotNumberOutputDTO.builder()
                        .id("6915a69c8b38ff10f6e83e87")
                        .lotNumber("LOT-002")
                        .build())
                .build();

        when(testOrderClient.getTestOrderById("6927e1babd028408bfe7d0cb")).thenReturn(testOrderResponse);
        when(warehouseClient.getInstrumentById("692ab6906b0d0d5397d0acef")).thenReturn(testInstrumentResponse);
        when(warehouseClient.getUnitById("691029969e0011a9315e73a1")).thenReturn(testUnitResponse);
        when(reagentService.getReagentsByIds(anyList()))
                .thenReturn(Arrays.asList(testReagentOutput, reagent2));
        when(bloodAnalysisRepository.save(any(BloodAnalysis.class))).thenReturn(testBloodAnalysis);
        when(hl7BuilderService.buildOruFromBloodAnalysis(
                anyString(), anyString(), anyString(), anyString(), anyString(),
                anyString(), anyString(), anyString(), anyDouble(), anyString()))
                .thenReturn("HL7_MESSAGE");

        BloodAnalysisOutputDTO result = bloodAnalysisService.recordBloodAnalysis(testInputDTO);

        assertNotNull(result);
        verify(reagentService, times(1)).getReagentsByIds(anyList());
    }

    @Test
    void recordBloodAnalysis_Success_WithoutQuantityUsed() throws Exception {
        testInputDTO.setQuantityUsed(null);

        when(testOrderClient.getTestOrderById("6927e1babd028408bfe7d0cb")).thenReturn(testOrderResponse);
        when(warehouseClient.getInstrumentById("692ab6906b0d0d5397d0acef")).thenReturn(testInstrumentResponse);
        when(warehouseClient.getUnitById("691029969e0011a9315e73a1")).thenReturn(testUnitResponse);
        when(reagentService.getReagentById("6915a69c8b38ff10f6e83e83")).thenReturn(testReagentOutput);
        when(bloodAnalysisRepository.save(any(BloodAnalysis.class))).thenReturn(testBloodAnalysis);
        when(hl7BuilderService.buildOruFromBloodAnalysis(
                anyString(), anyString(), anyString(), anyString(), anyString(),
                anyString(), anyString(), anyString(), any(), anyString()))
                .thenReturn("HL7_MESSAGE");

        BloodAnalysisOutputDTO result = bloodAnalysisService.recordBloodAnalysis(testInputDTO);

        assertNotNull(result);
        verify(bloodAnalysisRepository, times(1)).save(any(BloodAnalysis.class));
    }

    @Test
    void recordBloodAnalysis_KafkaFailureDoesNotPreventSave() throws Exception {
        when(testOrderClient.getTestOrderById("6927e1babd028408bfe7d0cb")).thenReturn(testOrderResponse);
        when(warehouseClient.getInstrumentById("692ab6906b0d0d5397d0acef")).thenReturn(testInstrumentResponse);
        when(warehouseClient.getUnitById("691029969e0011a9315e73a1")).thenReturn(testUnitResponse);
        when(reagentService.getReagentById("6915a69c8b38ff10f6e83e83")).thenReturn(testReagentOutput);
        when(bloodAnalysisRepository.save(any(BloodAnalysis.class))).thenReturn(testBloodAnalysis);
        when(hl7BuilderService.buildOruFromBloodAnalysis(
                anyString(), anyString(), anyString(), anyString(), anyString(),
                anyString(), anyString(), anyString(), anyDouble(), anyString()))
                .thenReturn("HL7_MESSAGE");
        doThrow(new RuntimeException("Kafka error")).when(kafkaTemplate).send(anyString(), anyString(), anyString());

        BloodAnalysisOutputDTO result = bloodAnalysisService.recordBloodAnalysis(testInputDTO);

        assertNotNull(result);
        verify(bloodAnalysisRepository, times(1)).save(any(BloodAnalysis.class));
    }

    @Test
    void recordBloodAnalysis_Success_WithNoReagentsInInstrument() throws Exception {
        testInputDTO.setReagentId(null);
        testInstrumentResponse.setReagentIds(Collections.emptyList());

        when(testOrderClient.getTestOrderById("6927e1babd028408bfe7d0cb")).thenReturn(testOrderResponse);
        when(warehouseClient.getInstrumentById("692ab6906b0d0d5397d0acef")).thenReturn(testInstrumentResponse);
        when(warehouseClient.getUnitById("691029969e0011a9315e73a1")).thenReturn(testUnitResponse);
        when(bloodAnalysisRepository.save(any(BloodAnalysis.class))).thenReturn(testBloodAnalysis);
        when(hl7BuilderService.buildOruFromBloodAnalysis(
                anyString(), anyString(), anyString(), anyString(), anyString(),
                any(), any(), any(), anyDouble(), anyString()))
                .thenReturn("HL7_MESSAGE");

        BloodAnalysisOutputDTO result = bloodAnalysisService.recordBloodAnalysis(testInputDTO);

        assertNotNull(result);
        verify(reagentService, never()).getReagentById(anyString());
        verify(reagentService, never()).getReagentsByIds(anyList());
    }
}
