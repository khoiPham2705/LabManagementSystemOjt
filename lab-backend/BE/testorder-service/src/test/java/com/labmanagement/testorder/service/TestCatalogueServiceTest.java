package com.labmanagement.testorder.service;

import com.labmanagement.testorder.model.TestCatalogue;
import com.labmanagement.testorder.repository.TestCatalogueRepository;
import com.labmanagement.testorder.dto.TestCatalogueDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TestCatalogueServiceTest {

    private TestCatalogueRepository catalogueRepository;
    private TestCatalogueService catalogueService;

    @BeforeEach
    void setUp() {
        catalogueRepository = mock(TestCatalogueRepository.class);
        catalogueService = new TestCatalogueService(catalogueRepository);
    }

    @Test
    void testGenerateNextCatalogueCode_EmptyRepository() {
        when(catalogueRepository.findTopByOrderByTestCodeDesc()).thenReturn(Optional.empty());
        String code = catalogueService.generateNextCatalogueCode();
        assertEquals("TC-001", code);
    }

    @Test
    void testGenerateNextCatalogueCode_WithExistingCode() {
        TestCatalogue existing = new TestCatalogue();
        existing.setTestCode("TC-005");
        when(catalogueRepository.findTopByOrderByTestCodeDesc()).thenReturn(Optional.of(existing));

        String code = catalogueService.generateNextCatalogueCode();
        assertEquals("TC-006", code);
    }

    @Test
    void testCreateTest_Success() {
        when(catalogueRepository.findByFullNameAndActiveTrue("HGB")).thenReturn(Optional.empty());

        TestCatalogueDTO dto = new TestCatalogueDTO();
        dto.setFullName("HGB");
        dto.setAbbreviation("HGB");
        dto.setDescription("Hemoglobin");
        dto.setUnitOfMeasure("g/dL");
        dto.setActive(true);

        TestCatalogue saved = new TestCatalogue();
        saved.setId("1");
        saved.setTestCode("TC-001");
        when(catalogueRepository.save(any(TestCatalogue.class))).thenReturn(saved);

        TestCatalogue result = catalogueService.createTest(dto, "user1");

        assertNotNull(result);
        assertEquals("1", result.getId());
        assertEquals("TC-001", result.getTestCode());

        ArgumentCaptor<TestCatalogue> captor = ArgumentCaptor.forClass(TestCatalogue.class);
        verify(catalogueRepository).save(captor.capture());
        assertEquals("HGB", captor.getValue().getFullName());
    }

    @Test
    void testCreateTest_NameConflict() {
        TestCatalogue existing = new TestCatalogue();
        when(catalogueRepository.findByFullNameAndActiveTrue("HGB")).thenReturn(Optional.of(existing));

        TestCatalogueDTO dto = new TestCatalogueDTO();
        dto.setFullName("HGB");

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> catalogueService.createTest(dto, "user1"));

        assertEquals(409, exception.getStatusCode().value());
    }

    @Test
    void testDeleteTest_Success() {
        TestCatalogue existing = new TestCatalogue();
        existing.setId("1");
        when(catalogueRepository.findById("1")).thenReturn(Optional.of(existing));

        assertDoesNotThrow(() -> catalogueService.deleteTest("1", "user1"));
        verify(catalogueRepository).delete(existing);
    }

    @Test
    void testDeleteTest_NotFound() {
        when(catalogueRepository.findById("1")).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> catalogueService.deleteTest("1", "user1"));

        assertEquals(404, exception.getStatusCode().value());
    }

    @Test
    void testGetAllActiveTests() {
        when(catalogueRepository.findAllByActiveTrue()).thenReturn(java.util.List.of(
                new TestCatalogue(), new TestCatalogue()
        ));

        var list = catalogueService.getAllActiveTests();
        assertEquals(2, list.size());
    }
}
