package com.labmanagement.warehouse.service;

import com.labmanagement.warehouse.dto.UnitOutputDTO;
import com.labmanagement.warehouse.model.Unit;
import com.labmanagement.warehouse.repository.UnitRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UnitServiceTest {

    @Mock
    private UnitRepository unitRepository;

    @InjectMocks
    private UnitService unitService;

    private Unit testUnit;
    private final String VALID_UNIT_ID = "507f1f77bcf86cd799439011";

    @BeforeEach
    void setUp() {
        testUnit = new Unit();
        testUnit.setId(VALID_UNIT_ID);
        testUnit.setUnit("ml");
    }

    @Test
    void getUnitById_WithValidId_ShouldReturnUnitOutputDTO() {
        // Arrange
        when(unitRepository.findById(VALID_UNIT_ID)).thenReturn(Optional.of(testUnit));

        // Act
        UnitOutputDTO result = unitService.getUnitById(VALID_UNIT_ID);

        // Assert
        assertNotNull(result);
        assertEquals(VALID_UNIT_ID, result.getId());
        assertEquals("ml", result.getUnit());
        verify(unitRepository, times(1)).findById(VALID_UNIT_ID);
    }

    @Test
    void getUnitById_WithInvalidId_ShouldThrowRuntimeException() {
        // Arrange
        when(unitRepository.findById(VALID_UNIT_ID)).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> unitService.getUnitById(VALID_UNIT_ID));
        assertTrue(exception.getMessage().contains("Active unit not found with ID"));
        verify(unitRepository, times(1)).findById(VALID_UNIT_ID);
    }

    @Test
    void getUnitById_WithInvalidObjectIdFormat_ShouldThrowException() {
        // Arrange
        String invalidId = "invalid-id";

        // Act & Assert
        assertThrows(Exception.class, () -> unitService.getUnitById(invalidId));
        verify(unitRepository, never()).findById(anyString());
    }

    @Test
    void getAllUnit_WithMultipleUnits_ShouldReturnListOfUnitOutputDTOs() {
        // Arrange
        Unit unit1 = new Unit();
        unit1.setId("507f1f77bcf86cd799439011");
        unit1.setUnit("ml");

        Unit unit2 = new Unit();
        unit2.setId("507f1f77bcf86cd799439012");
        unit2.setUnit("µL");

        Unit unit3 = new Unit();
        unit3.setId("507f1f77bcf86cd799439013");
        unit3.setUnit("L");

        List<Unit> units = Arrays.asList(unit1, unit2, unit3);
        when(unitRepository.findAll()).thenReturn(units);

        // Act
        List<UnitOutputDTO> result = unitService.getAllUnit();

        // Assert
        assertNotNull(result);
        assertEquals(3, result.size());
        assertEquals("ml", result.get(0).getUnit());
        assertEquals("µL", result.get(1).getUnit());
        assertEquals("L", result.get(2).getUnit());
        verify(unitRepository, times(1)).findAll();
    }

    @Test
    void getAllUnit_WithEmptyRepository_ShouldReturnEmptyList() {
        // Arrange
        when(unitRepository.findAll()).thenReturn(Arrays.asList());

        // Act
        List<UnitOutputDTO> result = unitService.getAllUnit();

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(unitRepository, times(1)).findAll();
    }

    @Test
    void getAllUnit_WithSingleUnit_ShouldReturnSingleElementList() {
        // Arrange
        when(unitRepository.findAll()).thenReturn(Arrays.asList(testUnit));

        // Act
        List<UnitOutputDTO> result = unitService.getAllUnit();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(VALID_UNIT_ID, result.get(0).getId());
        assertEquals("ml", result.get(0).getUnit());
        verify(unitRepository, times(1)).findAll();
    }
}
