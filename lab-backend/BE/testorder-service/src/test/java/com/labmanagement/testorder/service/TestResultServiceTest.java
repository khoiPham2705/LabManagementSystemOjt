package com.labmanagement.testorder.service;

import com.labmanagement.testorder.dto.InstrumentResponseDTO;
import com.labmanagement.testorder.dto.RawResultInputDTO;
import com.labmanagement.testorder.dto.TestResultInputDTO;
import com.labmanagement.testorder.dto.TestResultOutputDTO;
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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TestResultServiceTest {

    // 1. Giữ nguyên các @Mock
    @Mock private TestResultRepository testResultRepository;
    @Mock private TestOrderRepository testOrderRepository;
    @Mock private RawResultQueueRepository rawResultQueueRepository;
    @Mock private PatientServiceClient patientServiceClient;
    @Mock private KafkaTemplate<String, String> kafkaTemplate;
    @Mock private FlaggingService flaggingService;
    @Mock private Hl7ParserService hl7ParserService;
    @Mock private WebClient.Builder webClientBuilder; // Mock builder

    // Mock các thành phần con của WebClient chain
    @Mock private WebClient webClientMock;
    @Mock private WebClient.RequestHeadersUriSpec requestHeadersUriSpecMock;
    @Mock private WebClient.RequestHeadersSpec requestHeadersSpecMock;
    @Mock private WebClient.ResponseSpec responseSpecMock;

    // 2. XÓA @InjectMocks (vì nó gây lỗi), khai báo biến thường
    private TestResultService testResultService;

    private TestOrder mockOrder;
    private TestResultInputDTO mockInputDTO;

    @BeforeEach
    void setUp() {
        // 3. Cấu hình Mock cho Builder TRƯỚC khi gọi new Service
        // Vì constructor của service sẽ gọi .clone().baseUrl().build() ngay lập tức
        lenient().when(webClientBuilder.clone()).thenReturn(webClientBuilder);
        lenient().when(webClientBuilder.baseUrl(anyString())).thenReturn(webClientBuilder);
        lenient().when(webClientBuilder.build()).thenReturn(webClientMock);

        // 4. Tự gọi Constructor (Manual Injection)
        // Truyền các mock và String dummy vào đúng thứ tự trong file Service gốc
        testResultService = new TestResultService(
            testResultRepository,
            testOrderRepository,
            rawResultQueueRepository,
            patientServiceClient,
            kafkaTemplate,
            flaggingService,
            hl7ParserService,
            webClientBuilder,
            "http://warehouse-mock-url",   // String warehouseUrl
            "http://instrument-mock-url"   // String instrumentUrl
        );

        // --- Setup data test ---
        mockOrder = new TestOrder();
        mockOrder.setOrderCode("ORD-123");
        mockOrder.setMedicalRecordCode("MR-999");
        mockOrder.setStatus("Pending");
        mockOrder.setTestTypes(List.of("Haematology", "Biochemistry"));
        mockOrder.setTestResultIds(new ArrayList<>());

        mockInputDTO = new TestResultInputDTO();
        mockInputDTO.setOrderCode("ORD-123");
        mockInputDTO.setTestType("Haematology");
        mockInputDTO.setValue("15.5");
        mockInputDTO.setRawPayload("HL7_MSG");
    }

    // --- CÁC TEST CASE ---

    @Test
    @DisplayName("Should successfully process valid HL7")
    void testSaveRawResultToQueueAndProcess_Success() throws Exception {
        RawResultInputDTO input = new RawResultInputDTO();
        input.setRawPayload("dummy");

        when(hl7ParserService.extractOrderCode(anyString())).thenReturn("ORD-123");
        when(hl7ParserService.parseRawHl7Message(any(RawResultQueue.class))).thenReturn(List.of(mockInputDTO));
        when(testOrderRepository.existsByOrderCodeAndIsDeletedFalse("ORD-123")).thenReturn(true);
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
    @DisplayName("Should enrich Instrument Data via WebClient")
    void testEnrichInstrumentData() {
        mockInputDTO.setInstrumentId("INST-001");
        
        when(testOrderRepository.findByOrderCodeAndIsDeletedFalse("ORD-123")).thenReturn(Optional.of(mockOrder));
        when(testResultRepository.save(any(TestResult.class))).thenAnswer(i -> i.getArgument(0));

        // Mock hành vi WebClient (đã được inject qua constructor)
        InstrumentResponseDTO instResponse = new InstrumentResponseDTO();
        instResponse.setId("INST-001");
        
        when(webClientMock.get()).thenReturn(requestHeadersUriSpecMock);
        when(requestHeadersUriSpecMock.uri(anyString())).thenReturn(requestHeadersSpecMock);
        when(requestHeadersSpecMock.retrieve()).thenReturn(responseSpecMock);
        when(responseSpecMock.bodyToMono(eq(InstrumentResponseDTO.class))).thenReturn(Mono.just(instResponse));

        testResultService.processAndSaveResult(mockInputDTO, "user");

        verify(webClientMock, times(1)).get();
    }
    
    @Test
    void testProcessQueuedMessages_Recovery() throws Exception {
        RawResultQueue queuedMsg = new RawResultQueue();
        queuedMsg.setId("1");
        queuedMsg.setStatus("PENDING");

        when(rawResultQueueRepository.findByStatusIn(anyList())).thenReturn(List.of(queuedMsg));
        when(hl7ParserService.parseRawHl7Message(queuedMsg)).thenReturn(List.of(mockInputDTO));
        when(testOrderRepository.findByOrderCodeAndIsDeletedFalse(any())).thenReturn(Optional.of(mockOrder));
        when(testResultRepository.save(any())).thenReturn(new TestResult());

        testResultService.processQueuedMessages();

        assertEquals("PROCESSED", queuedMsg.getStatus());
    }
}