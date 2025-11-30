package com.labmanagement.instrument.service;

import com.labmanagement.instrument.dto.ManufacturerOutputDTO;
import com.labmanagement.instrument.model.Manufacturer;
import com.labmanagement.instrument.repository.ManufacturerRepository;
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
class ManufacturerServiceTest {

    @Mock
    private ManufacturerRepository manufacturerRepository;

    @InjectMocks
    private ManufacturerService manufacturerService;

    private Manufacturer testManufacturer;

    @BeforeEach
    void setUp() {
        testManufacturer = Manufacturer.builder()
                .id("507f1f77bcf86cd799439081")
                .manufacturer("Test Manufacturer")
                .build();
    }

    @Test
    void getManufacturerById_Success() {
        when(manufacturerRepository.findById("507f1f77bcf86cd799439081")).thenReturn(Optional.of(testManufacturer));

        ManufacturerOutputDTO result = manufacturerService.getManufacturerById("507f1f77bcf86cd799439081");

        assertNotNull(result);
        assertEquals("507f1f77bcf86cd799439081", result.getId());
        assertEquals("Test Manufacturer", result.getManufacturer());
    }

    @Test
    void getManufacturerById_NotFound() {
        when(manufacturerRepository.findById("507f1f77bcf86cd799439999")).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> manufacturerService.getManufacturerById("507f1f77bcf86cd799439999"));
    }

    @Test
    void getAllManufacturer_Success() {
        Manufacturer manufacturer2 = Manufacturer.builder()
                .id("507f1f77bcf86cd799439082")
                .manufacturer("Test Manufacturer 2")
                .build();

        when(manufacturerRepository.findAll()).thenReturn(Arrays.asList(testManufacturer, manufacturer2));

        List<ManufacturerOutputDTO> result = manufacturerService.getAllManufacturer();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Test Manufacturer", result.get(0).getManufacturer());
        assertEquals("Test Manufacturer 2", result.get(1).getManufacturer());
    }

    @Test
    void getAllManufacturer_EmptyList() {
        when(manufacturerRepository.findAll()).thenReturn(Arrays.asList());

        List<ManufacturerOutputDTO> result = manufacturerService.getAllManufacturer();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}
