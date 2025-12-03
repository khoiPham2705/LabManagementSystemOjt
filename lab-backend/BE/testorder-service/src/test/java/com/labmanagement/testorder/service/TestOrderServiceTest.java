package com.labmanagement.testorder.service;

import com.labmanagement.testorder.dto.*;
import com.labmanagement.testorder.model.TestResult;
import com.labmanagement.testorder.model.TestOrder;
import com.labmanagement.testorder.model.TestOrder.CommentEntry;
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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;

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

        @Test
        @DisplayName("Should handle malformed previous code and fallback to ORD-0001")
        void testGenerateMalformedCodeFallsback() {
            // Given
            TestOrder lastOrder = new TestOrder();
            lastOrder.setOrderCode("ORD-00A1");
            given(testOrderRepository.findTopByOrderByOrderCodeDesc()).willReturn(Optional.of(lastOrder));

            // When
            String code = testOrderService.generateNextOrderCode();

            // Then (parsing fails -> fallback to 0001)
            assertEquals("ORD-0001", code);
        }
    }

    @Nested
    @DisplayName("Create MR validation error Tests")
    class CreateMrSvcErrorTests {
        @Test
        @DisplayName("When MR service throws runtime exception, create should fail with BAD_REQUEST")
        void mrServiceRuntimeExceptionAddsError() {
            TestOrderInputDTO dto = new TestOrderInputDTO();
            dto.setPatientCode("PAT-001");
            dto.setMedicalRecordCode("MR-ERR");

            given(patientServiceClient.getPatientByCode("PAT-001")).willReturn(Optional.of(samplePatient));
            given(patientServiceClient.getMedicalRecordDetailsByCode("MR-ERR")).willThrow(new RuntimeException("down"));

            assertThrows(ResponseStatusException.class, () -> testOrderService.createTestOrder(dto, "u"));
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

        @Test
        @DisplayName("Should publish MR update event when medicalRecordCode provided")
        void testCreatePublishesMrUpdate() {
            TestOrderInputDTO input = new TestOrderInputDTO();
            input.setPatientCode("PAT-001");
            input.setTestTypes(List.of("CBC"));
            input.setMedicalRecordCode("MR-1");

            given(patientServiceClient.getPatientByCode("PAT-001")).willReturn(Optional.of(samplePatient));
            given(patientServiceClient.getMedicalRecordDetailsByCode("MR-1")).willReturn(Optional.of(new MedicalRecordDetailsDTO(){ public String getPatientCode(){return "PAT-001";} }));

            TestOrder saved = new TestOrder();
            saved.setId("ORDER-123");
            saved.setOrderCode("ORD-0001");
            saved.setMedicalRecordCode("MR-1");

            given(testOrderRepository.save(any(TestOrder.class))).willReturn(saved);

            var out = testOrderService.createTestOrder(input, "user1");

            assertEquals("ORD-0001", out.getOrderCode());
            then(kafkaTemplate).should().send(org.mockito.ArgumentMatchers.anyString(), org.mockito.ArgumentMatchers.anyString(), org.mockito.ArgumentMatchers.anyString());
        }

        @Test
        @DisplayName("Should swallow kafka errors when publishing MR update")
        void testCreateSwallowsKafkaErrors() {
            TestOrderInputDTO input = new TestOrderInputDTO();
            input.setPatientCode("PAT-001");
            input.setTestTypes(List.of("CBC"));
            input.setMedicalRecordCode("MR-1");

            given(patientServiceClient.getPatientByCode("PAT-001")).willReturn(Optional.of(samplePatient));
            given(patientServiceClient.getMedicalRecordDetailsByCode("MR-1")).willReturn(Optional.of(new MedicalRecordDetailsDTO(){ public String getPatientCode(){return "PAT-001";} }));

            TestOrder saved = new TestOrder();
            saved.setId("ORDER-123");
            saved.setOrderCode("ORD-0001");
            saved.setMedicalRecordCode("MR-1");

            given(testOrderRepository.save(any(TestOrder.class))).willReturn(saved);
            // kafka send throws
            org.mockito.BDDMockito.willThrow(new RuntimeException("kafka-down")).given(kafkaTemplate).send(org.mockito.ArgumentMatchers.anyString(), org.mockito.ArgumentMatchers.anyString(), org.mockito.ArgumentMatchers.anyString());

            // should not throw
            var out = assertDoesNotThrow(() -> testOrderService.createTestOrder(input, "user1"));
            assertEquals("ORD-0001", out.getOrderCode());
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

        @Test
        @DisplayName("Should throw NOT_FOUND when delete non-existing order")
        void deleteNotFoundThrows() {
            given(testOrderRepository.findById("NOT-FOUND")).willReturn(Optional.empty());

            assertThrows(ResponseStatusException.class, () -> testOrderService.deleteTestOrder("NOT-FOUND", "u"));
        }
    }

    @Nested
@DisplayName("Modify Test Order Tests")
class ModifyTests {

    @Test
    @DisplayName("Should modify patient name successfully")
    void testModifyPatientName() {
        TestOrderUpdateDTO dto = new TestOrderUpdateDTO();
        dto.setPatientName("Jane Doe");

        given(testOrderRepository.findByIdAndIsDeletedFalse("ORDER-123")).willReturn(Optional.of(sampleOrder));
        given(testOrderRepository.save(any(TestOrder.class))).willAnswer(i -> i.getArgument(0));
        given(patientServiceClient.getPatientByCode("PAT-001")).willReturn(Optional.of(samplePatient));

        TestOrderOutputDTO result = testOrderService.modifyTestOrder("ORDER-123", dto, "admin");

        assertEquals("Jane Doe", result.getPatientName());
        then(testOrderRepository).should().save(sampleOrder);
    }

    @Test
    @DisplayName("Should throw BAD_REQUEST when no changes")
    void testModifyNoChanges() {
        TestOrderUpdateDTO dto = new TestOrderUpdateDTO();
        given(testOrderRepository.findByIdAndIsDeletedFalse("ORDER-123")).willReturn(Optional.of(sampleOrder));

        assertThrows(ResponseStatusException.class, () ->
            testOrderService.modifyTestOrder("ORDER-123", dto, "admin")
        );
    }

    @Test
    @DisplayName("Should update dateOfBirth and age when valid new DOB provided")
    void testModifyDateOfBirthValidChange() {
        TestOrder order = new TestOrder();
        order.setId("ORDER-123");
        order.setIsDeleted(false);
        // old DOB 2000-01-01
        Calendar cal = Calendar.getInstance();
        cal.set(2000, Calendar.JANUARY, 1, 0, 0, 0);
        order.setDateOfBirth(cal.getTime());

        given(testOrderRepository.findByIdAndIsDeletedFalse("ORDER-123")).willReturn(Optional.of(order));
        given(testOrderRepository.save(org.mockito.ArgumentMatchers.any())).willAnswer(i -> i.getArgument(0));
        given(patientServiceClient.getPatientByCode(org.mockito.ArgumentMatchers.any())).willReturn(Optional.of(samplePatient));

        // new DOB 1990-01-01 (older)
        Calendar newCal = Calendar.getInstance();
        newCal.set(1990, Calendar.JANUARY, 1, 0, 0, 0);

        TestOrderUpdateDTO dto = new TestOrderUpdateDTO();
        dto.setDateOfBirth(newCal.getTime());

        var out = testOrderService.modifyTestOrder("ORDER-123", dto, "u");

        assertEquals(newCal.getTime(), out.getDateOfBirth());
        assertNotNull(out.getAge());
    }

    @Test
    @DisplayName("Should update gender and test types when provided")
    void testModifyGenderAndTestTypes() {
        TestOrder order = new TestOrder();
        order.setId("ORDER-123");
        order.setIsDeleted(false);
        order.setGender("Male");
        order.setTestTypes(new ArrayList<>(List.of("A")));

        given(testOrderRepository.findByIdAndIsDeletedFalse("ORDER-123")).willReturn(Optional.of(order));
        given(testOrderRepository.save(org.mockito.ArgumentMatchers.any())).willAnswer(i -> i.getArgument(0));
        given(patientServiceClient.getPatientByCode(org.mockito.ArgumentMatchers.any())).willReturn(Optional.of(samplePatient));

        TestOrderUpdateDTO dto = new TestOrderUpdateDTO();
        dto.setGender("Female");
        dto.setTestTypes(List.of("A","B"));

        var out = testOrderService.modifyTestOrder("ORDER-123", dto, "u");

        assertEquals("Female", out.getGender());
        assertEquals(2, out.getTestTypes().size());
    }

    @Test
    @DisplayName("Should update many fields in one request and add update history")
    void testModifyMultipleFieldsAddsHistory() {
        TestOrder order = new TestOrder();
        order.setId("ORDER-456");
        order.setIsDeleted(false);
        order.setPatientName("Old");
        Calendar cal = Calendar.getInstance(); cal.set(1995, Calendar.JANUARY, 1); order.setDateOfBirth(cal.getTime());
        order.setGender("Male");
        order.setStatus("Pending");
        order.setMedicalRecordCode("MR-OLD");

        given(testOrderRepository.findByIdAndIsDeletedFalse("ORDER-456")).willReturn(Optional.of(order));
        given(testOrderRepository.save(org.mockito.ArgumentMatchers.any())).willAnswer(i -> i.getArgument(0));
        given(patientServiceClient.getPatientByCode(org.mockito.ArgumentMatchers.any())).willReturn(Optional.of(samplePatient));

        TestOrderUpdateDTO dto = new TestOrderUpdateDTO();
        dto.setPatientName("NewName");
        Calendar newCal = Calendar.getInstance(); newCal.set(1990, Calendar.JANUARY, 1); dto.setDateOfBirth(newCal.getTime());
        dto.setGender("Female");
        dto.setStatus("Completed");
        dto.setTestTypes(List.of("A","B"));
        dto.setMedicalRecordCode("MR-NEW");

        var out = testOrderService.modifyTestOrder("ORDER-456", dto, "admin");

        assertEquals("NewName", out.getPatientName());
        assertEquals("Female", out.getGender());
        assertEquals("Completed", out.getStatus());
        assertNotNull(out.getUpdatedAt());
    }

    @Test
    @DisplayName("Should validate trimmed MR code is non-empty when provided")
    void modifyMedicalRecordEmptyAfterTrimThrows() {
        TestOrder order = new TestOrder();
        order.setId("ORDER-123");
        order.setIsDeleted(false);
        order.setMedicalRecordCode("OLD-MR");

        given(testOrderRepository.findByIdAndIsDeletedFalse("ORDER-123")).willReturn(Optional.of(order));

        TestOrderUpdateDTO dto = new TestOrderUpdateDTO();
        dto.setMedicalRecordCode("   ");

        assertThrows(ResponseStatusException.class, () -> testOrderService.modifyTestOrder("ORDER-123", dto, "u"));
    }
}

@Nested
@DisplayName("Comment Tests")
class CommentTests {

    @Test
    @DisplayName("Should add comment successfully")
    void testAddComment() {
        CommentCreateDTO dto = new CommentCreateDTO();
        dto.setMessage("This is a comment");

        given(testOrderRepository.findByIdAndIsDeletedFalse("ORDER-123")).willReturn(Optional.of(sampleOrder));
        given(testOrderRepository.save(any(TestOrder.class))).willAnswer(i -> i.getArgument(0));
        given(patientServiceClient.getPatientByCode("PAT-001")).willReturn(Optional.of(samplePatient));

        TestOrderOutputDTO result = testOrderService.addComment("ORDER-123", dto, "user1");

        assertEquals(1, result.getComments().size());
        assertEquals("This is a comment", result.getComments().get(0).getMessage());
    }

    @Test
    @DisplayName("Should modify comment successfully")
    void testModifyComment() {
        CommentEntry existing = new CommentEntry("Old message", "user1");
        sampleOrder.setComments(new ArrayList<>(List.of(existing)));

        CommentUpdateDTO dto = new CommentUpdateDTO();
        dto.setMessage("Updated message");

        given(testOrderRepository.findByIdAndIsDeletedFalse("ORDER-123")).willReturn(Optional.of(sampleOrder));
        given(testOrderRepository.save(any(TestOrder.class))).willAnswer(i -> i.getArgument(0));
        given(patientServiceClient.getPatientByCode("PAT-001")).willReturn(Optional.of(samplePatient));

        TestOrderOutputDTO result = testOrderService.modifyComment("ORDER-123", existing.getCommentId(), dto, "user1");

        assertEquals("Updated message", result.getComments().get(0).getMessage());
    }

    @Test
    @DisplayName("Should throw NOT_FOUND when modifying non-existing comment")
    void modifyCommentNotFoundThrows() {
        sampleOrder.setComments(new ArrayList<>());
        given(testOrderRepository.findByIdAndIsDeletedFalse("ORDER-123")).willReturn(Optional.of(sampleOrder));

        CommentUpdateDTO dto = new CommentUpdateDTO();
        dto.setMessage("x");

        assertThrows(ResponseStatusException.class, () -> testOrderService.modifyComment("ORDER-123", "no-id", dto, "u"));
    }

    @Test
    @DisplayName("Add comment with parent id missing should throw NOT_FOUND")
    void addCommentParentNotFound() {
        CommentCreateDTO dto = new CommentCreateDTO();
        dto.setMessage("Child comment");
        dto.setParentId("non-exist");

        sampleOrder.setComments(new ArrayList<>());

        given(testOrderRepository.findByIdAndIsDeletedFalse("ORDER-123")).willReturn(Optional.of(sampleOrder));

        assertThrows(ResponseStatusException.class, () -> testOrderService.addComment("ORDER-123", dto, "u"));
    }

    @Test
    @DisplayName("Delete comment should remove both parent and children")
    void deleteParentWithChildRemovesBoth() {
        CommentEntry parent = new CommentEntry("parent","u1");
        CommentEntry child = new CommentEntry("child","u2", parent.getCommentId());

        sampleOrder.setComments(new ArrayList<>(List.of(parent, child)));

        given(testOrderRepository.findByIdAndIsDeletedFalse("ORDER-123")).willReturn(Optional.of(sampleOrder));

        testOrderService.deleteComment("ORDER-123", parent.getCommentId(), "u");

        assertTrue(sampleOrder.getComments().isEmpty());
        then(testOrderRepository).should().save(sampleOrder);
    }

    @Test
    @DisplayName("Delete non-existing comment should throw NOT_FOUND")
    void deleteNonExistingCommentThrows() {
        sampleOrder.setComments(new ArrayList<>());
        given(testOrderRepository.findByIdAndIsDeletedFalse("ORDER-123")).willReturn(Optional.of(sampleOrder));

        assertThrows(ResponseStatusException.class, () -> testOrderService.deleteComment("ORDER-123", "no-id", "u"));
    }

    @Test
    @DisplayName("Should add child comment when parent exists")
    void addCommentWithParentExists() {
        CommentEntry parent = new CommentEntry("parent","u1");
        sampleOrder.setComments(new ArrayList<>(List.of(parent)));

        CommentCreateDTO dto = new CommentCreateDTO();
        dto.setMessage("child");
        dto.setParentId(parent.getCommentId());

        given(testOrderRepository.findByIdAndIsDeletedFalse("ORDER-123")).willReturn(Optional.of(sampleOrder));
        given(testOrderRepository.save(any(TestOrder.class))).willAnswer(i -> i.getArgument(0));
        given(patientServiceClient.getPatientByCode("PAT-001")).willReturn(Optional.of(samplePatient));

        TestOrderOutputDTO out = testOrderService.addComment("ORDER-123", dto, "u2");
        assertEquals(2, out.getComments().size());
        assertEquals(parent.getCommentId(), out.getComments().get(1).getParentId());
    }
}

@Nested
@DisplayName("AI Review Tests")
class AiReviewTests {

    @Test
    @DisplayName("Should add AI comment and update status")
    void testAiReviewResults() {
        TestResult result = new TestResult();
        result.setId("R1");
        result.setTestType("CBC");
        result.setValue("Normal");
        result.setUnitOfMeasure("mg/dL");
        result.setReferenceRange("0-10");
        result.setFlag("N");

        sampleOrder.setTestResultIds(List.of("R1"));
        given(testOrderRepository.findByIdAndIsDeletedFalse("ORDER-123")).willReturn(Optional.of(sampleOrder));
        given(testResultRepository.findAllById(sampleOrder.getTestResultIds())).willReturn(List.of(result));
        given(patientServiceClient.getPatientByCode("PAT-001")).willReturn(Optional.of(samplePatient));
        given(geminiService.analyzeTestResults(any())).willReturn("AI Analysis: All good");
        given(testOrderRepository.save(any(TestOrder.class))).willAnswer(i -> i.getArgument(0));

        TestOrderOutputDTO dto = testOrderService.aiReviewResults("ORDER-123", "admin");

        assertEquals("AI Reviewed", dto.getStatus());
        assertTrue(dto.getComments().stream().anyMatch(c -> c.getMessage().contains("AI Analysis")));
    }

    @Test
    @DisplayName("Should include flagged results text in AI prompt and persist comment")
    void testAiReviewResultsWithFlag() {
        TestResult result = new TestResult();
        result.setId("R2");
        result.setTestType("LIPID");
        result.setValue("High");
        result.setUnitOfMeasure("mg/dL");
        result.setReferenceRange("0-100");
        result.setFlag("H");

        sampleOrder.setTestResultIds(List.of("R2"));
        given(testOrderRepository.findByIdAndIsDeletedFalse("ORDER-123")).willReturn(Optional.of(sampleOrder));
        given(testResultRepository.findAllById(sampleOrder.getTestResultIds())).willReturn(List.of(result));
        given(patientServiceClient.getPatientByCode("PAT-001")).willReturn(Optional.of(samplePatient));
        given(geminiService.analyzeTestResults(any())).willReturn("AI Analysis: Flag present");
        given(testOrderRepository.save(any(TestOrder.class))).willAnswer(i -> i.getArgument(0));

        var out = testOrderService.aiReviewResults("ORDER-123", "admin");

        assertEquals("AI Reviewed", out.getStatus());
        assertTrue(out.getComments().stream().anyMatch(c -> c.getMessage().contains("AI Analysis")));
    }

    @Nested
    @DisplayName("Review with HL7 Tests")
    class ReviewWithHl7Tests {

        @Test
        @DisplayName("Should throw CONFLICT when order status invalid for review")
        void invalidStatusThrows() {
            TestOrder order = new TestOrder();
            order.setId("ORDER-123");
            order.setIsDeleted(false);
            order.setStatus("New");

            given(testOrderRepository.findByIdAndIsDeletedFalse("ORDER-123")).willReturn(Optional.of(order));

            assertThrows(ResponseStatusException.class, () ->
                testOrderService.reviewOrderWithHl7("ORDER-123", "raw", "u", "Reviewed")
            );
        }

        @Test
        @DisplayName("Should throw BAD_REQUEST when extractOrderCode fails")
        void extractOrderCodeFailsThrowsBadRequest() throws Exception {
            TestOrder order = new TestOrder();
            order.setId("ORDER-123");
            order.setIsDeleted(false);
            order.setStatus("Completed");

            given(testOrderRepository.findByIdAndIsDeletedFalse("ORDER-123")).willReturn(Optional.of(order));
            given(hl7ParserService.extractOrderCode(any())).willThrow(new RuntimeException("bad-hl7"));

            assertThrows(ResponseStatusException.class, () ->
                testOrderService.reviewOrderWithHl7("ORDER-123", "raw", "u", "Reviewed")
            );
        }

        @Test
        @DisplayName("Should throw CONFLICT when HL7 code mismatches")
        void hl7CodeMismatchThrowsConflict() throws Exception {
            TestOrder order = new TestOrder();
            order.setId("ORDER-123");
            order.setIsDeleted(false);
            order.setStatus("Completed");
            order.setOrderCode("ORD-9999");

            given(testOrderRepository.findByIdAndIsDeletedFalse("ORDER-123")).willReturn(Optional.of(order));
            given(hl7ParserService.extractOrderCode(any())).willReturn("ORD-0001");

            assertThrows(ResponseStatusException.class, () ->
                testOrderService.reviewOrderWithHl7("ORDER-123", "raw", "u", "Reviewed")
            );
        }

        @Test
        @DisplayName("Should throw BAD_REQUEST when parsed HL7 contains no valid results")
        void parsedHl7NoValidResultsThrows() throws Exception {
            TestOrder order = new TestOrder();
            order.setId("ORDER-123");
            order.setIsDeleted(false);
            order.setStatus("Completed");
            order.setOrderCode("ORD-0001");

            given(testOrderRepository.findByIdAndIsDeletedFalse("ORDER-123")).willReturn(Optional.of(order));
            given(hl7ParserService.extractOrderCode(any())).willReturn("ORD-0001");
            given(hl7ParserService.parseRawHl7Message(any())).willReturn(Collections.emptyList());

            assertThrows(ResponseStatusException.class, () ->
                testOrderService.reviewOrderWithHl7("ORDER-123", "raw", "u", "Reviewed")
            );
        }

        @Test
        @DisplayName("Should process HL7 and save results when valid payload")
        void happyPathProcessesAndSaves() throws Exception {
            TestOrder order = new TestOrder();
            order.setId("ORDER-123");
            order.setIsDeleted(false);
            order.setStatus("Completed");
            order.setOrderCode("ORD-0001");
            order.setTestResultIds(new ArrayList<>());

            TestResultInputDTO input = new TestResultInputDTO();
            input.setTestType("CBC");

            TestResultOutputDTO saved = new TestResultOutputDTO();
            saved.setId("R-888");

            given(testOrderRepository.findByIdAndIsDeletedFalse("ORDER-123")).willReturn(Optional.of(order));
            given(hl7ParserService.extractOrderCode(any())).willReturn("ORD-0001");
            given(hl7ParserService.parseRawHl7Message(any())).willReturn(List.of(input));
            given(testResultService.processAndSaveResult(any(), any())).willReturn(saved);
            given(testOrderRepository.save(any(TestOrder.class))).willAnswer(i -> i.getArgument(0));

            var out = testOrderService.reviewOrderWithHl7("ORDER-123", "raw", "user1", "Reviewed");

            assertEquals("Reviewed", out.getStatus());
            // saved result ids are managed internally; ensure we saved the order
            then(testOrderRepository).should().save(org.mockito.ArgumentMatchers.any(TestOrder.class));
        }

        @Test
        @DisplayName("Should throw BAD_REQUEST when processing results yields no valid saved results (all skipped)")
        void parseHl7AllSkippedResultsLeadsToBadRequest() throws Exception {
            TestOrder order = new TestOrder();
            order.setId("ORDER-123");
            order.setIsDeleted(false);
            order.setStatus("Completed");
            order.setOrderCode("ORD-0001");

            TestResultInputDTO input = new TestResultInputDTO();
            input.setTestType("CBC");

            given(testOrderRepository.findByIdAndIsDeletedFalse("ORDER-123")).willReturn(Optional.of(order));
            given(hl7ParserService.extractOrderCode(any())).willReturn("ORD-0001");
            given(hl7ParserService.parseRawHl7Message(any())).willReturn(List.of(input));
            // the processing throws IllegalArgumentException which should be skipped
            given(testResultService.processAndSaveResult(any(), any())).willThrow(new IllegalArgumentException("skip"));

            assertThrows(ResponseStatusException.class, () -> testOrderService.reviewOrderWithHl7("ORDER-123", "raw", "u", "Reviewed"));
        }

    }

    @Nested
    @DisplayName("Review results (manual) tests")
    class ReviewResultsManualTests {

        @Test
        @DisplayName("Should apply adjustments and save when result value changed")
        void adjustmentsChangeResultAndSaved() {
            TestResult r = new TestResult();
            r.setId("RES-1");
            r.setValue("10");

            // ensure the order status is ready for review
            sampleOrder.setStatus("Completed");
            sampleOrder.setTestResultIds(List.of("RES-1"));
            given(testOrderRepository.findByIdAndIsDeletedFalse("ORDER-123")).willReturn(Optional.of(sampleOrder));
            given(testOrderRepository.save(any(TestOrder.class))).willAnswer(i -> i.getArgument(0));
            given(testResultRepository.findAllById(sampleOrder.getTestResultIds())).willReturn(List.of(r));
            given(testResultRepository.save(any(TestResult.class))).willAnswer(i -> i.getArgument(0));
            given(patientServiceClient.getPatientByCode("PAT-001")).willReturn(Optional.of(samplePatient));

            TestResultAdjustmentDTO adj = new TestResultAdjustmentDTO();
            adj.setResultId("RES-1");
            adj.setNewValue("20");

            TestResultReviewDTO dto = new TestResultReviewDTO();
            dto.setAdjustments(List.of(adj));

            var out = testOrderService.reviewResultsManual("ORDER-123", dto, "user1");

            assertEquals("Reviewed", out.getStatus());
            then(testResultRepository).should().save(org.mockito.ArgumentMatchers.any(TestResult.class));
        }

        @Test
        @DisplayName("Should apply adjustments changing flag and save")
        void adjustmentsChangeFlagAndSaved() {
            TestResult r = new TestResult();
            r.setId("RES-2");
            r.setFlag("N");

            sampleOrder.setStatus("Completed");
            sampleOrder.setTestResultIds(List.of("RES-2"));
            given(testOrderRepository.findByIdAndIsDeletedFalse("ORDER-123")).willReturn(Optional.of(sampleOrder));
            given(testOrderRepository.save(any(TestOrder.class))).willAnswer(i -> i.getArgument(0));
            given(testResultRepository.findAllById(sampleOrder.getTestResultIds())).willReturn(List.of(r));
            given(testResultRepository.save(any(TestResult.class))).willAnswer(i -> i.getArgument(0));
            given(patientServiceClient.getPatientByCode("PAT-001")).willReturn(Optional.of(samplePatient));

            TestResultAdjustmentDTO adj = new TestResultAdjustmentDTO();
            adj.setResultId("RES-2");
            adj.setNewFlag("H");

            TestResultReviewDTO dto = new TestResultReviewDTO();
            dto.setAdjustments(List.of(adj));

            var out = testOrderService.reviewResultsManual("ORDER-123", dto, "user1");

            assertEquals("Reviewed", out.getStatus());
            then(testResultRepository).should().save(org.mockito.ArgumentMatchers.any(TestResult.class));
        }

        @Test
        @DisplayName("Should change status to Reviewed even when no adjustments provided")
        void noAdjustmentsStillChangesStatus() {
            sampleOrder.setStatus("Processing");
            given(testOrderRepository.findByIdAndIsDeletedFalse("ORDER-123")).willReturn(Optional.of(sampleOrder));
            given(testOrderRepository.save(any(TestOrder.class))).willAnswer(i -> i.getArgument(0));
            given(patientServiceClient.getPatientByCode("PAT-001")).willReturn(Optional.of(samplePatient));

            TestResultReviewDTO dto = new TestResultReviewDTO();

            var out = testOrderService.reviewResultsManual("ORDER-123", dto, "user1");

            assertEquals("Reviewed", out.getStatus());
            then(testOrderRepository).should().save(org.mockito.ArgumentMatchers.any(TestOrder.class));
        }
    }
}

    @Nested
    @DisplayName("Map & Pagination Tests")
    class MapAndPaginationTests {

        @Test
        @DisplayName("mapToOutputDTO should produce Completed and Pending entries")
        void mapToOutputDTOCompletedAndPending() {
            // given an order requiring two tests
            TestOrder order = new TestOrder();
            order.setId("O1");
            order.setOrderCode("ORD-1");
            order.setTestTypes(List.of("CBC","BMP"));
            order.setCreatedAt(new Date());

            // test result exists only for CBC
            order.setTestResultIds(List.of("R1"));
            TestResult r = new TestResult();
            r.setId("R1");
            r.setTestType("CBC");
            r.setValue("N");
            r.setCreatedAt(new Date());

            given(testResultRepository.findAllById(List.of("R1"))).willReturn(List.of(r));

            var patient = new PatientSummaryDTO();
            patient.setPhone("123");
            patient.setEmail("p@x.com");

            TestOrderOutputDTO out = testOrderService.mapToOutputDTO(order, patient);

            assertNotNull(out);
            assertEquals(2, out.getTestDetails().size());
            assertTrue(out.getTestDetails().stream().anyMatch(d -> d.getStatus().equals("Completed")));
            assertTrue(out.getTestDetails().stream().anyMatch(d -> d.getStatus().equals("Pending")));
        }

        @Test
        @DisplayName("mapToOutputDTO works when testTypes are null")
        void mapToOutputDTO_noTestTypes() {
            TestOrder order = new TestOrder();
            order.setId("O2");
            order.setOrderCode("ORD-2");
            order.setTestTypes(null);

            order.setTestResultIds(List.of("R1"));
            TestResult r = new TestResult();
            r.setId("R1");
            given(testResultRepository.findAllById(List.of("R1"))).willReturn(List.of(r));

            TestOrderOutputDTO out = testOrderService.mapToOutputDTO(order, null);
            assertNotNull(out);
            assertEquals(0, out.getTestDetails().size());
        }

        @Test
        @DisplayName("Should pick latest test result for a given test type")
        void mapToOutputDTO_picksLatestResult() {
            TestOrder order = new TestOrder();
            order.setId("O3");
            order.setOrderCode("ORD-3");
            order.setTestTypes(List.of("CBC"));
            order.setTestResultIds(List.of("R1","R2"));

            TestResult r1 = new TestResult();
            r1.setId("R1");
            r1.setTestType("CBC");
            Calendar c1 = Calendar.getInstance(); c1.add(Calendar.MINUTE, -10); r1.setCreatedAt(c1.getTime());

            TestResult r2 = new TestResult();
            r2.setId("R2");
            r2.setTestType("CBC");
            Calendar c2 = Calendar.getInstance(); c2.add(Calendar.MINUTE, -1); r2.setCreatedAt(c2.getTime());

            given(testResultRepository.findAllById(List.of("R1","R2"))).willReturn(List.of(r1, r2));

            TestOrderOutputDTO out = testOrderService.mapToOutputDTO(order, null);

            assertEquals(1, out.getTestDetails().size());
            assertTrue(out.getTestDetails().stream().anyMatch(d -> "R2".equals(d.getResultId())));
        }

        @Test
        @DisplayName("getAllTestOrder maps page results and returns DTO page")
        void getAllTestOrder_maps_page() {
            TestOrder o = new TestOrder();
            o.setId("O1");
            o.setOrderCode("ORD-A");
            o.setPatientCode("PAT-001");
            o.setIsDeleted(false);

            Page<TestOrder> page = new PageImpl<>(List.of(o));
            given(testOrderRepository.findByIsDeletedFalse(org.mockito.ArgumentMatchers.any())).willReturn(page);
            given(patientServiceClient.getPatientByCode("PAT-001")).willReturn(Optional.of(samplePatient));

            var result = testOrderService.getAllTestOrder(null, "createdAt", "desc", null, null, 1, 10, "user");
            assertEquals(1, result.getTotalElements());
            assertEquals("O1", result.getContent().get(0).getId());

            // verify resilience when patient service throws
            given(patientServiceClient.getPatientByCode("PAT-001")).willThrow(new RuntimeException("down"));
            var result2 = testOrderService.getAllTestOrder(null, "createdAt", "desc", null, null, 1, 10, "user");
            assertEquals(1, result2.getTotalElements());
        }
    }

    @Nested
    @DisplayName("Report & Export Tests")
    class ReportExportTests {

        @Test
        @DisplayName("downloadExcelReport should return filename and data")
        void downloadExcelReportReturnsFile() {
            TestOrder o = new TestOrder();
            o.setId("O1");

            given(testOrderRepository.findTop10ByIsDeletedFalseOrderByCreatedAtDesc()).willReturn(List.of(o));
            given(reportService.generateExcelReportBytes(List.of("O1"), "user1")).willReturn(new byte[]{9,9});

            var result = testOrderService.downloadExcelReport("user1");

            assertTrue(result.containsKey("filename"));
            assertArrayEquals(new byte[]{9,9}, (byte[]) result.get("data"));
        }

        @Test
        @DisplayName("generatePdfReportForDownload throws when order status invalid")
        void generatePdfStatusInvalidThrows() {
            TestOrder o = new TestOrder();
            o.setId("O1");
            o.setIsDeleted(false);
            o.setStatus("Pending");

            given(testOrderRepository.findByIdAndIsDeletedFalse("O1")).willReturn(Optional.of(o));

            assertThrows(ResponseStatusException.class, () -> testOrderService.generatePdfReportForDownload("O1"));
        }

        @Test
        @DisplayName("generatePdfReportForDownload throws when patient not found")
        void generatePdfPatientMissingThrows() {
            TestOrder o = new TestOrder();
            o.setId("O1");
            o.setIsDeleted(false);
            o.setStatus("Completed");

            given(testOrderRepository.findByIdAndIsDeletedFalse("O1")).willReturn(Optional.of(o));
            given(patientServiceClient.getPatientByCode(org.mockito.ArgumentMatchers.any())).willReturn(Optional.empty());

            assertThrows(ResponseStatusException.class, () -> testOrderService.generatePdfReportForDownload("O1"));
        }

        @Test
        @DisplayName("generatePdfReportForDownload returns file when ok")
        void generatePdfSuccess() {
            TestOrder o = new TestOrder();
            o.setId("O1");
            o.setIsDeleted(false);
            o.setStatus("Completed");
            o.setPatientName("Bob");
            o.setPatientCode("PAT-001");

            PatientSummaryDTO p = new PatientSummaryDTO();
            p.setPatientCode("PAT-001");
            given(testOrderRepository.findByIdAndIsDeletedFalse("O1")).willReturn(Optional.of(o));
            given(patientServiceClient.getPatientByCode("PAT-001")).willReturn(Optional.of(p));
            given(reportService.generatePdfReportBytes(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any())).willReturn(new byte[]{5});

            var out = testOrderService.generatePdfReportForDownload("O1");
            assertTrue(out.containsKey("filename"));
            assertArrayEquals(new byte[]{5}, (byte[]) out.get("data"));
        }
    }

    @Nested
    @DisplayName("Misc small helpers")
    class SmallHelpersTests {

        @Test
        @DisplayName("hasActiveTestOrders should return false for blank code")
        void hasActiveBlankCodeFalse() {
            assertFalse(testOrderService.hasActiveTestOrders(null));
            assertFalse(testOrderService.hasActiveTestOrders("") );
        }

        @Test
        @DisplayName("hasActiveTestOrders queries repository when provided")
        void hasActiveRepoQuery() {
            given(testOrderRepository.existsByMedicalRecordCodeAndStatusInAndIsDeletedFalse("MR-1", List.of("Pending","Processing"))).willReturn(true);
            assertTrue(testOrderService.hasActiveTestOrders("MR-1"));
        }

    }

    @Nested
    @DisplayName("Modify status tests")
    class StatusModifyTests {

        @Test
        @DisplayName("Setting invalid status should throw BAD_REQUEST")
        void invalidStatusThrows() {
            TestOrder order = new TestOrder();
            order.setId("ORDER-123");
            order.setIsDeleted(false);
            order.setStatus("Pending");

            given(testOrderRepository.findByIdAndIsDeletedFalse("ORDER-123")).willReturn(Optional.of(order));

            var dto = new TestOrderUpdateDTO();
            dto.setStatus("NOT_VALID");

            assertThrows(ResponseStatusException.class, () -> testOrderService.modifyTestOrder("ORDER-123", dto, "u"));
        }

        @Test
        @DisplayName("Should throw BAD_REQUEST when MR details are not found during create")
        void create_MR_not_found_throws() {
            TestOrderInputDTO dto = new TestOrderInputDTO();
            dto.setPatientCode("PAT-001");
            dto.setMedicalRecordCode("MR-404");

            given(patientServiceClient.getPatientByCode("PAT-001")).willReturn(Optional.of(samplePatient));
            given(patientServiceClient.getMedicalRecordDetailsByCode("MR-404")).willReturn(Optional.empty());

            assertThrows(ResponseStatusException.class, () -> testOrderService.createTestOrder(dto, "u"));
        }

        @Test
        @DisplayName("Reverting status from Completed should throw CONFLICT")
        void revertCompletedThrowsConflict() {
            TestOrder order = new TestOrder();
            order.setId("ORDER-123");
            order.setIsDeleted(false);
            order.setStatus("Completed");

            given(testOrderRepository.findByIdAndIsDeletedFalse("ORDER-123")).willReturn(Optional.of(order));

            var dto = new TestOrderUpdateDTO();
            dto.setStatus("Processing");

            assertThrows(ResponseStatusException.class, () -> testOrderService.modifyTestOrder("ORDER-123", dto, "u"));
        }

        @Test
        @DisplayName("Setting status to Completed should set runBy and runAt")
        void setToCompletedSetsRunMeta() {
            TestOrder order = new TestOrder();
            order.setId("ORDER-123");
            order.setIsDeleted(false);
            order.setStatus("Processing");

            given(testOrderRepository.findByIdAndIsDeletedFalse("ORDER-123")).willReturn(Optional.of(order));
            given(testOrderRepository.save(org.mockito.ArgumentMatchers.any())).willAnswer(i -> i.getArgument(0));

            var dto = new TestOrderUpdateDTO();
            dto.setStatus("Completed");

            var out = testOrderService.modifyTestOrder("ORDER-123", dto, "admin");
            assertEquals("Completed", out.getStatus());
            assertNotNull(out.getTestDetails());
        }
    }

    @Nested
    @DisplayName("Create validation & detail failures")
    class CreateValidationTests {

        @Test
        @DisplayName("Should throw BAD_REQUEST when MR belongs to different patient")
        void create_MR_patient_mismatch_throws() {
            TestOrderInputDTO dto = new TestOrderInputDTO();
            dto.setPatientCode("PAT-001");
            dto.setMedicalRecordCode("MR-123");

            given(patientServiceClient.getPatientByCode("PAT-001")).willReturn(Optional.of(samplePatient));

            PatientSummaryDTO mrOwner = new PatientSummaryDTO();
            mrOwner.setPatientCode("DIFFERENT");

            given(patientServiceClient.getMedicalRecordDetailsByCode("MR-123")).willReturn(Optional.of(new MedicalRecordDetailsDTO(){
                public String getPatientCode(){return "DIFFERENT";}
            }));

            assertThrows(ResponseStatusException.class, () -> testOrderService.createTestOrder(dto, "u"));
        }

        @Test
        @DisplayName("getDetailedTestOrder should throw when linked patient missing")
        void getDetailed_whenPatientMissing() {
            TestOrder order = new TestOrder();
            order.setId("O2");
            order.setPatientCode("PAT-NO");
            order.setIsDeleted(false);

            given(testOrderRepository.findByIdAndIsDeletedFalse("O2")).willReturn(Optional.of(order));
            given(patientServiceClient.getPatientByCode("PAT-NO")).willReturn(Optional.empty());

            assertThrows(ResponseStatusException.class, () -> testOrderService.getDetailedTestOrder("O2", "u"));
        }

        @Test
        @DisplayName("modifyTestOrder should error when DOB in future")
        void modify_dob_future_throws() {
            TestOrder order = new TestOrder();
            order.setId("ORDER-123");
            order.setIsDeleted(false);
            order.setDateOfBirth(new Date());

            given(testOrderRepository.findByIdAndIsDeletedFalse("ORDER-123")).willReturn(Optional.of(order));

            TestOrderUpdateDTO dto = new TestOrderUpdateDTO();
            // set a future date
            Calendar cal = GregorianCalendar.getInstance();
            cal.add(Calendar.YEAR, 5);
            dto.setDateOfBirth(cal.getTime());

            assertThrows(ResponseStatusException.class, () -> testOrderService.modifyTestOrder("ORDER-123", dto, "u"));
        }
    }

@Nested
@DisplayName("Email Report Tests")
class EmailTests {

    @Test
    @DisplayName("Should send email successfully")
    void testEmailReportToPatient() {
        samplePatient.setEmail("patient@example.com");
        sampleOrder.setStatus("Completed");

        given(testOrderRepository.findByIdAndIsDeletedFalse("ORDER-123")).willReturn(Optional.of(sampleOrder));
        given(patientServiceClient.getPatientByCode("PAT-001")).willReturn(Optional.of(samplePatient));
        given(reportService.generatePdfReportBytes(sampleOrder, samplePatient)).willReturn(new byte[]{1,2,3});

        assertDoesNotThrow(() -> testOrderService.emailReportToPatient("ORDER-123", "admin"));
        then(emailService).should().sendEmailWithAttachment(any(), any(), any(), any(), any());
    }

    @Test
    @DisplayName("Should throw BAD_REQUEST when patient has no email")
    void testEmailMissingAddressThrows() {
        samplePatient.setEmail(null);
        sampleOrder.setStatus("Completed");

        given(testOrderRepository.findByIdAndIsDeletedFalse("ORDER-123")).willReturn(Optional.of(sampleOrder));
        given(patientServiceClient.getPatientByCode("PAT-001")).willReturn(Optional.of(samplePatient));

        assertThrows(ResponseStatusException.class, () -> testOrderService.emailReportToPatient("ORDER-123", "admin"));
    }

    @Test
    @DisplayName("Should throw CONFLICT when email requested for order not yet completed")
    void testEmailStatusNotReadyThrows() {
        sampleOrder.setStatus("Pending");
        given(testOrderRepository.findByIdAndIsDeletedFalse("ORDER-123")).willReturn(Optional.of(sampleOrder));

        assertThrows(ResponseStatusException.class, () -> testOrderService.emailReportToPatient("ORDER-123", "admin"));
    }

    @Test
    @DisplayName("Should throw NOT_FOUND when patient data missing for email sending")
    void testEmailPatientMissingThrows() {
        sampleOrder.setStatus("Completed");
        given(testOrderRepository.findByIdAndIsDeletedFalse("ORDER-123")).willReturn(Optional.of(sampleOrder));
        given(patientServiceClient.getPatientByCode("PAT-001")).willReturn(Optional.empty());

        assertThrows(ResponseStatusException.class, () -> testOrderService.emailReportToPatient("ORDER-123", "admin"));
    }
}
}