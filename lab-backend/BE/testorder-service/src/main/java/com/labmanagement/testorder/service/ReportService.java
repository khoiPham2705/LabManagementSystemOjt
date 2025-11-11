package com.labmanagement.testorder.service;

import com.labmanagement.testorder.model.TestOrder;
import com.labmanagement.testorder.model.TestResult;
import com.labmanagement.testorder.repository.TestOrderRepository;
import com.labmanagement.testorder.repository.TestResultRepository;
import com.labmanagement.testorder.dto.PatientSummaryDTO;

// Imports cho Excel (Apache POI)
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;


import com.lowagie.text.Document;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@Service
public class ReportService {

    private final TestOrderRepository testOrderRepository;
    private final TestResultRepository testResultRepository;
    private final PatientServiceClient patientServiceClient;
    private final SimpleDateFormat dateFormatter = new SimpleDateFormat("yyyy-MM-dd HH:mm");

    public ReportService(TestOrderRepository testOrderRepository, 
                         TestResultRepository testResultRepository, 
                         PatientServiceClient patientServiceClient) {
        this.testOrderRepository = testOrderRepository;
        this.testResultRepository = testResultRepository;
        this.patientServiceClient = patientServiceClient;
    }

    
    @Async
    public CompletableFuture<String> generateExcelReport(List<String> orderIds, String userId) {
        
 
        new File("exports").mkdirs(); 
        
        List<TestOrder> orders = testOrderRepository.findAllById(orderIds);
        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());

        String filename = "exports/Test-Orders-" + userId + "-" + timestamp + ".xlsx"; 

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            XSSFSheet sheet = workbook.createSheet("Test Orders");
            

            Row header = sheet.createRow(0);
            String[] columns = {"Id Test Orders", "Patient Name", "Gender", "Date of Birth", "Phone Number", 
                                "Status", "Created By", "Created On", "Run By", "Run On"};
            for (int i = 0; i < columns.length; i++) {
                header.createCell(i).setCellValue(columns[i]);
            }

     
            int rowNum = 1;
            for (TestOrder order : orders) {
                PatientSummaryDTO patient = patientServiceClient.getPatientByCode(order.getPatientCode()).orElse(null);
                String phone = (patient != null) ? patient.getPhone() : "";

                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(order.getOrderCode());
                row.createCell(1).setCellValue(order.getPatientName());
                row.createCell(2).setCellValue(order.getGender());
                row.createCell(3).setCellValue(dateFormatter.format(order.getDateOfBirth()));
                row.createCell(4).setCellValue(phone);
                row.createCell(5).setCellValue(order.getStatus());
                row.createCell(6).setCellValue(order.getCreatedBy());
                row.createCell(7).setCellValue(dateFormatter.format(order.getCreatedAt()));


                boolean isCompleted = List.of("Completed", "Reviewed", "AI Reviewed").contains(order.getStatus());
                if (isCompleted && order.getRunAt() != null) {
                    row.createCell(8).setCellValue(order.getRunBy());
                    row.createCell(9).setCellValue(dateFormatter.format(order.getRunAt()));
                } else {
                    row.createCell(8).setCellValue("");
                    row.createCell(9).setCellValue("");
                }
            }

        
            try (FileOutputStream out = new FileOutputStream(filename)) {
                workbook.write(out);
            }

            System.out.println("Excel file generated: " + filename);
            return CompletableFuture.completedFuture(filename);

        } catch (IOException e) {
            System.err.println("Failed to generate Excel file: " + e.getMessage());
            throw new RuntimeException("Failed to generate Excel file", e);
        }
    }


   
    @Async
    public CompletableFuture<String> generatePdfReport(TestOrder order, PatientSummaryDTO patient) {
        
        new File("exports").mkdirs(); 
        String patientNameSafe = order.getPatientName().replaceAll("[^a-zA-Z0-9]", "_");
        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String filename = "exports/Detail-" + patientNameSafe + "-" + timestamp + ".pdf";

        try (Document document = new Document(PageSize.A4)) {
            PdfWriter.getInstance(document, new FileOutputStream(filename));
            document.open();

            document.add(new Paragraph("Test Order Report"));
            document.add(new Paragraph("Order ID: " + order.getOrderCode()));
            
            document.add(new Paragraph("\nPatient & Order Information\n\n"));
            PdfPTable orderTable = new PdfPTable(2); 
            orderTable.setWidthPercentage(100);
            
      
            String phone = (patient != null && patient.getPhone() != null) ? patient.getPhone() : "";
            String dob = (order.getDateOfBirth() != null) ? dateFormatter.format(order.getDateOfBirth()) : "";
            String createdOn = (order.getCreatedAt() != null) ? dateFormatter.format(order.getCreatedAt()) : "";
            String runBy = (order.getRunBy() != null) ? order.getRunBy() : "";
            String runOn = (order.getRunAt() != null) ? dateFormatter.format(order.getRunAt()) : "";
            
            orderTable.addCell("Patient Name");    orderTable.addCell(order.getPatientName());
            orderTable.addCell("Gender");          orderTable.addCell(order.getGender());
            orderTable.addCell("Date of Birth");   orderTable.addCell(dob);
            orderTable.addCell("Phone Number");    orderTable.addCell(phone);
            orderTable.addCell("Status");          orderTable.addCell(order.getStatus());
            orderTable.addCell("Created By");      orderTable.addCell(order.getCreatedBy());
            orderTable.addCell("Created On");      orderTable.addCell(createdOn);
            orderTable.addCell("Run By");          orderTable.addCell(runBy);
            orderTable.addCell("Run On");          orderTable.addCell(runOn);
            document.add(orderTable);

            document.add(new Paragraph("\nTest Results\n\n"));
            List<TestResult> results = testResultRepository.findAllById(order.getTestResultIds());
            
            PdfPTable resultsTable = new PdfPTable(5); 
            resultsTable.setWidthPercentage(100);
            resultsTable.addCell("Test Type");
            resultsTable.addCell("Result Code");
            resultsTable.addCell("Value");
            resultsTable.addCell("Flag");
            resultsTable.addCell("Reference Range");
            
            for (TestResult res : results) {
                resultsTable.addCell(res.getTestType());
                resultsTable.addCell(res.getResultCode());
                resultsTable.addCell(res.getValue());
                resultsTable.addCell(res.getFlag());
                resultsTable.addCell(res.getReferenceRange());
            }
            document.add(resultsTable);

            document.add(new Paragraph("\nComments\n\n"));
            PdfPTable commentsTable = new PdfPTable(3);
            commentsTable.setWidthPercentage(100);
            commentsTable.addCell("User");
            commentsTable.addCell("Date");
            commentsTable.addCell("Message");
            
            if (order.getComments() != null) {
                for (TestOrder.CommentEntry comment : order.getComments()) {
                    if (comment != null && comment.getParentId() == null) { 
                        String commentDate = (comment.getCreatedAt() != null) ? dateFormatter.format(comment.getCreatedAt()) : "";
                        commentsTable.addCell(comment.getUserId());
                        commentsTable.addCell(commentDate);
                        commentsTable.addCell(comment.getMessage());
                    }
                }
            }
            document.add(commentsTable);

            document.close();
            
            System.out.println("PDF file generated: " + filename);
            return CompletableFuture.completedFuture(filename);

        } catch (Exception e) {
            System.err.println("Failed to generate PDF file: " + e.getMessage());
            throw new RuntimeException("Failed to generate PDF file", e);
        }
    }
}