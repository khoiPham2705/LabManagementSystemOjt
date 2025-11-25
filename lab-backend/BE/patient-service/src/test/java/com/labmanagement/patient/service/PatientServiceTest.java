package com.labmanagement.patient.service;

import com.labmanagement.patient.dto.PatientInputDTO;
import com.labmanagement.patient.dto.PatientOutputDTO;
import com.labmanagement.patient.dto.PatientUpdateDTO;
import com.labmanagement.patient.model.Patient;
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
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PatientServiceTest {

    @Mock
    private PatientRepository patientRepository;

    @InjectMocks
    private PatientService patientService;

    private Patient mockPatient;
    private PatientInputDTO mockInputDTO;

    @BeforeEach
    void setUp() {
        // Chuẩn bị dữ liệu mẫu cho mỗi test case
        mockPatient = new Patient();
        mockPatient.setId("pat-123");
        mockPatient.setPatientCode("PAT-0001");
        mockPatient.setFullName("Nguyen Van A");
        mockPatient.setEmail("test@example.com");
        mockPatient.setPhone("0901234567");
        mockPatient.setGender("Male");
        mockPatient.setDateOfBirth(new Date());
        mockPatient.setAddress("123 Street");
        mockPatient.setIsDeleted(false);
        mockPatient.setCreatedAt(new Date());
        mockPatient.setUpdatedAt(new Date());

        mockInputDTO = new PatientInputDTO();
        mockInputDTO.setFullName("Nguyen Van A");
        mockInputDTO.setEmail("test@example.com");
        mockInputDTO.setPhone("0901234567");
        mockInputDTO.setGender("Male");
        mockInputDTO.setDateOfBirth(LocalDate.of(1990, 1, 1));
        mockInputDTO.setAddress("123 Street");
    }

    // =================================================
    // TEST CREATE
    // =================================================

    @Test
    void testCreatePatient_Success() {
        // Arrange
        when(patientRepository.findByEmailAndIsDeletedFalse(anyString())).thenReturn(Optional.empty());
        when(patientRepository.findTopByOrderByPatientCodeDesc()).thenReturn(null); // Chưa có bệnh nhân nào
        when(patientRepository.save(any(Patient.class))).thenAnswer(i -> {
            Patient p = i.getArgument(0);
            p.setId("new-id");
            p.setCreatedAt(new Date());
            p.setUpdatedAt(new Date());
            return p;
        });

        // Act
        PatientOutputDTO result = patientService.createPatient(mockInputDTO);

        // Assert
        assertNotNull(result);
        assertEquals("PAT-0001", result.getPatientCode()); // Kiểm tra mã tự sinh
        assertEquals("Nguyen Van A", result.getFullName());
        verify(patientRepository, times(1)).save(any(Patient.class));
    }

    @Test
    void testCreatePatient_DuplicateEmail_ThrowsConflict() {
        // Arrange
        when(patientRepository.findByEmailAndIsDeletedFalse(mockInputDTO.getEmail())).thenReturn(Optional.of(mockPatient));

        // Act & Assert
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> {
            patientService.createPatient(mockInputDTO);
        });

        assertEquals(409, exception.getStatusCode().value()); // CONFLICT
    }

    @Test
    void testCreatePatient_InvalidInput_ThrowsBadRequest() {
        // Arrange: Tên rỗng
        mockInputDTO.setFullName("");

        // Act & Assert
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> {
            patientService.createPatient(mockInputDTO);
        });

        assertEquals(400, exception.getStatusCode().value()); // BAD REQUEST
    }

    // =================================================
    // TEST GET ALL
    // =================================================

    @Test
    void testGetAllPatients_Success() {
        // Arrange
        when(patientRepository.findAllByIsDeletedFalse()).thenReturn(List.of(mockPatient));

        // Act
        List<PatientOutputDTO> result = patientService.getAllPatients();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("PAT-0001", result.get(0).getPatientCode());
    }

    // =================================================
    // TEST GET BY ID
    // =================================================

    @Test
    void testGetPatientById_Success() {
        // Arrange
        when(patientRepository.findByIdAndIsDeletedFalse("pat-123")).thenReturn(Optional.of(mockPatient));

        // Act
        PatientOutputDTO result = patientService.getPatientById("pat-123", "user1");

        // Assert
        assertNotNull(result);
        assertEquals("pat-123", result.getPatientId());
    }

    @Test
    void testGetPatientById_NotFound() {
        // Arrange
        when(patientRepository.findByIdAndIsDeletedFalse("unknown-id")).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResponseStatusException.class, () -> {
            patientService.getPatientById("unknown-id", "user1");
        });
    }

    // =================================================
    // TEST UPDATE
    // =================================================

    @Test
    void testUpdatePatient_Success() {
        // Arrange
        String patientId = "pat-123";
        PatientUpdateDTO updateDTO = new PatientUpdateDTO();
        updateDTO.setFullName("Updated Name");
        updateDTO.setPhone("0988888888");

        when(patientRepository.findByIdAndIsDeletedFalse(patientId)).thenReturn(Optional.of(mockPatient));
        when(patientRepository.save(any(Patient.class))).thenAnswer(i -> i.getArgument(0));

        // Act
        Patient result = patientService.updatePatient(patientId, updateDTO);

        // Assert
        assertNotNull(result);
        assertEquals("Updated Name", result.getFullName());
        assertEquals("0988888888", result.getPhone());
        // Các trường không update phải giữ nguyên
        assertEquals("test@example.com", result.getEmail()); 
    }

    @Test
    void testUpdatePatient_NotFound() {
        when(patientRepository.findByIdAndIsDeletedFalse("unknown")).thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class, () -> {
            patientService.updatePatient("unknown", new PatientUpdateDTO());
        });
    }

    // =================================================
    // TEST DELETE
    // =================================================

    @Test
    void testSoftDeletePatient_Success() {
        // Arrange
        String patientId = "pat-123";
        when(patientRepository.findById(patientId)).thenReturn(Optional.of(mockPatient));
        
        // Act
        patientService.softDeletePatient(patientId, "admin");

        // Assert
        ArgumentCaptor<Patient> patientCaptor = ArgumentCaptor.forClass(Patient.class);
        verify(patientRepository).save(patientCaptor.capture());
        
        Patient deletedPatient = patientCaptor.getValue();
        assertTrue(deletedPatient.getIsDeleted());
        assertNotNull(deletedPatient.getDeletedAt());
        assertEquals("admin", deletedPatient.getDeletedBy());
    }

    @Test
    void testSoftDeletePatient_AlreadyDeleted() {
        mockPatient.setIsDeleted(true);
        when(patientRepository.findById("pat-123")).thenReturn(Optional.of(mockPatient));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> {
            patientService.softDeletePatient("pat-123", "admin");
        });
        
        assertEquals(409, ex.getStatusCode().value());
    }
}