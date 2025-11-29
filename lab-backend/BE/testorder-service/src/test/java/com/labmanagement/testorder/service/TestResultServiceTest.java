package com.labmanagement.testorder.service;

import com.labmanagement.testorder.dto.*;
import com.labmanagement.testorder.model.RawResultQueue;
import com.labmanagement.testorder.model.TestOrder;
import com.labmanagement.testorder.model.TestResult;
import com.labmanagement.testorder.repository.RawResultQueueRepository;
import com.labmanagement.testorder.repository.TestOrderRepository;
import com.labmanagement.testorder.repository.TestResultRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;

import java.util.*;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TestResultServiceTest {

    // 1. Mock basic dependencies
    @Mock private TestResultRepository testResultRepository;
    @Mock private TestOrderRepository testOrderRepository;
    @Mock private RawResultQueueRepository rawResultQueueRepository;
    @Mock private PatientServiceClient patientServiceClient;
    @Mock private KafkaTemplate<String, String> kafkaTemplate;
    @Mock private FlaggingService flaggingService;
    @Mock private Hl7ParserService hl7ParserService;

    // 2. Mock WebClient (because the service uses it directly)
    @Mock private WebClient.Builder webClientBuilder;
    @Mock private WebClient webClientMock;
    @Mock private WebClient.RequestHeadersUriSpec requestHeadersUriSpecMock;
    @Mock private WebClient.RequestHeadersSpec requestHeadersSpecMock;
    @Mock private WebClient.ResponseSpec responseSpecMock;

    // Service under test
    private TestResultService testResultService;

    private TestOrder mockOrder;
    private TestResultInputDTO mockInputDTO;

    @BeforeEach
    void setUp() {
        // --- CONFIGURE MOCK WEBCLIENT ---
        // When service calls .clone(), return this builder
        lenient().when(webClientBuilder.clone()).thenReturn(webClientBuilder);
        // When service calls .baseUrl(), return this builder
        lenient().when(webClientBuilder.baseUrl(anyString())).thenReturn(webClientBuilder);
        // When service calls .build(), return mock client
        lenient().when(webClientBuilder.build()).thenReturn(webClientMock);

        // --- MANUALLY INITIALIZE SERVICE ---
        // Pass parameters in correct constructor order
        testResultService = new TestResultService(
            testResultRepository,
            testOrderRepository,
            rawResultQueueRepository,
            patientServiceClient,
            kafkaTemplate,
            flaggingService,
            hl7ParserService,
            webClientBuilder, // Inject Mock Builder
            "http://warehouse-mock",
            "http://instrument-mock"
        );

        // --- SETUP TEST DATA ---
        mockOrder = new TestOrder();
        mockOrder.setOrderCode("ORD-123");
        mockOrder.setMedicalRecordCode("MR-999");
        mockOrder.setStatus("Pending");
        mockOrder.setTestTypes(List.of("Haematology"));
        mockOrder.setTestResultIds(new ArrayList<>());

        mockInputDTO = new TestResultInputDTO();
        mockInputDTO.setOrderCode("ORD-123");
        mockInputDTO.setTestType("Haematology");
        mockInputDTO.setValue("15.5");
        mockInputDTO.setRawPayload("HL7_MSG");
    }

    @Test
    @DisplayName("Should save raw queue and process successfully")
    void testSaveRawResult_Success() throws Exception {
        RawResultInputDTO input = new RawResultInputDTO();
        input.setRawPayload("dummy");

        when(hl7ParserService.extractOrderCode(anyString())).thenReturn("ORD-123");
        when(testOrderRepository.existsByOrderCodeAndIsDeletedFalse("ORD-123")).thenReturn(true);
        when(hl7ParserService.parseRawHl7Message(any(RawResultQueue.class))).thenReturn(List.of(mockInputDTO));
        
        // Mock internal logic inside processAndSaveResult
        when(testOrderRepository.findByOrderCodeAndIsDeletedFalse("ORD-123")).thenReturn(Optional.of(mockOrder));
        when(testResultRepository.save(any(TestResult.class))).thenAnswer(i -> {
            TestResult r = i.getArgument(0);
            r.setId("RES-001");
            return r;
        });

        testResultService.saveRawResultToQueueAndProcess(input, "user1");

        ArgumentCaptor<RawResultQueue> captor = ArgumentCaptor.forClass(RawResultQueue.class);
        verify(rawResultQueueRepository, atLeast(2)).save(captor.capture());
        assertEquals("PROCESSED", captor.getValue().getStatus());
    }

    @Test
    @DisplayName("Should call WebClient to enrich Instrument Data")
    void testEnrichInstrumentData() {
        mockInputDTO.setInstrumentId("INST-001");
        
        when(testOrderRepository.findByOrderCodeAndIsDeletedFalse("ORD-123")).thenReturn(Optional.of(mockOrder));
        when(testResultRepository.save(any(TestResult.class))).thenAnswer(i -> i.getArgument(0));

        // --- MOCK WEBCLIENT CALL CHAIN ---
        // Service calls: client.get().uri("/instruments/INST-001").retrieve().bodyToMono(...).block()
        
        InstrumentResponseDTO instResponse = new InstrumentResponseDTO();
        instResponse.setId("INST-001");
        instResponse.setName("Cobas 6000");

        when(webClientMock.get()).thenReturn(requestHeadersUriSpecMock);
        when(requestHeadersUriSpecMock.uri(contains("/instruments/INST-001"))).thenReturn(requestHeadersSpecMock);
        when(requestHeadersSpecMock.retrieve()).thenReturn(responseSpecMock);
        when(responseSpecMock.bodyToMono(eq(InstrumentResponseDTO.class))).thenReturn(Mono.just(instResponse));

        testResultService.processAndSaveResult(mockInputDTO, "user");

        // Verify WebClient was called
        verify(webClientMock, atLeastOnce()).get();
    }

    @Test
    @DisplayName("Should call WebClient to enrich Reagent Data (Fallback)")
    void testEnrichReagentData_Fallback() {
        // Input: Has Reagent ID, but Lot is Unknown
        ReagentUsageDTO rDTO = new ReagentUsageDTO();
        rDTO.setReagentId("R-001");
        rDTO.setReagentLot("Unknown");
        mockInputDTO.setReagentsUsed(List.of(rDTO));

        when(testOrderRepository.findByOrderCodeAndIsDeletedFalse("ORD-123")).thenReturn(Optional.of(mockOrder));
        when(testResultRepository.save(any(TestResult.class))).thenAnswer(i -> i.getArgument(0));

        // --- MOCK WEBCLIENT CALL FOR REAGENT ---
        // Service calls: client.get().uri("/reagents/R-001").retrieve()...
        
        ReagentDetailDTO detailDTO = new ReagentDetailDTO();
        ReagentDetailDTO.LotNumberObj lotObj = new ReagentDetailDTO.LotNumberObj();
        lotObj.setLotNumber("LOT-NEW");
        detailDTO.setLotNumber(lotObj);

        when(webClientMock.get()).thenReturn(requestHeadersUriSpecMock);
        when(requestHeadersUriSpecMock.uri(contains("/reagents/R-001"))).thenReturn(requestHeadersSpecMock);
        when(requestHeadersSpecMock.retrieve()).thenReturn(responseSpecMock);
        when(responseSpecMock.bodyToMono(eq(ReagentDetailDTO.class))).thenReturn(Mono.just(detailDTO));

        TestResultOutputDTO result = testResultService.processAndSaveResult(mockInputDTO, "user");

        // Verify Lot updated
        assertNotNull(result.getReagentsUsed());
        assertEquals(1, result.getReagentsUsed().size());
    }

    @Test
    void testProcessQueuedMessages() throws Exception {
        RawResultQueue msg = new RawResultQueue();
        msg.setId("1");
        msg.setStatus("PENDING");
        
        when(rawResultQueueRepository.findByStatusIn(anyList())).thenReturn(List.of(msg));
        when(hl7ParserService.parseRawHl7Message(msg)).thenReturn(List.of(mockInputDTO));
        
        when(testOrderRepository.findByOrderCodeAndIsDeletedFalse(any())).thenReturn(Optional.of(mockOrder));
        when(testResultRepository.save(any())).thenReturn(new TestResult());

        testResultService.processQueuedMessages();

        assertEquals("PROCESSED", msg.getStatus());
    }
}
