package com.labmanagement.patient.service;

import com.labmanagement.patient.dto.MedicalRecordDetailDTO;
import com.labmanagement.patient.dto.MedicalRecordInputDTO;
import com.labmanagement.patient.dto.MedicalRecordOutputDTO;
import com.labmanagement.patient.dto.MedicalRecordUpdateDTO;
import com.labmanagement.patient.dto.TestResultDetailDTO;
import com.labmanagement.patient.model.MedicalRecord;
import com.labmanagement.patient.model.Patient;
import com.labmanagement.patient.repository.MedicalRecordRepository;
import com.labmanagement.patient.repository.PatientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MedicalRecordServiceTest {

    @Mock
    private MedicalRecordRepository recordRepository;

    @Mock
    private PatientRepository patientRepository;

    @Mock
    private TestOrderServiceClient testOrderServiceClient;

    // ⛔ ĐÃ XÓA AuditService khỏi Test

    @InjectMocks
    private MedicalRecordService medicalRecordService;

    private MedicalRecord mockRecord;
    private Patient mockPatient;
    private MedicalRecordInputDTO mockInput;

    @BeforeEach
    void setUp() {
        // Mock Data: Patient
        mockPatient = new Patient();
        mockPatient.setId("pat-123");
        mockPatient.setPatientCode("PAT-0001");
        mockPatient.setFullName("Nguyen Van A");

        // Mock Data: Medical Record
        mockRecord = new MedicalRecord();
        mockRecord.setId("rec-123");
        mockRecord.setMedicalRecordCode("MR-0001");
        mockRecord.setPatientCode("PAT-0001");
        mockRecord.setDiagnosis("Fever");
        mockRecord.setClinicalNotes("High temp");
        mockRecord.setVisitDate(new Date());
        mockRecord.setIsDeleted(false);
        mockRecord.setTestResultIds(new ArrayList<>());
        mockRecord.setTestOrderIds(new ArrayList<>()); // Đảm bảo list không null

        // Mock Data: Input DTO
        mockInput = new MedicalRecordInputDTO();
        mockInput.setPatientCode("PAT-0001");
        mockInput.setDiagnosis("Flu");
        mockInput.setClinicalNotes("Cough");
        mockInput.setVisitDate(LocalDate.now());
    }

    // =========================================================
    // TEST CREATE
    // =========================================================

    @Test
    void testCreateRecord_Success() {
        // Arrange
        // 1. Mock cho hàm lấy thông tin bệnh nhân (dùng ở đầu hàm createRecord)
        when(patientRepository.findByPatientCode("PAT-0001")).thenReturn(Optional.of(mockPatient));
        
        // 2. Mock cho hàm VALIDATE (Đây là cái gây lỗi 400 hiện tại)
        // Repository trả về Optional, nên mock cũng phải trả về Optional
        when(patientRepository.findByPatientCodeAndIsDeletedFalse("PAT-0001"))
            .thenReturn(Optional.of(mockPatient)); 

        when(recordRepository.count()).thenReturn(0L); 
        
        when(recordRepository.save(any(MedicalRecord.class))).thenAnswer(i -> {
            MedicalRecord r = i.getArgument(0);
            r.setId("new-rec-id");
            r.setCreatedAt(new Date());
            r.setUpdatedAt(new Date());
            return r;
        });

        // Act
        MedicalRecordOutputDTO result = medicalRecordService.createRecord(mockInput, "doctor-1");

        // Assert
        assertNotNull(result);
        assertEquals("MR-0001", result.getMedicalRecordCode());
        assertEquals("PAT-0001", result.getPatientCode());
        
        verify(recordRepository, times(1)).save(any(MedicalRecord.class));
    }

    @Test
    void testCreateRecord_PatientNotFound() {
        // Arrange: Mock repository trả về rỗng (không tìm thấy bệnh nhân)
        when(patientRepository.findByPatientCodeAndIsDeletedFalse("PAT-0001")).thenReturn(Optional.empty());

        // Act & Assert
        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> {
            medicalRecordService.createRecord(mockInput, "user");
        });
        
  
        assertEquals(400, ex.getStatusCode().value());
        
        // (Tùy chọn) Kiểm tra xem message lỗi có đúng không
        assertTrue(ex.getReason().contains("Patient not found or deleted"));
    }

    // =========================================================
    // TEST GET DETAIL
    // =========================================================

    @Test
    void testGetDetailedRecord_Success() {
        // Arrange
        when(recordRepository.findByIdAndIsDeletedFalse("rec-123")).thenReturn(Optional.of(mockRecord));
        when(patientRepository.findByPatientCode("PAT-0001")).thenReturn(Optional.of(mockPatient));
        
        // Act
        MedicalRecordDetailDTO result = medicalRecordService.getDetailedRecord("rec-123", "user");

        // Assert
        assertNotNull(result);
        assertEquals("MR-0001", result.getRecordCode());
        assertEquals("Nguyen Van A", result.getPatient().getFullName());
    }
    
    @Test
    void testGetDetailedRecord_WithTestResults() {
        // Arrange
        mockRecord.setTestResultIds(List.of("RES-1"));
        when(recordRepository.findByIdAndIsDeletedFalse("rec-123")).thenReturn(Optional.of(mockRecord));
        when(patientRepository.findByPatientCode("PAT-0001")).thenReturn(Optional.of(mockPatient));
        
        // Mock gọi sang TestOrderService lấy kết quả
        TestResultDetailDTO resultDTO = new TestResultDetailDTO();
        resultDTO.setResultCode("RES-1");
        when(testOrderServiceClient.getTestResultsByIds(anyList())).thenReturn(List.of(resultDTO));

        // Act
        MedicalRecordDetailDTO result = medicalRecordService.getDetailedRecord("rec-123", "user");

        // Assert
        assertNotNull(result.getTestResults());
        assertEquals(1, result.getTestResults().size());
        assertEquals("RES-1", result.getTestResults().get(0).getResultCode());
    }

    // =========================================================
    // TEST DELETE (Quan trọng: Logic chặn xóa)
    // =========================================================

    @Test
    void testDeleteRecord_Success_NoActiveOrders() {
        // Arrange
        when(recordRepository.findById("rec-123")).thenReturn(Optional.of(mockRecord));
        
        // Mock: Không có order nào đang chạy -> Cho phép xóa
        when(testOrderServiceClient.hasActiveTestOrders("MR-0001")).thenReturn(false);
        
        // Act
        medicalRecordService.deleteRecord("rec-123", "admin");

        // Assert
        ArgumentCaptor<MedicalRecord> captor = ArgumentCaptor.forClass(MedicalRecord.class);
        verify(recordRepository).save(captor.capture());
        
        assertTrue(captor.getValue().getIsDeleted()); // Đã bị xóa mềm
        assertNotNull(captor.getValue().getDeletedAt());
    }

    @Test
    void testDeleteRecord_Fail_HasActiveOrders() {
        // Arrange
        when(recordRepository.findById("rec-123")).thenReturn(Optional.of(mockRecord));
        
        // Mock: CÓ order đang chạy -> Chặn xóa
        when(testOrderServiceClient.hasActiveTestOrders("MR-0001")).thenReturn(true);
        
        // Act & Assert
        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> {
            medicalRecordService.deleteRecord("rec-123", "admin");
        });

        assertEquals(409, ex.getStatusCode().value());
        assertTrue(ex.getReason().contains("ongoing or pending"));
        
        // Đảm bảo KHÔNG gọi lệnh save (không xóa)
        verify(recordRepository, never()).save(any());
    }

    // =========================================================
    // TEST UPDATE
    // =========================================================

    @Test
    void testUpdateRecord_Success() {
        // Arrange
        MedicalRecordUpdateDTO updateDTO = new MedicalRecordUpdateDTO();
        updateDTO.setDiagnosis("New Diagnosis");
        
        when(recordRepository.findByIdAndIsDeletedFalse("rec-123")).thenReturn(Optional.of(mockRecord));
        when(recordRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        // Act
        MedicalRecord result = medicalRecordService.updateRecord("rec-123", updateDTO, "user");

        // Assert
        assertEquals("New Diagnosis", result.getDiagnosis());
        // Clinical Note không sửa thì phải giữ nguyên giá trị cũ
        assertEquals("High temp", result.getClinicalNotes()); 
        verify(recordRepository, times(1)).save(any(MedicalRecord.class));
    }
}