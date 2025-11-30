package com.labmanagement.instrument.service;

import com.labmanagement.instrument.dto.LotNumberOutputDTO;
import com.labmanagement.instrument.model.LotNumber;
import com.labmanagement.instrument.repository.LotNumberRepository;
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
class LotNumberServiceTest {

    @Mock
    private LotNumberRepository lotNumberRepository;

    @InjectMocks
    private LotNumberService lotNumberService;

    private LotNumber testLotNumber;

    @BeforeEach
    void setUp() {
        testLotNumber = LotNumber.builder()
                .id("507f1f77bcf86cd7994390a1")
                .lotNumber("LOT-001")
                .build();
    }

    @Test
    void getLotNumberById_Success() {
        when(lotNumberRepository.findById("507f1f77bcf86cd7994390a1")).thenReturn(Optional.of(testLotNumber));

        LotNumberOutputDTO result = lotNumberService.getLotNumberById("507f1f77bcf86cd7994390a1");

        assertNotNull(result);
        assertEquals("507f1f77bcf86cd7994390a1", result.getId());
        assertEquals("LOT-001", result.getLotNumber());
    }

    @Test
    void getLotNumberById_NotFound() {
        when(lotNumberRepository.findById("507f1f77bcf86cd799439999")).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> lotNumberService.getLotNumberById("507f1f77bcf86cd799439999"));
    }

    @Test
    void getAllLotNumber_Success() {
        LotNumber lotNumber2 = LotNumber.builder()
                .id("507f1f77bcf86cd7994390a2")
                .lotNumber("LOT-002")
                .build();

        when(lotNumberRepository.findAll()).thenReturn(Arrays.asList(testLotNumber, lotNumber2));

        List<LotNumberOutputDTO> result = lotNumberService.getAllLotNumber();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("LOT-001", result.get(0).getLotNumber());
        assertEquals("LOT-002", result.get(1).getLotNumber());
    }

    @Test
    void getAllLotNumber_EmptyList() {
        when(lotNumberRepository.findAll()).thenReturn(Arrays.asList());

        List<LotNumberOutputDTO> result = lotNumberService.getAllLotNumber();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}
