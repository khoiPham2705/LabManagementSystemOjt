package com.labmanagement.testorder.service;

import com.labmanagement.testorder.dto.*;
import com.labmanagement.testorder.model.TestOrder;
import com.labmanagement.testorder.repository.TestOrderRepository;
import com.labmanagement.testorder.repository.TestResultRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.times;

@ExtendWith(MockitoExtension.class)
@DisplayName("TestOrderService Unit Tests")
class TestOrderServiceTest {

    @Mock private TestOrderRepository testOrderRepository;
    @Mock private PatientServiceClient patientServiceClient;
    @Mock private TestResultRepository testResultRepository;
    @Mock private ReportService reportService;
    @Mock private TestResultService testResultService;
    @Mock private Hl7ParserService hl7ParserService;
    @Mock private KafkaTemplate<String, String> kafkaTemplate;
    @Mock private EmailService emailService;
    @Mock private GeminiServiceClient geminiService;

    @InjectMocks
    private TestOrderService testOrderService;

    private TestOrder sampleOrder;
    private PatientSummaryDTO samplePatient;

    @BeforeEach
    void setUp() {
        sampleOrder = new TestOrder();
        sampleOrder.setId("ORDER-123");
        sampleOrder.setOrderCode("ORD-0001");
        sampleOrder.setPatientCode("PAT-001");
        sampleOrder.setIsDeleted(false);
        sampleOrder.setCreatedAt(new Date());
        
   
        sampleOrder.setPatientName("John Doe"); 

        samplePatient = new PatientSummaryDTO();
        samplePatient.setPatientCode("PAT-001");
        samplePatient.setFullName("John Doe");
        samplePatient.setGender("Male");
        samplePatient.setDateOfBirth(new Date());
    }

    @Nested
    @DisplayName("Generate Order Code Tests")
    class GenerateOrderCodeTests {

        @Test
        @DisplayName("Should generate ORD-0001 when no previous order exists")
        void testGenerateFirstCode() {
            // Given
            given(testOrderRepository.findTopByOrderByOrderCodeDesc()).willReturn(Optional.empty());

            // When
            String code = testOrderService.generateNextOrderCode();

            // Then
            assertEquals("ORD-0001", code);
        }

        @Test
        @DisplayName("Should increment code when previous order exists")
        void testGenerateNextCode() {
            // Given
            TestOrder lastOrder = new TestOrder();
            lastOrder.setOrderCode("ORD-0042");
            given(testOrderRepository.findTopByOrderByOrderCodeDesc()).willReturn(Optional.of(lastOrder));

            // When
            String code = testOrderService.generateNextOrderCode();

            // Then
            assertEquals("ORD-0043", code);
        }
    }

    @Nested
    @DisplayName("Create Test Order Tests")
    class CreateTests {

        @Test
        @DisplayName("Should create order successfully when patient exists")
        void testCreateSuccess() {
            // Given
            TestOrderInputDTO input = new TestOrderInputDTO();
            input.setPatientCode("PAT-001");
            input.setTestTypes(List.of("CBC"));

            given(patientServiceClient.getPatientByCode("PAT-001")).willReturn(Optional.of(samplePatient));
            given(testOrderRepository.save(any(TestOrder.class))).willReturn(sampleOrder);

            // When
            TestOrderOutputDTO result = testOrderService.createTestOrder(input, "doctor");

            // Then
            assertNotNull(result);
            assertEquals("ORD-0001", result.getOrderCode());
            then(testOrderRepository).should(times(1)).save(any(TestOrder.class));
        }

        @Test
        @DisplayName("Should throw BAD_REQUEST when patient not found")
        void testCreateFail_PatientNotFound() {
            // Given
            TestOrderInputDTO input = new TestOrderInputDTO();
            input.setPatientCode("UNKNOWN");

            given(patientServiceClient.getPatientByCode("UNKNOWN")).willReturn(Optional.empty());

            // When & Then
            assertThrows(ResponseStatusException.class, () -> 
                testOrderService.createTestOrder(input, "user")
            );
            
            then(testOrderRepository).shouldHaveNoInteractions();
        }
    }

    @Nested
    @DisplayName("Get Detail Tests")
    class GetDetailTests {

        @Test
        @DisplayName("Should return details when found")
        void testGetDetailSuccess() {
            // Given
            given(testOrderRepository.findByIdAndIsDeletedFalse("ORDER-123")).willReturn(Optional.of(sampleOrder));
            given(patientServiceClient.getPatientByCode("PAT-001")).willReturn(Optional.of(samplePatient));

            // When
            TestOrderOutputDTO result = testOrderService.getDetailedTestOrder("ORDER-123", "user");

            // Then
            assertEquals("ORDER-123", result.getId());
            assertEquals("John Doe", result.getPatientName());
        }

        @Test
        @DisplayName("Should throw NOT_FOUND if order does not exist")
        void testGetDetailNotFound() {
            // Given
            given(testOrderRepository.findByIdAndIsDeletedFalse("INVALID")).willReturn(Optional.empty());

            // When & Then
            assertThrows(ResponseStatusException.class, () -> 
                testOrderService.getDetailedTestOrder("INVALID", "user")
            );
        }
    }

    @Nested
    @DisplayName("Delete Tests")
    class DeleteTests {

        @Test
        @DisplayName("Should soft delete order successfully")
        void testDeleteSuccess() {
            // Given
            given(testOrderRepository.findById("ORDER-123")).willReturn(Optional.of(sampleOrder));

            // When
            testOrderService.deleteTestOrder("ORDER-123", "admin");

            // Then
            assertTrue(sampleOrder.getIsDeleted()); // Verify state change
            assertNotNull(sampleOrder.getDeletedAt());
            then(testOrderRepository).should().save(sampleOrder);
        }

        @Test
        @DisplayName("Should throw CONFLICT if already deleted")
        void testDeleteAlreadyDeleted() {
            // Given
            sampleOrder.setIsDeleted(true);
            given(testOrderRepository.findById("ORDER-123")).willReturn(Optional.of(sampleOrder));

            // When & Then
            assertThrows(ResponseStatusException.class, () -> 
                testOrderService.deleteTestOrder("ORDER-123", "admin")
            );
            
            // Verify save was NOT called again
            then(testOrderRepository).should(times(0)).save(any());
        }
    }
}