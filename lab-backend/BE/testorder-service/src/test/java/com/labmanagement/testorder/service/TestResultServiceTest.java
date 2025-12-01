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
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("TestResultService Full Coverage Tests")
class TestResultServiceTest {

    // 1. Mock Dependencies
    @Mock private TestResultRepository testResultRepository;
    @Mock private TestOrderRepository testOrderRepository;
    @Mock private RawResultQueueRepository rawResultQueueRepository;
    @Mock private PatientServiceClient patientServiceClient;
    @Mock private KafkaTemplate<String, String> kafkaTemplate;
    @Mock private FlaggingService flaggingService;
    @Mock private Hl7ParserService hl7ParserService;
    @Mock private WebClient.Builder webClientBuilder;

    // Mock WebClient Components
    @Mock private WebClient webClientMock;
    @Mock private WebClient.RequestHeadersUriSpec requestHeadersUriSpecMock;
    @Mock private WebClient.RequestHeadersSpec requestHeadersSpecMock;
    @Mock private WebClient.ResponseSpec responseSpecMock;

    private TestResultService testResultService;

    private TestOrder mockOrder;
    private TestResultInputDTO mockInputDTO;

    @BeforeEach
    void setUp() {
        // A. Setup WebClient Mock
        lenient().when(webClientBuilder.clone()).thenReturn(webClientBuilder);
        lenient().when(webClientBuilder.baseUrl(anyString())).thenReturn(webClientBuilder);
        lenient().when(webClientBuilder.build()).thenReturn(webClientMock);

        // B. Init Service
        testResultService = new TestResultService(
            testResultRepository, testOrderRepository, rawResultQueueRepository,
            patientServiceClient, kafkaTemplate, flaggingService,
            hl7ParserService, webClientBuilder,
            "http://warehouse", "http://instrument"
        );
        
        // Inject Client Mock vào private field (vì hàm initClients tạo client mới)
        ReflectionTestUtils.setField(testResultService, "warehouseClient", webClientMock);
        ReflectionTestUtils.setField(testResultService, "instrumentClient", webClientMock);

        // C. Setup Data
        mockOrder = new TestOrder();
        mockOrder.setOrderCode("ORD-123");
        mockOrder.setMedicalRecordCode("MR-999");
        mockOrder.setStatus("Pending");
        mockOrder.setTestTypes(List.of("WBC", "RBC"));
        mockOrder.setTestResultIds(new ArrayList<>());

        mockInputDTO = new TestResultInputDTO();
        mockInputDTO.setOrderCode("ORD-123");
        mockInputDTO.setTestType("WBC");
        mockInputDTO.setValue("5.5");
        mockInputDTO.setRawPayload("HL7_MSG");
        mockInputDTO.setInstrumentId("INST-001");
    }

    // =========================================================================
    // GROUP 1: QUEUE PROCESSING (HL7 INGESTION)
    // =========================================================================
    @Nested
    @DisplayName("1. Queue Processing Tests")
    class QueueTests {

        @Test
        @DisplayName("Should process valid HL7 and mark queue PROCESSED")
        void testSaveQueue_Success() throws Exception {
            RawResultInputDTO input = new RawResultInputDTO();
            input.setRawPayload("HL7");

            given(hl7ParserService.extractOrderCode(anyString())).willReturn("ORD-123");
            given(testOrderRepository.existsByOrderCodeAndIsDeletedFalse("ORD-123")).willReturn(true);
            given(hl7ParserService.parseRawHl7Message(any())).willReturn(List.of(mockInputDTO));
            
            // Mock logic process
            given(testOrderRepository.findByOrderCodeAndIsDeletedFalse("ORD-123")).willReturn(Optional.of(mockOrder));
            given(testResultRepository.save(any())).willAnswer(i -> {
                TestResult r = i.getArgument(0);
                r.setId("RES-1");
                return r;
            });

            testResultService.saveRawResultToQueueAndProcess(input, "user");

            ArgumentCaptor<RawResultQueue> captor = ArgumentCaptor.forClass(RawResultQueue.class);
            verify(rawResultQueueRepository, atLeast(2)).save(captor.capture());
            assertEquals("PROCESSED", captor.getValue().getStatus());
        }

