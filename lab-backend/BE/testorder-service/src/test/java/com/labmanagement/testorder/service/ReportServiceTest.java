package com.labmanagement.testorder.service;

import com.labmanagement.testorder.model.TestOrder;
import com.labmanagement.testorder.model.TestResult;
import com.labmanagement.testorder.repository.TestOrderRepository;
import com.labmanagement.testorder.repository.TestResultRepository;
import com.labmanagement.testorder.dto.PatientSummaryDTO;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class ReportServiceTest {

    private TestOrderRepository testOrderRepository;
    private TestResultRepository testResultRepository;
    private PatientServiceClient patientServiceClient;
    private ReportService reportService;

    @BeforeEach
    public void setUp() {
        testOrderRepository = mock(TestOrderRepository.class);
        testResultRepository = mock(TestResultRepository.class);
        patientServiceClient = mock(PatientServiceClient.class);

        reportService = new ReportService(testOrderRepository, testResultRepository, patientServiceClient);
    }

    @Test
    public void testGenerateExcelReportBytes() {
        // Mock data
        TestOrder order = new TestOrder();
        order.setOrderCode("ORD001");
        order.setPatientName("John Doe");
        order.setGender("Male");
        order.setDateOfBirth(new Date());
        order.setStatus("Completed");
        order.setCreatedBy("Dr. Smith");
        order.setCreatedAt(new Date());
        order.setRunBy("Lab Tech");
        order.setRunAt(new Date());
        order.setPatientCode("P001");

        when(testOrderRepository.findAllById(List.of("ORD001"))).thenReturn(List.of(order));

        PatientSummaryDTO patient = new PatientSummaryDTO();
        patient.setPhone("123456789");
        when(patientServiceClient.getPatientByCode("P001")).thenReturn(Optional.of(patient));

        byte[] excelBytes = reportService.generateExcelReportBytes(List.of("ORD001"), "user1");

        assertNotNull(excelBytes);
        assertTrue(excelBytes.length > 0);
    }

    @Test
    public void testGeneratePdfReportBytes() throws Exception {
        TestOrder order = new TestOrder();
        order.setOrderCode("ORD001");
        order.setPatientName("John Doe");
        order.setGender("Male");
        order.setDateOfBirth(new Date());
        order.setStatus("Completed");
        order.setCreatedBy("Dr. Smith");
        order.setCreatedAt(new Date());
        order.setRunBy("Lab Tech");
        order.setRunAt(new Date());
        order.setPatientCode("P001");
        order.setTestResultIds(List.of("RES001", "RES002"));

        TestResult result1 = new TestResult();
        result1.setTestType("Hemoglobin");
        result1.setValue("14.0");
        result1.setReferenceRange("12.0 - 16.0");
        result1.setUnitOfMeasure("g/dL");
        result1.setInstrumentUsed("Analyzer A");

        TestResult result2 = new TestResult();
        result2.setTestType("WBC");
        result2.setValue("11.0");
        result2.setReferenceRange("4.0 - 10.0");
        result2.setUnitOfMeasure("x10^3/uL");
        result2.setInstrumentUsed("Analyzer B");

        when(testResultRepository.findAllById(List.of("RES001", "RES002"))).thenReturn(List.of(result1, result2));

        PatientSummaryDTO patient = new PatientSummaryDTO();
        patient.setPhone("123456789");

        byte[] pdfBytes = reportService.generatePdfReportBytes(order, patient);

        assertNotNull(pdfBytes);
        assertTrue(pdfBytes.length > 0);
    }
}
