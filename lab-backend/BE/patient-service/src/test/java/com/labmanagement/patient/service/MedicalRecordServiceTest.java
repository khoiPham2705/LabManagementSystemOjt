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
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;

@ExtendWith(MockitoExtension.class)
@DisplayName("MedicalRecordService Unit Tests")
class MedicalRecordServiceTest {

    @Mock private MedicalRecordRepository recordRepository;
    @Mock private PatientRepository patientRepository;
    @Mock private TestOrderServiceClient testOrderServiceClient;

    @InjectMocks
    private MedicalRecordService medicalRecordService;

    private MedicalRecord mockRecord;
    private Patient mockPatient;
    private MedicalRecordInputDTO mockInput;

    @BeforeEach
    void setUp() {
        // Setup patient
        mockPatient = new Patient();
        mockPatient.setId("pat-123");
        mockPatient.setPatientCode("PAT-0001");
        mockPatient.setFullName("Nguyen Van A");
        
        // Setup medical record
        mockRecord = new MedicalRecord();
        mockRecord.setId("rec-123");
        mockRecord.setMedicalRecordCode("MR-0001");
        mockRecord.setPatientCode("PAT-0001");
        mockRecord.setTestResultIds(new ArrayList<>());
        mockRecord.setTestOrderIds(new ArrayList<>());

        // Setup input DTO
        mockInput = new MedicalRecordInputDTO();
        mockInput.setPatientCode("PAT-0001");
        mockInput.setDiagnosis("Flu");
        mockInput.setClinicalNotes("Cough");
        mockInput.setVisitDate(LocalDate.now());
    }

    @Nested
    @DisplayName("Create Tests")
    class CreateTests {

        @Test
        @DisplayName("Should create record successfully")
        void testCreateSuccess() {
            // Given
            // Mock patient retrieval
            given(patientRepository.findByPatientCode("PAT-0001")).willReturn(Optional.of(mockPatient));

            // Required for validation step: ensure method returns valid patient
            given(patientRepository.findByPatientCodeAndIsDeletedFalse("PAT-0001"))
                    .willReturn(Optional.of(mockPatient));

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
        @DisplayName("Should fail when patient not found during validation")
        void testCreateFail_PatientNotFound() {
            // Given: patient does not exist during validation step
            given(patientRepository.findByPatientCodeAndIsDeletedFalse("PAT-0001"))
                    .willReturn(Optional.empty());

            // When & Then
            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () ->
                    medicalRecordService.createRecord(mockInput, "doc-1")
            );

            // Service should throw 400 during validation
            assertEquals(400, ex.getStatusCode().value());
            assertTrue(ex.getReason().contains("Patient not found"));
        }
    }

    @Nested
    @DisplayName("Get Detail Tests")
    class GetDetailTests {
        @Test
        void testGetDetailSuccess() {
            given(recordRepository.findByIdAndIsDeletedFalse("rec-123")).willReturn(Optional.of(mockRecord));
            given(patientRepository.findByPatientCode("PAT-0001")).willReturn(Optional.of(mockPatient));
            
            MedicalRecordDetailDTO result = medicalRecordService.getDetailedRecord("rec-123", "user");
            assertNotNull(result);
        }
        
        @Test
        void testGetDetailWithResults() {
            mockRecord.setTestResultIds(List.of("RES-1"));
            given(recordRepository.findByIdAndIsDeletedFalse("rec-123")).willReturn(Optional.of(mockRecord));
            given(patientRepository.findByPatientCode("PAT-0001")).willReturn(Optional.of(mockPatient));
            
            TestResultDetailDTO resDTO = new TestResultDetailDTO();
            resDTO.setResultCode("RES-1");
            given(testOrderServiceClient.getTestResultsByIds(anyList())).willReturn(List.of(resDTO));

            MedicalRecordDetailDTO result = medicalRecordService.getDetailedRecord("rec-123", "user");
            assertEquals(1, result.getTestResults().size());
        }
    }

    @Nested
    @DisplayName("Delete Tests")
    class DeleteTests {
        @Test
        void testDeleteSuccess() {
            given(recordRepository.findById("rec-123")).willReturn(Optional.of(mockRecord));
            given(testOrderServiceClient.hasActiveTestOrders("MR-0001")).willReturn(false);

            medicalRecordService.deleteRecord("rec-123", "admin");

            ArgumentCaptor<MedicalRecord> captor = ArgumentCaptor.forClass(MedicalRecord.class);
            then(recordRepository).should().save(captor.capture());
            assertTrue(captor.getValue().getIsDeleted());
        }

        @Test
        void testDeleteFail_ActiveOrders() {
            given(recordRepository.findById("rec-123")).willReturn(Optional.of(mockRecord));
            given(testOrderServiceClient.hasActiveTestOrders("MR-0001")).willReturn(true);

            assertThrows(ResponseStatusException.class, () ->
                    medicalRecordService.deleteRecord("rec-123", "admin")
            );
            then(recordRepository).should(never()).save(any());
        }
    }
}
