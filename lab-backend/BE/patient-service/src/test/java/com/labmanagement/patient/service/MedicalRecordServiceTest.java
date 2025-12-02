package com.labmanagement.patient.service;

import com.labmanagement.patient.dto.*;
import com.labmanagement.patient.model.MedicalRecord;
import com.labmanagement.patient.model.Patient;
import com.labmanagement.patient.repository.MedicalRecordRepository;
import com.labmanagement.patient.repository.PatientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.atLeastOnce;

@ExtendWith(MockitoExtension.class)
@DisplayName("MedicalRecordService Unit Tests (Full Coverage)")
class MedicalRecordServiceTest {

    @Mock private MedicalRecordRepository recordRepository;
    @Mock private PatientRepository patientRepository;
    @Mock private TestOrderServiceClient testOrderServiceClient;

    @InjectMocks private MedicalRecordService medicalRecordService;

    private MedicalRecord mockRecord;
    private Patient mockPatient;
    private MedicalRecordInputDTO mockInput;

    @BeforeEach
    void setUp() {
        // Setup Patient
        mockPatient = new Patient();
        mockPatient.setId("pat-123");
        mockPatient.setPatientCode("PAT-0001");
        mockPatient.setFullName("Nguyen Van A");

        // Setup Medical Record
        mockRecord = new MedicalRecord();
        mockRecord.setId("rec-123");
        mockRecord.setMedicalRecordCode("MR-0001");
        mockRecord.setPatientCode("PAT-0001");
        mockRecord.setDiagnosis("Fever");
        mockRecord.setClinicalNotes("High temp");
        mockRecord.setVisitDate(new Date());
        mockRecord.setIsDeleted(false);
        mockRecord.setTestResultIds(new ArrayList<>());
        mockRecord.setTestOrderIds(new ArrayList<>());

        // Setup Input DTO
        mockInput = new MedicalRecordInputDTO();
        mockInput.setPatientCode("PAT-0001");
        mockInput.setDiagnosis("Flu");
        mockInput.setClinicalNotes("Cough");
        mockInput.setVisitDate(LocalDate.now());
    }

    // ======================================================================
    // 1. CREATE TESTS
    // ======================================================================
    @Nested
    @DisplayName("Create Record Tests")
    class CreateTests {

        @Test
        @DisplayName("Should create record successfully when data is valid")
        void testCreateSuccess() {
            // Given
            given(patientRepository.findByPatientCode("PAT-0001")).willReturn(Optional.of(mockPatient));
            // Mock validation check
            given(patientRepository.findByPatientCodeAndIsDeletedFalse("PAT-0001")).willReturn(Optional.of(mockPatient));
            
            given(recordRepository.count()).willReturn(0L);
            given(recordRepository.save(any(MedicalRecord.class))).willReturn(mockRecord);

            // When
            MedicalRecordOutputDTO result = medicalRecordService.createRecord(mockInput, "doc-1");

            // Then
            assertNotNull(result);
            assertEquals("MR-0001", result.getMedicalRecordCode());
            then(recordRepository).should().save(any(MedicalRecord.class));
        }

        @Test
        @DisplayName("Should fail if patient code format is invalid")
        void testCreateFail_InvalidPatientCodeFormat() {
            mockInput.setPatientCode("INVALID-FORMAT");

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> 
                medicalRecordService.createRecord(mockInput, "user"));
            
            assertEquals(400, ex.getStatusCode().value());
            assertTrue(ex.getReason().contains("Invalid patient code format"));
        }

        @Test
        @DisplayName("Should fail if patient not found during validation")
        void testCreateFail_PatientNotFound() {
            given(patientRepository.findByPatientCodeAndIsDeletedFalse("PAT-0001")).willReturn(Optional.empty());

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> 
                medicalRecordService.createRecord(mockInput, "user"));
            
