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
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.times;

@ExtendWith(MockitoExtension.class)
@DisplayName("PatientService Unit Tests (Max Coverage)")
class PatientServiceTest {

    @Mock private PatientRepository patientRepository;
    
    @InjectMocks private PatientService patientService;

    private Patient samplePatient;
    private PatientInputDTO sampleInput;

    @BeforeEach
    void setUp() {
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

    // =================================================================
    // 1. CREATE PATIENT TESTS
    // =================================================================
    @Nested
    @DisplayName("Create Patient Tests")
    class CreateTests {

        @Test
        @DisplayName("Should create patient successfully when input is valid")
        void testCreateSuccess() {
            given(patientRepository.findByEmailAndIsDeletedFalse(anyString())).willReturn(Optional.empty());
            given(patientRepository.findTopByOrderByPatientCodeDesc()).willReturn(null);
            given(patientRepository.save(any(Patient.class))).willReturn(samplePatient);

            PatientOutputDTO result = patientService.createPatient(sampleInput);

            assertNotNull(result);
            assertEquals("PAT-0001", result.getPatientCode());
            then(patientRepository).should().save(any(Patient.class));
        }

        @Test
        @DisplayName("Should throw CONFLICT when email already exists")
        void testCreateFail_DuplicateEmail() {
            given(patientRepository.findByEmailAndIsDeletedFalse(sampleInput.getEmail()))
                    .willReturn(Optional.of(samplePatient));

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> 
                patientService.createPatient(sampleInput));
            
            assertEquals(409, ex.getStatusCode().value());
        }

        @Test
        @DisplayName("Should throw BAD_REQUEST if validation fails (e.g., empty name)")
        void testCreateFail_InvalidInput() {
            sampleInput.setFullName(""); // Invalid

            assertThrows(ResponseStatusException.class, () -> patientService.createPatient(sampleInput));
            then(patientRepository).should(times(0)).save(any());
        }
    }

    // =================================================================
    // 2. READ PATIENT TESTS (Get All, Get One)
    // =================================================================
    @Nested
    @DisplayName("Read Patient Tests")
    class ReadTests {

        @Test
        @DisplayName("Should return all active patients")
        void testGetAllSuccess() {
            given(patientRepository.findAllByIsDeletedFalse()).willReturn(List.of(samplePatient));

            List<PatientOutputDTO> result = patientService.getAllPatients();

            assertNotNull(result);
            assertEquals(1, result.size());
        }

        @Test
        @DisplayName("Should return patient by ID")
        void testGetByIdSuccess() {
            given(patientRepository.findByIdAndIsDeletedFalse("pat-123")).willReturn(Optional.of(samplePatient));

            PatientOutputDTO result = patientService.getPatientById("pat-123", "user");

            assertEquals("pat-123", result.getPatientId());
        }

        @Test
        @DisplayName("Should throw NOT_FOUND if ID does not exist")
        void testGetByIdNotFound() {
            given(patientRepository.findByIdAndIsDeletedFalse("unknown")).willReturn(Optional.empty());

            assertThrows(ResponseStatusException.class, () -> 
                patientService.getPatientById("unknown", "user"));
        }
        
        @Test
        @DisplayName("Should return patient by Code")
        void testGetByCodeSuccess() {
            given(patientRepository.findByPatientCodeAndIsDeletedFalse("PAT-0001")).willReturn(Optional.of(samplePatient));
            
            PatientOutputDTO result = patientService.getPatientByCode("PAT-0001");
            
            assertEquals("PAT-0001", result.getPatientCode());
        }
        
        @Test
        @DisplayName("Should throw NOT_FOUND if Code does not exist")
        void testGetByCodeNotFound() {
            given(patientRepository.findByPatientCodeAndIsDeletedFalse("PAT-9999")).willReturn(Optional.empty());
            
            assertThrows(ResponseStatusException.class, () -> 
                patientService.getPatientByCode("PAT-9999"));
        }
    }

    // =================================================================
    // 3. UPDATE PATIENT TESTS
    // =================================================================
    @Nested
    @DisplayName("Update Patient Tests")
    class UpdateTests {

        @Test
        @DisplayName("Should update fields successfully")
        void testUpdateSuccess() {
            PatientUpdateDTO updateDTO = new PatientUpdateDTO();
            updateDTO.setFullName("New Name");
            updateDTO.setPhone("0988888888");
            updateDTO.setAddress("New Address");

            given(patientRepository.findByIdAndIsDeletedFalse("pat-123")).willReturn(Optional.of(samplePatient));
            given(patientRepository.save(any(Patient.class))).willAnswer(i -> i.getArgument(0));

            Patient result = patientService.updatePatient("pat-123", updateDTO);

            assertEquals("New Name", result.getFullName());
            assertEquals("New Address", result.getAddress());
            assertEquals("0988888888", result.getPhone());
        }
        
