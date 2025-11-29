package com.labmanagement.patient.service;

import com.labmanagement.patient.dto.PatientInputDTO;
import com.labmanagement.patient.dto.PatientOutputDTO;
import com.labmanagement.patient.dto.PatientUpdateDTO;
import com.labmanagement.patient.model.Patient;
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
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.times;

@ExtendWith(MockitoExtension.class)
@DisplayName("PatientService Unit Tests (BDD)")
class PatientServiceTest {

    @Mock
    private PatientRepository patientRepository;

    @InjectMocks
    private PatientService patientService;

    private Patient samplePatient;
    private PatientInputDTO sampleInput;

    @BeforeEach
    void setUp() {
        // Setup Data
        samplePatient = new Patient();
        samplePatient.setId("pat-123");
        samplePatient.setPatientCode("PAT-0001");
        samplePatient.setFullName("Nguyen Van A");
        samplePatient.setEmail("test@example.com");
        samplePatient.setPhone("0901234567");
        samplePatient.setGender("Male");
        samplePatient.setDateOfBirth(new Date());
        samplePatient.setAddress("123 Street");
        samplePatient.setIsDeleted(false);

        sampleInput = new PatientInputDTO();
        sampleInput.setFullName("Nguyen Van A");
        sampleInput.setEmail("test@example.com");
        sampleInput.setPhone("0901234567");
        sampleInput.setGender("Male");
        sampleInput.setDateOfBirth(LocalDate.of(1990, 1, 1));
        sampleInput.setAddress("123 Street");
    }

    @Nested
    @DisplayName("Create Patient Tests")
    class CreateTests {

        @Test
        @DisplayName("Should create patient successfully when data is valid")
        void testCreateSuccess() {
            // Given
            given(patientRepository.findByEmailAndIsDeletedFalse(anyString())).willReturn(Optional.empty());
            given(patientRepository.findTopByOrderByPatientCodeDesc()).willReturn(null); // First patient
            given(patientRepository.save(any(Patient.class))).willReturn(samplePatient);

            // When
            PatientOutputDTO result = patientService.createPatient(sampleInput);

            // Then
            assertNotNull(result);
            assertEquals("PAT-0001", result.getPatientCode());
            assertEquals("Nguyen Van A", result.getFullName());
            then(patientRepository).should().save(any(Patient.class));
        }

        @Test
        @DisplayName("Should throw CONFLICT if email already exists")
        void testCreateFail_DuplicateEmail() {
            // Given
            given(patientRepository.findByEmailAndIsDeletedFalse(sampleInput.getEmail()))
                    .willReturn(Optional.of(samplePatient));

            // When & Then
            assertThrows(ResponseStatusException.class, () -> patientService.createPatient(sampleInput));
            then(patientRepository).should(times(0)).save(any());
        }

        @Test
        @DisplayName("Should throw BAD_REQUEST if input is invalid (e.g., empty name)")
        void testCreateFail_InvalidInput() {
            // Given
            sampleInput.setFullName(""); // Invalid

            // When & Then
            assertThrows(ResponseStatusException.class, () -> patientService.createPatient(sampleInput));
        }
    }

    @Nested
    @DisplayName("Read Patient Tests")
    class ReadTests {

        @Test
        @DisplayName("Should return all active patients")
        void testGetAllSuccess() {
            // Given
            given(patientRepository.findAllByIsDeletedFalse()).willReturn(List.of(samplePatient));

            // When
            List<PatientOutputDTO> result = patientService.getAllPatients();

            // Then
            assertNotNull(result);
            assertEquals(1, result.size());
            assertEquals("PAT-0001", result.get(0).getPatientCode());
        }

        @Test
        @DisplayName("Should return patient by ID")
        void testGetByIdSuccess() {
            // Given
            given(patientRepository.findByIdAndIsDeletedFalse("pat-123")).willReturn(Optional.of(samplePatient));

            // When
            PatientOutputDTO result = patientService.getPatientById("pat-123", "user");

            // Then
            assertEquals("pat-123", result.getPatientId());
        }

        @Test
        @DisplayName("Should throw NOT_FOUND if ID does not exist")
        void testGetByIdNotFound() {
            // Given
            given(patientRepository.findByIdAndIsDeletedFalse("unknown")).willReturn(Optional.empty());

            // When & Then
            assertThrows(ResponseStatusException.class, () -> patientService.getPatientById("unknown", "user"));
        }
    }

    @Nested
    @DisplayName("Update Patient Tests")
    class UpdateTests {

        @Test
        @DisplayName("Should update patient fields successfully")
        void testUpdateSuccess() {
            // Given
            PatientUpdateDTO updateDTO = new PatientUpdateDTO();
            updateDTO.setFullName("New Name");
            updateDTO.setPhone("0988888888");

            given(patientRepository.findByIdAndIsDeletedFalse("pat-123")).willReturn(Optional.of(samplePatient));
            given(patientRepository.save(any(Patient.class))).willAnswer(i -> i.getArgument(0));

            // When
            Patient result = patientService.updatePatient("pat-123", updateDTO);

            // Then
            assertEquals("New Name", result.getFullName());
            assertEquals("0988888888", result.getPhone());
            assertEquals("test@example.com", result.getEmail()); // Unchanged field
        }
    }

    @Nested
    @DisplayName("Delete Patient Tests")
    class DeleteTests {

        @Test
        @DisplayName("Should perform soft delete")
        void testSoftDeleteSuccess() {
            // Given
            given(patientRepository.findById("pat-123")).willReturn(Optional.of(samplePatient));

            // When
            patientService.softDeletePatient("pat-123", "admin");

            // Then
            ArgumentCaptor<Patient> captor = ArgumentCaptor.forClass(Patient.class);
            then(patientRepository).should().save(captor.capture());
            
            Patient deleted = captor.getValue();
            assertTrue(deleted.getIsDeleted());
            assertEquals("admin", deleted.getDeletedBy());
        }

        @Test
        @DisplayName("Should throw CONFLICT if already deleted")
        void testSoftDeleteFail_AlreadyDeleted() {
            // Given
            samplePatient.setIsDeleted(true);
            given(patientRepository.findById("pat-123")).willReturn(Optional.of(samplePatient));

            // When & Then
            assertThrows(ResponseStatusException.class, () -> patientService.softDeletePatient("pat-123", "admin"));
        }
    }
}