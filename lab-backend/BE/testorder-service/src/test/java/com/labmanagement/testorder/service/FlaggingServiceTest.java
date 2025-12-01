package com.labmanagement.testorder.service;

import com.labmanagement.testorder.dto.FlaggingRuleDTO;
import com.labmanagement.testorder.model.FlaggingRule;
import com.labmanagement.testorder.model.TestCatalogue;
import com.labmanagement.testorder.model.TestOrder;
import com.labmanagement.testorder.model.TestResult;
import com.labmanagement.testorder.repository.FlaggingRuleRepository;
import com.labmanagement.testorder.repository.TestCatalogueRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class FlaggingServiceTest {

    @Mock private FlaggingRuleRepository ruleRepository;
    @Mock private TestCatalogueRepository testCatalogueRepository;

    @InjectMocks private FlaggingService flaggingService;

    private TestResult testResult;
    private TestOrder testOrder;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);

        testResult = new TestResult();
        testResult.setTestType("HGB");
        testResult.setValue("12.5");

        testOrder = new TestOrder();
        testOrder.setGender("Male");
    }

    // ======================================
    // applyRules
    // ======================================
    @Test
    void applyRules_ShouldSetReferenceRangeAndFlag() {
        TestCatalogue catalogue = new TestCatalogue();
        catalogue.setId("CAT-001");

        when(testCatalogueRepository.findByAbbreviationAndActiveTrue("HGB"))
                .thenReturn(Optional.of(catalogue));

        FlaggingRule rule = new FlaggingRule();
        rule.setLowThreshold(11.0);
        rule.setHighThreshold(15.0);
        rule.setLowFlag("L");
        rule.setHighFlag("H");
        rule.setNormalFlag("N");

        when(ruleRepository.findByTestCatalogueIdAndGenderAndActiveTrue("CAT-001", "M"))
                .thenReturn(Optional.of(rule));

        flaggingService.applyRules(testResult, testOrder);

        assertEquals("11.0 - 15.0", testResult.getReferenceRange());
        assertEquals("N", testResult.getFlag());
    }

    @Test
    void applyRules_ShouldUseNullGenderRuleIfGenderNotFound() {
        TestCatalogue catalogue = new TestCatalogue();
        catalogue.setId("CAT-001");

        when(testCatalogueRepository.findByAbbreviationAndActiveTrue("HGB"))
                .thenReturn(Optional.of(catalogue));

        FlaggingRule rule = new FlaggingRule();
        rule.setLowThreshold(10.0);
        rule.setHighThreshold(14.0);
        rule.setLowFlag("L");
        rule.setHighFlag("H");
        rule.setNormalFlag("N");

        when(ruleRepository.findByTestCatalogueIdAndGenderAndActiveTrue("CAT-001", "M"))
                .thenReturn(Optional.empty());
        when(ruleRepository.findByTestCatalogueIdAndGenderIsNullAndActiveTrue("CAT-001"))
                .thenReturn(Optional.of(rule));

        flaggingService.applyRules(testResult, testOrder);

        assertEquals("10.0 - 14.0", testResult.getReferenceRange());
        assertEquals("N", testResult.getFlag());
    }

    @Test
    void applyRules_ShouldDoNothingIfCatalogueNotFound() {
        when(testCatalogueRepository.findByAbbreviationAndActiveTrue("HGB"))
                .thenReturn(Optional.empty());

        flaggingService.applyRules(testResult, testOrder);

        assertNull(testResult.getReferenceRange());
        assertNull(testResult.getFlag());
    }

    // ======================================
    // getAllRules
    // ======================================
    @Test
    void getAllRules_ShouldReturnAllRules() {
        when(ruleRepository.findAll()).thenReturn(List.of(new FlaggingRule()));

        List<FlaggingRule> rules = flaggingService.getAllRules();

        assertEquals(1, rules.size());
    }

    // ======================================
    // createRule
    // ======================================
    @Test
    void createRule_ShouldSaveRule() {
        FlaggingRuleDTO dto = new FlaggingRuleDTO();
        dto.setTestType("HGB");
        dto.setGender("M");
        dto.setLowThreshold(10.0);
        dto.setHighThreshold(15.0);
        dto.setLowFlag("L");
        dto.setHighFlag("H");
        dto.setNormalFlag("N");
        dto.setActive(true);

        TestCatalogue catalogue = new TestCatalogue();
        catalogue.setId("CAT-001");

        when(testCatalogueRepository.findByAbbreviationAndActiveTrue("HGB"))
                .thenReturn(Optional.of(catalogue));
        when(ruleRepository.findByTestCatalogueIdAndGenderAndActiveTrue("CAT-001", "M"))
                .thenReturn(Optional.empty());
        when(ruleRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        FlaggingRule rule = flaggingService.createRule(dto, "user1");

        assertEquals("CAT-001", rule.getTestCatalogueId());
        assertEquals("M", rule.getGender());
        assertEquals("L", rule.getLowFlag());
        assertEquals("H", rule.getHighFlag());
        assertEquals("N", rule.getNormalFlag());
    }

    @Test
    void createRule_ShouldThrowIfTestTypeNotFound() {
        FlaggingRuleDTO dto = new FlaggingRuleDTO();
        dto.setTestType("XXX");

        when(testCatalogueRepository.findByAbbreviationAndActiveTrue("XXX"))
                .thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> flaggingService.createRule(dto, "user"));

        assertEquals(400, ex.getStatusCode().value());
    }

    @Test
    void createRule_ShouldThrowIfActiveRuleExists() {
        FlaggingRuleDTO dto = new FlaggingRuleDTO();
        dto.setTestType("HGB");
        dto.setGender("M");
        dto.setActive(true);

        TestCatalogue catalogue = new TestCatalogue();
        catalogue.setId("CAT-001");

        when(testCatalogueRepository.findByAbbreviationAndActiveTrue("HGB"))
                .thenReturn(Optional.of(catalogue));
        when(ruleRepository.findByTestCatalogueIdAndGenderAndActiveTrue("CAT-001", "M"))
                .thenReturn(Optional.of(new FlaggingRule()));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> flaggingService.createRule(dto, "user"));

        assertEquals(409, ex.getStatusCode().value());
    }

    // ======================================
    // deleteRule
    // ======================================
    @Test
    void deleteRule_ShouldCallDelete() {
        FlaggingRule rule = new FlaggingRule();
        rule.setId("R-001");

        when(ruleRepository.findById("R-001")).thenReturn(Optional.of(rule));

        flaggingService.deleteRule("R-001", "user");

        verify(ruleRepository, times(1)).delete(rule);
    }

    @Test
    void deleteRule_ShouldThrowIfNotFound() {
        when(ruleRepository.findById("R-001")).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> flaggingService.deleteRule("R-001", "user"));

        assertEquals(404, ex.getStatusCode().value());
    }

    @Test