        @Test
        @DisplayName("Should throw CONFLICT if updating email to an existing one")
        void testUpdateFail_DuplicateEmail() {
            PatientUpdateDTO updateDTO = new PatientUpdateDTO();
            updateDTO.setEmail("exist@mail.com");
            
            Patient existingOther = new Patient();
            existingOther.setId("other-id");
            
            given(patientRepository.findByIdAndIsDeletedFalse("pat-123")).willReturn(Optional.of(samplePatient));
            given(patientRepository.findByEmailAndIsDeletedFalse("exist@mail.com")).willReturn(Optional.of(existingOther));

            assertThrows(ResponseStatusException.class, () -> 
                patientService.updatePatient("pat-123", updateDTO));
        }
        
        @Test
        @DisplayName("Should throw BAD_REQUEST if validation fails on update")
        void testUpdateFail_InvalidData() {
            PatientUpdateDTO updateDTO = new PatientUpdateDTO();
            updateDTO.setFullName(""); // Invalid

            given(patientRepository.findByIdAndIsDeletedFalse("pat-123")).willReturn(Optional.of(samplePatient));

            assertThrows(ResponseStatusException.class, () -> 
                patientService.updatePatient("pat-123", updateDTO));
        }
    }

    // =================================================================
    // 4. DELETE PATIENT TESTS
    // =================================================================
    @Nested
    @DisplayName("Delete Patient Tests")
    class DeleteTests {

        @Test
        @DisplayName("Should soft delete successfully")
        void testSoftDeleteSuccess() {
            given(patientRepository.findById("pat-123")).willReturn(Optional.of(samplePatient));

            patientService.softDeletePatient("pat-123", "admin");

            ArgumentCaptor<Patient> captor = ArgumentCaptor.forClass(Patient.class);
            then(patientRepository).should().save(captor.capture());
            
            assertTrue(captor.getValue().getIsDeleted());
            assertNotNull(captor.getValue().getDeletedAt());
            assertEquals("admin", captor.getValue().getDeletedBy());
        }

        @Test
        @DisplayName("Should throw CONFLICT if already deleted")
        void testSoftDeleteFail_AlreadyDeleted() {
            samplePatient.setIsDeleted(true);
            given(patientRepository.findById("pat-123")).willReturn(Optional.of(samplePatient));

            assertThrows(ResponseStatusException.class, () -> 
                patientService.softDeletePatient("pat-123", "admin"));
        }
    }
    
    // =================================================================
    // 5. UTILITY / GENERATION TESTS
    // =================================================================
    @Nested
    @DisplayName("Utility Tests")
    class UtilityTests {
        @Test
        @DisplayName("Should generate next code correctly")
        void testGenerateCode() {
            Patient p = new Patient();
            p.setPatientCode("PAT-0099");
            given(patientRepository.findTopByOrderByPatientCodeDesc()).willReturn(p);
            
            String code = patientService.generateNextPatientCode();
            assertEquals("PAT-0100", code);
        }
        
        @Test
        @DisplayName("Should fallback to PAT-0001 if parse error")
        void testGenerateCode_Fallback() {
            Patient p = new Patient();
            p.setPatientCode("INVALID");
            given(patientRepository.findTopByOrderByPatientCodeDesc()).willReturn(p);
            
            String code = patientService.generateNextPatientCode();
            assertEquals("PAT-0001", code);
        }
        
        @Test
        @DisplayName("Should generate PAT-0001 when no existing patient")
        void testGenerateCode_FirstPatient() {
            given(patientRepository.findTopByOrderByPatientCodeDesc()).willReturn(null);
            
            String code = patientService.generateNextPatientCode();
            assertEquals("PAT-0001", code);
        }
    }
    
    // =================================================================
    // 6. VALIDATION TESTS (Private method coverage via public entry)
    // =================================================================
    @Nested
    @DisplayName("Validation Tests")
    class ValidationTests {
        
        @Test
        @DisplayName("Should reject patient with empty fullName")
        void testValidation_EmptyFullName() {
            sampleInput.setFullName("");
            
            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> 
                patientService.createPatient(sampleInput));
            
            assertTrue(ex.getReason().contains("Full name is required"));
        }
        
        @Test
        @DisplayName("Should reject patient with invalid fullName (contains numbers)")
        void testValidation_InvalidFullName() {
            sampleInput.setFullName("John123");
            
            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> 
                patientService.createPatient(sampleInput));
            