            assertEquals(400, ex.getStatusCode().value());
            assertTrue(ex.getReason().contains("Patient not found or deleted"));
        }
    }

    // ======================================================================
    // 2. READ TESTS (Get All / Get Detail)
    // ======================================================================
    @Nested
    @DisplayName("Read Record Tests")
    class ReadTests {

        @Test
        @DisplayName("Should return paged list of records")
        void testGetAllRecords() {
            // Given
            Page<MedicalRecord> page = new PageImpl<>(List.of(mockRecord));
            given(recordRepository.findAll()).willReturn(List.of(mockRecord)); // Note: Service uses findAll().stream() logic
            given(patientRepository.findByPatientCode("PAT-0001")).willReturn(Optional.of(mockPatient));

            // When
            Page<MedicalRecordOutputDTO> result = medicalRecordService.getAllRecords(
                null, "createdAt", "desc", null, null, 1, 10, "user");

            // Then
            assertNotNull(result);
            assertEquals(1, result.getTotalElements());
        }

        @Test
        @DisplayName("Should return detailed record with test results")
        void testGetDetailSuccess() {
            // Given
            mockRecord.setTestResultIds(List.of("RES-1"));
            given(recordRepository.findByIdAndIsDeletedFalse("rec-123")).willReturn(Optional.of(mockRecord));
            given(patientRepository.findByPatientCode("PAT-0001")).willReturn(Optional.of(mockPatient));
            
            TestResultDetailDTO resDTO = new TestResultDetailDTO();
            resDTO.setResultCode("RES-1");
            given(testOrderServiceClient.getTestResultsByIds(anyList())).willReturn(List.of(resDTO));

            // When
            MedicalRecordDetailDTO result = medicalRecordService.getDetailedRecord("rec-123", "user");

            // Then
            assertNotNull(result);
            assertEquals("MR-0001", result.getRecordCode());
            assertEquals(1, result.getTestResults().size());
        }

        @Test
        @DisplayName("Should throw NOT_FOUND if record does not exist")
        void testGetDetailFail_NotFound() {
            given(recordRepository.findByIdAndIsDeletedFalse("rec-999")).willReturn(Optional.empty());

            assertThrows(ResponseStatusException.class, () -> 
                medicalRecordService.getDetailedRecord("rec-999", "user"));
        }
    }

    // ======================================================================
    // 3. UPDATE TESTS
    // ======================================================================
    @Nested
    @DisplayName("Update Record Tests")
    class UpdateTests {

        @Test
        @DisplayName("Should update diagnosis successfully")
        void testUpdateSuccess() {
            // Given
            MedicalRecordUpdateDTO updateDTO = new MedicalRecordUpdateDTO();
            updateDTO.setDiagnosis("New Diagnosis");

            given(recordRepository.findByIdAndIsDeletedFalse("rec-123")).willReturn(Optional.of(mockRecord));
            given(recordRepository.save(any(MedicalRecord.class))).willAnswer(i -> i.getArgument(0));

            // When
            MedicalRecord result = medicalRecordService.updateRecord("rec-123", updateDTO, "user");

            // Then
            assertEquals("New Diagnosis", result.getDiagnosis());
            // Check history added
            assertFalse(result.getUpdateHistory().isEmpty());
            assertTrue(result.getUpdateHistory().get(0).getChangedFields().contains("diagnosis"));
        }

        @Test
        @DisplayName("Should throw BAD_REQUEST if no changes detected")
        void testUpdateFail_NoChanges() {
            // Given
            MedicalRecordUpdateDTO updateDTO = new MedicalRecordUpdateDTO(); // Empty DTO
            given(recordRepository.findByIdAndIsDeletedFalse("rec-123")).willReturn(Optional.of(mockRecord));

            // When & Then
            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> 
                medicalRecordService.updateRecord("rec-123", updateDTO, "user"));
            
            assertEquals(400, ex.getStatusCode().value());
            assertTrue(ex.getReason().contains("No changes detected"));
        }
    }

    // ======================================================================
    // 4. DELETE TESTS
    // ======================================================================
    @Nested
    @DisplayName("Delete Record Tests")
    class DeleteTests {

        @Test
        @DisplayName("Should soft delete when no active test orders")
        void testDeleteSuccess() {
            // Given
            given(recordRepository.findById("rec-123")).willReturn(Optional.of(mockRecord));
            given(testOrderServiceClient.hasActiveTestOrders("MR-0001")).willReturn(false);

            // When
            medicalRecordService.deleteRecord("rec-123", "admin");

            // Then
            ArgumentCaptor<MedicalRecord> captor = ArgumentCaptor.forClass(MedicalRecord.class);
            then(recordRepository).should().save(captor.capture());
            
            assertTrue(captor.getValue().getIsDeleted());
            assertNotNull(captor.getValue().getDeletedAt());
        }

        @Test
        @DisplayName("Should throw CONFLICT if record has active test orders")
        void testDeleteFail_ActiveOrders() {
            // Given
            given(recordRepository.findById("rec-123")).willReturn(Optional.of(mockRecord));
            given(testOrderServiceClient.hasActiveTestOrders("MR-0001")).willReturn(true);

            // When & Then
            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> 
                medicalRecordService.deleteRecord("rec-123", "admin"));

            assertEquals(409, ex.getStatusCode().value());
            assertTrue(ex.getReason().contains("linked to ongoing or pending test orders"));
            
            // Verify save NEVER called
            then(recordRepository).should(never()).save(any());
        }
        
        @Test
        @DisplayName("Should throw NOT_FOUND if record doesn't exist")
        void testDeleteFail_NotFound() {
            given(recordRepository.findById("rec-999")).willReturn(Optional.empty());

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> 
                medicalRecordService.deleteRecord("rec-999", "admin"));

            assertEquals(404, ex.getStatusCode().value());
        }
        
        @Test
        @DisplayName("Should throw CONFLICT if already deleted")
        void testDeleteFail_AlreadyDeleted() {
            mockRecord.setIsDeleted(true);
            given(recordRepository.findById("rec-123")).willReturn(Optional.of(mockRecord));

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> 
                medicalRecordService.deleteRecord("rec-123", "admin"));

            assertEquals(409, ex.getStatusCode().value());
            assertTrue(ex.getReason().contains("already deleted"));
        }
    }
    
    // ======================================================================
    // 5. SEARCH & FILTER TESTS
    // ======================================================================
    @Nested
    @DisplayName("Search & Filter Tests")
    class SearchFilterTests {
        
        @Test
        @DisplayName("Should filter by search keyword in diagnosis")
        void testSearch_InDiagnosis() {
            given(recordRepository.findAll()).willReturn(List.of(mockRecord));
            given(patientRepository.findByPatientCode("PAT-0001")).willReturn(Optional.of(mockPatient));

            Page<MedicalRecordOutputDTO> result = medicalRecordService.getAllRecords(
                "Fever", "visitDate", "desc", null, null, 1, 10, "user");

            assertEquals(1, result.getTotalElements());
        }
        
        @Test
        @DisplayName("Should filter by date range")
        void testFilter_DateRange() {
            Date yesterday = new Date(System.currentTimeMillis() - 86400000);
            Date tomorrow = new Date(System.currentTimeMillis() + 86400000);
            
            given(recordRepository.findAll()).willReturn(List.of(mockRecord));
            given(patientRepository.findByPatientCode("PAT-0001")).willReturn(Optional.of(mockPatient));

            Page<MedicalRecordOutputDTO> result = medicalRecordService.getAllRecords(
                null, "visitDate", "desc", yesterday, tomorrow, 1, 10, "user");

            assertEquals(1, result.getTotalElements());
        }
        
        @Test
        @DisplayName("Should sort by diagnosis")
        void testSort_ByDiagnosis() {
            given(recordRepository.findAll()).willReturn(List.of(mockRecord));
            given(patientRepository.findByPatientCode("PAT-0001")).willReturn(Optional.of(mockPatient));

            Page<MedicalRecordOutputDTO> result = medicalRecordService.getAllRecords(
                null, "diagnosis", "asc", null, null, 1, 10, "user");

            assertNotNull(result);
        }
        
        @Test
        @DisplayName("Should sort by patientCode")
        void testSort_ByPatientCode() {
            given(recordRepository.findAll()).willReturn(List.of(mockRecord));
            given(patientRepository.findByPatientCode("PAT-0001")).willReturn(Optional.of(mockPatient));

            Page<MedicalRecordOutputDTO> result = medicalRecordService.getAllRecords(
                null, "patientCode", "asc", null, null, 1, 10, "user");

            assertNotNull(result);
        }
    }
    
    // ======================================================================
    // 6. VALIDATION TESTS
    // ======================================================================
    @Nested
    @DisplayName("Validation Tests")
    class ValidationTests {
        
        @Test
        @DisplayName("Should reject if diagnosis is too short")
        void testValidation_DiagnosisTooShort() {
            mockInput.setDiagnosis("ab");
            given(patientRepository.findByPatientCodeAndIsDeletedFalse("PAT-0001")).willReturn(Optional.of(mockPatient));

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> 
                medicalRecordService.createRecord(mockInput, "user"));

            assertTrue(ex.getReason().contains("at least 3 characters"));
        }
        
        @Test
        @DisplayName("Should reject if visitDate is in future")
        void testValidation_FutureVisitDate() {
            mockInput.setVisitDate(LocalDate.now().plusDays(1));
            given(patientRepository.findByPatientCodeAndIsDeletedFalse("PAT-0001")).willReturn(Optional.of(mockPatient));

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> 
                medicalRecordService.createRecord(mockInput, "user"));

            assertTrue(ex.getReason().contains("cannot be in the future"));
        }
        
        @Test
        @DisplayName("Should reject empty testResultIds in update")
        void testValidation_EmptyTestResultIds() {
            MedicalRecordUpdateDTO updateDTO = new MedicalRecordUpdateDTO();
            updateDTO.setTestResultIds(List.of("RES-1", ""));
            
            given(recordRepository.findByIdAndIsDeletedFalse("rec-123")).willReturn(Optional.of(mockRecord));

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> 
                medicalRecordService.updateRecord("rec-123", updateDTO, "user"));

            assertTrue(ex.getReason().contains("cannot contain empty values"));
        }
    }
    
    // ======================================================================
    // 7. UPDATE EDGE CASES
    // ======================================================================
    @Nested
    @DisplayName("Update Edge Cases")
    class UpdateEdgeCases {
        
        @Test
        @DisplayName("Should update clinical notes")
        void testUpdate_ClinicalNotes() {
            MedicalRecordUpdateDTO updateDTO = new MedicalRecordUpdateDTO();
            updateDTO.setClinicalNotes("New notes");
            
            given(recordRepository.findByIdAndIsDeletedFalse("rec-123")).willReturn(Optional.of(mockRecord));
            given(recordRepository.save(any(MedicalRecord.class))).willAnswer(i -> i.getArgument(0));

            MedicalRecord result = medicalRecordService.updateRecord("rec-123", updateDTO, "user");

            assertEquals("New notes", result.getClinicalNotes());
        }
        
        @Test
        @DisplayName("Should update visitDate")
        void testUpdate_VisitDate() {
            MedicalRecordUpdateDTO updateDTO = new MedicalRecordUpdateDTO();
            updateDTO.setVisitDate(LocalDate.now().minusDays(1));
            
            given(recordRepository.findByIdAndIsDeletedFalse("rec-123")).willReturn(Optional.of(mockRecord));
            given(recordRepository.save(any(MedicalRecord.class))).willAnswer(i -> i.getArgument(0));

            MedicalRecord result = medicalRecordService.updateRecord("rec-123", updateDTO, "user");

            assertNotNull(result.getVisitDate());
        }
        
        @Test
        @DisplayName("Should reject future visitDate in update")
        void testUpdate_FutureVisitDate() {
            MedicalRecordUpdateDTO updateDTO = new MedicalRecordUpdateDTO();
            updateDTO.setVisitDate(LocalDate.now().plusDays(1));
            
            given(recordRepository.findByIdAndIsDeletedFalse("rec-123")).willReturn(Optional.of(mockRecord));

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> 
                medicalRecordService.updateRecord("rec-123", updateDTO, "user"));

            assertTrue(ex.getReason().contains("cannot be in the future"));
        }
        
        @Test
        @DisplayName("Should reject empty diagnosis in update")
        void testUpdate_EmptyDiagnosis() {
            MedicalRecordUpdateDTO updateDTO = new MedicalRecordUpdateDTO();
            updateDTO.setDiagnosis("");
            
            given(recordRepository.findByIdAndIsDeletedFalse("rec-123")).willReturn(Optional.of(mockRecord));

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> 
                medicalRecordService.updateRecord("rec-123", updateDTO, "user"));

            assertTrue(ex.getReason().contains("cannot be empty"));
        }
    }
    
    // ======================================================================
    // 8. GET BY CODE TESTS
    // ======================================================================
    @Nested
    @DisplayName("Get By Code Tests")
    class GetByCodeTests {
        
        @Test
        @DisplayName("Should return medical record by code")
        void testGetByCode_Success() {
            given(recordRepository.findByMedicalRecordCodeAndIsDeletedFalse("MR-0001"))
                .willReturn(Optional.of(mockRecord));
            given(patientRepository.findByPatientCode("PAT-0001")).willReturn(Optional.of(mockPatient));

            MedicalRecordOutputDTO result = medicalRecordService.getMedicalRecordByCode("MR-0001");

            assertNotNull(result);
            assertEquals("MR-0001", result.getMedicalRecordCode());
        }
        
        @Test
        @DisplayName("Should throw NOT_FOUND if code doesn't exist")
        void testGetByCode_NotFound() {
            given(recordRepository.findByMedicalRecordCodeAndIsDeletedFalse("MR-9999"))
                .willReturn(Optional.empty());

            assertThrows(ResponseStatusException.class, () -> 
                medicalRecordService.getMedicalRecordByCode("MR-9999"));
        }
    }
    
    // ======================================================================
    // 9. GET BY PATIENT CODE TESTS
    // ======================================================================
    @Nested
    @DisplayName("Get By Patient Code Tests")
    class GetByPatientCodeTests {
        
        @Test
        @DisplayName("Should return records for patient code")
        void testGetByPatientCode_Success() {
            given(recordRepository.findByPatientCodeAndIsDeletedFalse("PAT-0001"))
                .willReturn(List.of(mockRecord));

            List<MedicalRecordSimpleDTO> result = medicalRecordService.getRecordByPatientCode("PAT-0001");

            assertNotNull(result);
            assertEquals(1, result.size());
        }
        
        @Test
        @DisplayName("Should return empty list for null patient code")
        void testGetByPatientCode_NullCode() {
            List<MedicalRecordSimpleDTO> result = medicalRecordService.getRecordByPatientCode(null);

            assertNotNull(result);
            assertTrue(result.isEmpty());
        }
        
        @Test
        @DisplayName("Should return empty list for blank patient code")
        void testGetByPatientCode_BlankCode() {
            List<MedicalRecordSimpleDTO> result = medicalRecordService.getRecordByPatientCode("   ");

            assertNotNull(result);
            assertTrue(result.isEmpty());
        }
    }
    
    // ======================================================================
    // 10. EDGE CASE: Test Results Fetch Failure
    // ======================================================================
    @Nested
    @DisplayName("Test Results Integration Tests")
    class TestResultsIntegrationTests {
        
        @Test
        @DisplayName("Should handle test results fetch failure gracefully")
        void testGetDetail_TestResultsFetchFails() {
            mockRecord.setTestResultIds(List.of("RES-1"));
            given(recordRepository.findByIdAndIsDeletedFalse("rec-123")).willReturn(Optional.of(mockRecord));
            given(patientRepository.findByPatientCode("PAT-0001")).willReturn(Optional.of(mockPatient));
            given(testOrderServiceClient.getTestResultsByIds(anyList()))
                .willThrow(new RuntimeException("Connection failed"));

            MedicalRecordDetailDTO result = medicalRecordService.getDetailedRecord("rec-123", "user");

            assertNotNull(result);
            assertTrue(result.getTestResults().isEmpty());
        }
        
        @Test
        @DisplayName("Should handle empty test result IDs")
        void testGetDetail_EmptyTestResultIds() {
            mockRecord.setTestResultIds(Collections.emptyList());
            given(recordRepository.findByIdAndIsDeletedFalse("rec-123")).willReturn(Optional.of(mockRecord));
            given(patientRepository.findByPatientCode("PAT-0001")).willReturn(Optional.of(mockPatient));

            MedicalRecordDetailDTO result = medicalRecordService.getDetailedRecord("rec-123", "user");

            assertNotNull(result);
            assertTrue(result.getTestResults().isEmpty());
        }
    }
}