void applyRules_ShouldUseFemaleRule() {
    TestCatalogue catalogue = new TestCatalogue();
    catalogue.setId("CAT-002");
    testOrder.setGender("Female");

    when(testCatalogueRepository.findByAbbreviationAndActiveTrue("HGB"))
            .thenReturn(Optional.of(catalogue));

    FlaggingRule femaleRule = new FlaggingRule();
    femaleRule.setLowThreshold(12.0);
    femaleRule.setHighThreshold(16.0);
    femaleRule.setLowFlag("L");
    femaleRule.setHighFlag("H");
    femaleRule.setNormalFlag("N");

    when(ruleRepository.findByTestCatalogueIdAndGenderAndActiveTrue("CAT-002", "F"))
            .thenReturn(Optional.of(femaleRule));

    flaggingService.applyRules(testResult, testOrder);

    assertEquals("12.0 - 16.0", testResult.getReferenceRange());
    assertEquals("N", testResult.getFlag());
}


    @Test
void applyRules_ShouldFlagHighAndLow() {
    TestCatalogue catalogue = new TestCatalogue();
    catalogue.setId("CAT-003");

    when(testCatalogueRepository.findByAbbreviationAndActiveTrue("HGB"))
            .thenReturn(Optional.of(catalogue));

    FlaggingRule rule = new FlaggingRule();
    rule.setLowThreshold(10.0);
    rule.setHighThreshold(15.0);
    rule.setLowFlag("L");
    rule.setHighFlag("H");
    rule.setNormalFlag("N");

    when(ruleRepository.findByTestCatalogueIdAndGenderAndActiveTrue("CAT-003", "M"))
            .thenReturn(Optional.of(rule));

    // test low
    testResult.setValue("9.5");
    flaggingService.applyRules(testResult, testOrder);
    assertEquals("L", testResult.getFlag());

    // test high
    testResult.setValue("16.0");
    flaggingService.applyRules(testResult, testOrder);
    assertEquals("H", testResult.getFlag());
}


    @Test
void applyRules_ShouldHandleInvalidValue() {
    // value = null
    testResult.setValue(null);

    assertDoesNotThrow(() -> flaggingService.applyRules(testResult, testOrder));
    assertNull(testResult.getReferenceRange());
    assertNull(testResult.getFlag());

    // value = invalid string
    testResult.setValue("abc");

    assertDoesNotThrow(() -> flaggingService.applyRules(testResult, testOrder));
    assertNull(testResult.getReferenceRange());
    assertNull(testResult.getFlag());
}


@Test
void createRule_Inactive_ShouldSaveWithoutConflict() {
    FlaggingRuleDTO dto = new FlaggingRuleDTO();
    dto.setTestType("HGB");
    dto.setGender("M");
    dto.setActive(false);

    TestCatalogue catalogue = new TestCatalogue();
    catalogue.setId("CAT-005");

    when(testCatalogueRepository.findByAbbreviationAndActiveTrue("HGB"))
            .thenReturn(Optional.of(catalogue));
    when(ruleRepository.save(any())).thenAnswer(i -> i.getArgument(0));

    FlaggingRule rule = flaggingService.createRule(dto, "userX");

    assertFalse(rule.isActive());
    assertEquals("CAT-005", rule.getTestCatalogueId());
}



}