            assertTrue(ex.getReason().contains("only contain letters"));
        }
        
        @Test
        @DisplayName("Should reject patient with invalid email format")
        void testValidation_InvalidEmail() {
            sampleInput.setEmail("not-an-email");
            
            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> 
                patientService.createPatient(sampleInput));
            
            assertTrue(ex.getReason().contains("Invalid email format"));
        }
        
        @Test
        @DisplayName("Should reject patient with invalid phone format")
        void testValidation_InvalidPhone() {
            sampleInput.setPhone("123");
            
            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> 
                patientService.createPatient(sampleInput));
            
            assertTrue(ex.getReason().contains("Invalid phone number format"));
        }
        
        @Test
        @DisplayName("Should reject patient with future date of birth")
        void testValidation_FutureDateOfBirth() {
            sampleInput.setDateOfBirth(LocalDate.now().plusDays(1));
            
            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> 
                patientService.createPatient(sampleInput));
            
            assertTrue(ex.getReason().contains("cannot be in the future"));
        }
        
        @Test
        @DisplayName("Should reject patient with date of birth before 1900")
        void testValidation_DateTooOld() {
            sampleInput.setDateOfBirth(LocalDate.of(1899, 12, 31));
            
            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> 
                patientService.createPatient(sampleInput));
            
            assertTrue(ex.getReason().contains("must be after 1900"));
        }
        
        @Test
        @DisplayName("Should reject patient with address too long")
        void testValidation_AddressTooLong() {
            sampleInput.setAddress("a".repeat(201));
            
            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> 
                patientService.createPatient(sampleInput));
            
            assertTrue(ex.getReason().contains("must not exceed 200 characters"));
        }
        
        @Test
        @DisplayName("Should reject patient without gender")
        void testValidation_NoGender() {
            sampleInput.setGender(null);
            
            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> 
                patientService.createPatient(sampleInput));
            
            assertTrue(ex.getReason().contains("Gender is required"));
        }
    }
    
    // =================================================================
    // 7. UPDATE EDGE CASES
    // =================================================================
    @Nested
    @DisplayName("Update Edge Cases")
    class UpdateEdgeCases {
        
        @Test
        @DisplayName("Should allow updating email to same email")
        void testUpdate_SameEmail() {
            PatientUpdateDTO updateDTO = new PatientUpdateDTO();
            updateDTO.setEmail("test@example.com"); // Same as current
            
            given(patientRepository.findByIdAndIsDeletedFalse("pat-123")).willReturn(Optional.of(samplePatient));
            given(patientRepository.findByEmailAndIsDeletedFalse("test@example.com"))
                .willReturn(Optional.of(samplePatient)); // Same patient
            given(patientRepository.save(any(Patient.class))).willAnswer(i -> i.getArgument(0));

            Patient result = patientService.updatePatient("pat-123", updateDTO);

            assertEquals("test@example.com", result.getEmail());
        }
        
        @Test
        @DisplayName("Should update dateOfBirth correctly")
        void testUpdate_DateOfBirth() {
            PatientUpdateDTO updateDTO = new PatientUpdateDTO();
            updateDTO.setDateOfBirth(LocalDate.of(1995, 5, 15));
            
            given(patientRepository.findByIdAndIsDeletedFalse("pat-123")).willReturn(Optional.of(samplePatient));
            given(patientRepository.save(any(Patient.class))).willAnswer(i -> i.getArgument(0));

            Patient result = patientService.updatePatient("pat-123", updateDTO);

            assertNotNull(result.getDateOfBirth());
        }
        
        @Test
        @DisplayName("Should update gender correctly")
        void testUpdate_Gender() {
            PatientUpdateDTO updateDTO = new PatientUpdateDTO();
            updateDTO.setGender("Female");
            
            given(patientRepository.findByIdAndIsDeletedFalse("pat-123")).willReturn(Optional.of(samplePatient));
            given(patientRepository.save(any(Patient.class))).willAnswer(i -> i.getArgument(0));

            Patient result = patientService.updatePatient("pat-123", updateDTO);

            assertEquals("Female", result.getGender());
        }
        
        @Test
        @DisplayName("Should handle empty email string in update")
        void testUpdate_EmptyEmail() {
            PatientUpdateDTO updateDTO = new PatientUpdateDTO();
            updateDTO.setEmail("");
            
            given(patientRepository.findByIdAndIsDeletedFalse("pat-123")).willReturn(Optional.of(samplePatient));

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> 
                patientService.updatePatient("pat-123", updateDTO));
            
            assertTrue(ex.getReason().contains("Email is required"));
        }
    }
    
    // =================================================================
    // 8. DELETE EDGE CASES
    // =================================================================
    @Nested
    @DisplayName("Delete Edge Cases")
    class DeleteEdgeCases {
        
        @Test
        @DisplayName("Should throw NOT_FOUND when deleting non-existent patient")
        void testDelete_NotFound() {
            given(patientRepository.findById("unknown")).willReturn(Optional.empty());
            
            assertThrows(ResponseStatusException.class, () -> 
                patientService.softDeletePatient("unknown", "admin"));
        }
        
        @Test
        @DisplayName("Should use anonymous as default deletedBy")
        void testDelete_DefaultUser() {
            given(patientRepository.findById("pat-123")).willReturn(Optional.of(samplePatient));
            
            patientService.softDeletePatient("pat-123", null);
            
            ArgumentCaptor<Patient> captor = ArgumentCaptor.forClass(Patient.class);
            then(patientRepository).should().save(captor.capture());
            
            assertEquals("anonymous", captor.getValue().getDeletedBy());
        }
    }
    
    // =================================================================
    // 9. GET ALL EDGE CASES
    // =================================================================
    @Nested
    @DisplayName("Get All Edge Cases")
    class GetAllEdgeCases {
        
        @Test
        @DisplayName("Should return empty list when no patients")
        void testGetAll_Empty() {
            given(patientRepository.findAllByIsDeletedFalse()).willReturn(Collections.emptyList());
            
            List<PatientOutputDTO> result = patientService.getAllPatients();
            
            assertNotNull(result);
            assertTrue(result.isEmpty());
        }
    }
}