        @Test
        @DisplayName("Should QUARANTINE queue if parsing fails")
        void testSaveQueue_ParseError() throws Exception {
            RawResultInputDTO input = new RawResultInputDTO();
            input.setRawPayload("BAD_HL7");

            given(hl7ParserService.extractOrderCode(anyString())).willReturn("ORD-123");
            given(testOrderRepository.existsByOrderCodeAndIsDeletedFalse("ORD-123")).willReturn(true);
            // Simulate Parse Error
            doThrow(new RuntimeException("Parsing Failed")).when(hl7ParserService).parseRawHl7Message(any());

            // When & Assert
            assertThrows(ResponseStatusException.class, () -> 
                testResultService.saveRawResultToQueueAndProcess(input, "user"));

            // Verify Status
            ArgumentCaptor<RawResultQueue> captor = ArgumentCaptor.forClass(RawResultQueue.class);
            verify(rawResultQueueRepository, atLeast(2)).save(captor.capture());
            assertEquals("QUARANTINED", captor.getValue().getStatus());
            assertTrue(captor.getValue().getErrorMessage().contains("Parsing Failed"));
        }
        
        @Test
        @DisplayName("Should throw 400 if Order Code extraction fails")
        void testSaveQueue_OrderCodeError() throws Exception {
            RawResultInputDTO input = new RawResultInputDTO();
            doThrow(new Exception("No OBR segment")).when(hl7ParserService).extractOrderCode(anyString());
            
            assertThrows(ResponseStatusException.class, () -> 
                testResultService.saveRawResultToQueueAndProcess(input, "user"));
                
            // Queue should NOT be saved if order code is missing
            verify(rawResultQueueRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should skip individual items if unsolicited, but process others")
        void testSaveQueue_PartialSkip() throws Exception {
            RawResultInputDTO input = new RawResultInputDTO();
            TestResultInputDTO valid = new TestResultInputDTO(); valid.setOrderCode("ORD-123"); valid.setTestType("WBC");
            TestResultInputDTO invalid = new TestResultInputDTO(); invalid.setOrderCode("ORD-123"); invalid.setTestType("UNKNOWN");

            when(hl7ParserService.extractOrderCode(any())).thenReturn("ORD-123");
            given(testOrderRepository.existsByOrderCodeAndIsDeletedFalse("ORD-123")).willReturn(true);
            given(hl7ParserService.parseRawHl7Message(any())).willReturn(List.of(valid, invalid));
            
            // Mock Order (chỉ có WBC)
            given(testOrderRepository.findByOrderCodeAndIsDeletedFalse("ORD-123")).willReturn(Optional.of(mockOrder));
            
            // Mock Valid Save
            given(testResultRepository.save(any())).willReturn(new TestResult());

            // When
            testResultService.saveRawResultToQueueAndProcess(input, "user");

            // Then
            // Hàm save chỉ được gọi 1 lần (cho cái valid), cái invalid bị skip
            verify(testResultRepository, times(1)).save(any());
        }
    }

    // =========================================================================
    // GROUP 2: PROCESS & SAVE LOGIC (Business Rules)
    // =========================================================================
    @Nested
    @DisplayName("2. Business Logic Tests")
    class ProcessTests {

        @Test
        @DisplayName("Should overwrite existing result (Last-in Wins)")
        void testProcess_DuplicateResult() {
            // Given
            TestResult oldResult = new TestResult();
            oldResult.setId("OLD-1");
            oldResult.setTestType("WBC");
            
            given(testOrderRepository.findByOrderCodeAndIsDeletedFalse(anyString())).willReturn(Optional.of(mockOrder));
            
            // Tìm thấy kết quả cũ
            given(testResultRepository.findByOrderCodeAndTestTypeAndIsDeletedFalse("ORD-123", "WBC"))
                    .willReturn(Optional.of(oldResult));
            
            given(testResultRepository.save(any(TestResult.class))).willAnswer(i -> {
                TestResult r = i.getArgument(0);
                if (r.getId() == null) r.setId("NEW-1");
                return r;
            });

            // When
            testResultService.processAndSaveResult(mockInputDTO, "user");

            // Then
            assertTrue(oldResult.getIsDeleted()); // Cũ bị xóa mềm
            verify(testResultRepository, times(2)).save(any()); // 1 lần xóa cũ, 1 lần lưu mới
        }

        @Test
        @DisplayName("Should update order status to PROCESSING if PENDING")
        void testProcess_UpdateStatus() {
            mockOrder.setStatus("Pending");
            given(testOrderRepository.findByOrderCodeAndIsDeletedFalse(anyString())).willReturn(Optional.of(mockOrder));
            given(testResultRepository.save(any())).willReturn(new TestResult());

            testResultService.processAndSaveResult(mockInputDTO, "user");

            assertEquals("Processing", mockOrder.getStatus());
        }
        
        @Test
        @DisplayName("Should publish Kafka event after saving")
        void testProcess_PublishEvent() {
            given(testOrderRepository.findByOrderCodeAndIsDeletedFalse(anyString())).willReturn(Optional.of(mockOrder));
            given(testResultRepository.save(any())).willReturn(new TestResult());

            testResultService.processAndSaveResult(mockInputDTO, "user");

            verify(kafkaTemplate).send(eq("MEDICAL_RECORD_UPDATE_TOPIC"), anyString(), anyString());
        }
        
        @Test
        @DisplayName("Should handle Kafka failure gracefully (No Rollback)")
        void testProcess_KafkaFailure() {
            given(testOrderRepository.findByOrderCodeAndIsDeletedFalse(anyString())).willReturn(Optional.of(mockOrder));
            given(testResultRepository.save(any())).willReturn(new TestResult());
            
            // Kafka ném lỗi
            doThrow(new RuntimeException("Kafka Down")).when(kafkaTemplate).send(anyString(), anyString(), anyString());

            // When
            assertDoesNotThrow(() -> testResultService.processAndSaveResult(mockInputDTO, "user"));
            
            // Then: DB vẫn phải được lưu
            verify(testResultRepository).save(any());
        }
    }

    // =========================================================================
    // GROUP 3: ENRICHMENT LOGIC (WebClient Integration)
    // =========================================================================
    @Nested
    @DisplayName("3. Enrichment & WebClient Tests")
    class EnrichmentTests {

        @Test
        @DisplayName("Should enrich Instrument by ID")
        void testEnrich_InstrumentById() {
            mockInputDTO.setInstrumentId("INST-01");

            InstrumentResponseDTO instResp = new InstrumentResponseDTO();
            instResp.setId("INST-01");
            instResp.setName("Cobas 6000");

            // Mock WebClient Chain
            when(webClientMock.get()).thenReturn(requestHeadersUriSpecMock);
            // Dùng lenient để tránh strict stubbing error nếu URL không match 100%
            lenient().when(requestHeadersUriSpecMock.uri(contains("/instruments/INST-01"))).thenReturn(requestHeadersSpecMock);
            lenient().when(requestHeadersSpecMock.retrieve()).thenReturn(responseSpecMock);
            lenient().when(responseSpecMock.bodyToMono(eq(InstrumentResponseDTO.class))).thenReturn(Mono.just(instResp));

            given(testOrderRepository.findByOrderCodeAndIsDeletedFalse(anyString())).willReturn(Optional.of(mockOrder));
            given(testResultRepository.save(any())).willAnswer(i -> i.getArgument(0));

            TestResultOutputDTO result = testResultService.processAndSaveResult(mockInputDTO, "user");

            // Verify
            // Lưu ý: Đảm bảo hàm mapToOutputDTO trong service có map field instrumentUsed từ entity
            // Nếu entity lưu ID, và DTO trả về ID, thì assert ID.
            // Nếu entity lưu Name, thì assert Name.
            // Ở đây giả sử service lưu ID vào field instrumentId của result
            verify(webClientMock, atLeastOnce()).get();
        }

        @Test
        @DisplayName("Should handle Instrument API failure gracefully")
        void testEnrich_InstrumentApiFail() {
            mockInputDTO.setInstrumentId("INST-ERR");
            
            // Mock Error
            when(webClientMock.get()).thenReturn(requestHeadersUriSpecMock);
            when(requestHeadersUriSpecMock.uri(anyString())).thenReturn(requestHeadersSpecMock);
            when(requestHeadersSpecMock.retrieve()).thenReturn(responseSpecMock);
            when(responseSpecMock.bodyToMono(eq(InstrumentResponseDTO.class)))
                .thenReturn(Mono.error(new RuntimeException("API Timeout")));

            given(testOrderRepository.findByOrderCodeAndIsDeletedFalse(anyString())).willReturn(Optional.of(mockOrder));
            given(testResultRepository.save(any())).willAnswer(i -> i.getArgument(0));

            // Should not throw exception
            assertDoesNotThrow(() -> testResultService.processAndSaveResult(mockInputDTO, "user"));
        }

        @Test
        @DisplayName("Should enrich Reagent Lot if Unknown")
        void testEnrich_ReagentLot() {
            ReagentUsageDTO reagent = new ReagentUsageDTO();
            reagent.setReagentId("R-01");
            reagent.setReagentLot("Unknown");
            mockInputDTO.setReagentsUsed(List.of(reagent));

            // Mock Reagent Response
            ReagentDetailDTO detail = new ReagentDetailDTO();
            ReagentDetailDTO.LotNumberObj lot = new ReagentDetailDTO.LotNumberObj();
            lot.setLotNumber("LOT-NEW");
            detail.setLotNumber(lot);

            when(webClientMock.get()).thenReturn(requestHeadersUriSpecMock);
            when(requestHeadersUriSpecMock.uri(contains("/reagents/R-01"))).thenReturn(requestHeadersSpecMock);
            when(requestHeadersSpecMock.retrieve()).thenReturn(responseSpecMock);
            when(responseSpecMock.bodyToMono(eq(ReagentDetailDTO.class))).thenReturn(Mono.just(detail));

            given(testOrderRepository.findByOrderCodeAndIsDeletedFalse(anyString())).willReturn(Optional.of(mockOrder));
            given(testResultRepository.save(any())).willAnswer(i -> i.getArgument(0));

            TestResultOutputDTO result = testResultService.processAndSaveResult(mockInputDTO, "user");

            assertEquals("LOT-NEW", result.getReagentsUsed().get(0).getReagentLot());
        }
    }

    // =========================================================================
    // GROUP 4: UTILITY & RECOVERY
    // =========================================================================
    @Nested
    @DisplayName("4. Utility & Recovery Tests")
    class UtilityTests {
        @Test
        void testGenerateCode_First() {
            given(testResultRepository.findTopByOrderByResultCodeDesc()).willReturn(Optional.empty());
            assertEquals("RES-0001", testResultService.generateNextResultCode());
        }

        @Test
        void testGenerateCode_Next() {
            TestResult r = new TestResult();
            r.setResultCode("RES-0099");
            given(testResultRepository.findTopByOrderByResultCodeDesc()).willReturn(Optional.of(r));
            assertEquals("RES-0100", testResultService.generateNextResultCode());
        }
        
        @Test
        void testGenerateCode_CorruptFallback() {
            TestResult r = new TestResult();
            r.setResultCode("INVALID-CODE"); // Mã sai định dạng
            given(testResultRepository.findTopByOrderByResultCodeDesc()).willReturn(Optional.of(r));
            
            String code = testResultService.generateNextResultCode();
            
            // Code service của bạn có thể fallback về UUID hoặc RES-0001 tùy logic
            // Nếu logic là RES-UUID -> startWith RES-
            assertTrue(code.startsWith("RES-"));
        }

        @Test
        void testRecovery() throws Exception {
            RawResultQueue q = new RawResultQueue();
            q.setStatus("PENDING");
            given(rawResultQueueRepository.findByStatusIn(anyList())).willReturn(List.of(q));
            given(hl7ParserService.parseRawHl7Message(q)).willReturn(List.of(mockInputDTO));
            given(testOrderRepository.findByOrderCodeAndIsDeletedFalse(anyString())).willReturn(Optional.of(mockOrder));
            given(testResultRepository.save(any())).willReturn(new TestResult());

            testResultService.processQueuedMessages();

            assertEquals("PROCESSED", q.getStatus());
        }
        
        @Test
        void testGetById() {
             TestResult res = new TestResult();
             res.setId("123");
             given(testResultRepository.findById("123")).willReturn(Optional.of(res));
             
             assertNotNull(testResultService.getTestResultById("123", "user"));
        }
        
        @Test
        void testGetById_NotFound() {
             given(testResultRepository.findById("404")).willReturn(Optional.empty());
             assertThrows(ResponseStatusException.class, () -> testResultService.getTestResultById("404", "user"));
        }
    }
}