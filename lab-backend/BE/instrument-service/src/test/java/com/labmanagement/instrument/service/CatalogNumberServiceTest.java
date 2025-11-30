package com.labmanagement.instrument.service;

import com.labmanagement.instrument.dto.CatalogNumberOutputDTO;
import com.labmanagement.instrument.model.CatalogNumber;
import com.labmanagement.instrument.repository.CatalogNumberRepository;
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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CatalogNumberServiceTest {

    @Mock
    private CatalogNumberRepository catalogNumberRepository;

    @InjectMocks
    private CatalogNumberService catalogNumberService;

    private CatalogNumber testCatalogNumber;

    @BeforeEach
    void setUp() {
        testCatalogNumber = CatalogNumber.builder()
                .id("507f1f77bcf86cd799439091")
                .catalogNumber("CAT-001")
                .build();
    }

    @Test
    void getCatalogNumberById_Success() {
        when(catalogNumberRepository.findById("507f1f77bcf86cd799439091")).thenReturn(Optional.of(testCatalogNumber));

        CatalogNumberOutputDTO result = catalogNumberService.getCatalogNumberById("507f1f77bcf86cd799439091");

        assertNotNull(result);
        assertEquals("507f1f77bcf86cd799439091", result.getId());
        assertEquals("CAT-001", result.getCatalogNumber());
    }

    @Test
    void getCatalogNumberById_NotFound() {
        when(catalogNumberRepository.findById("507f1f77bcf86cd799439999")).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> catalogNumberService.getCatalogNumberById("507f1f77bcf86cd799439999"));
    }

    @Test
    void getAllCatalogNumber_Success() {
        CatalogNumber catalogNumber2 = CatalogNumber.builder()
                .id("507f1f77bcf86cd799439092")
                .catalogNumber("CAT-002")
                .build();

        when(catalogNumberRepository.findAll()).thenReturn(Arrays.asList(testCatalogNumber, catalogNumber2));

        List<CatalogNumberOutputDTO> result = catalogNumberService.getAllCatalogNumber();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("CAT-001", result.get(0).getCatalogNumber());
        assertEquals("CAT-002", result.get(1).getCatalogNumber());
    }

    @Test
    void getAllCatalogNumber_EmptyList() {
        when(catalogNumberRepository.findAll()).thenReturn(Arrays.asList());

        List<CatalogNumberOutputDTO> result = catalogNumberService.getAllCatalogNumber();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}
