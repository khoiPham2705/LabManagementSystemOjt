package com.labmanagement.testorder.service;

import com.labmanagement.testorder.model.TestOrder;
import com.labmanagement.testorder.model.TestResult;
import com.labmanagement.testorder.repository.TestOrderRepository;
import com.labmanagement.testorder.repository.TestResultRepository;
import com.labmanagement.testorder.dto.PatientSummaryDTO;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.core.io.ClassPathResource;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@Service
public class ReportService {

    private final TestOrderRepository testOrderRepository;
    private final TestResultRepository testResultRepository;
    private final PatientServiceClient patientServiceClient;
    
    private final SimpleDateFormat signOffFormatter = new SimpleDateFormat("HH:mm 'on' dd/MM/yyyy");
    private final SimpleDateFormat dobFormatter = new SimpleDateFormat("dd/MM/yyyy");

    private static class FontHelper {
        public static Font FONT_TITLE;
        public static Font FONT_HEADER_BOLD;
        public static Font FONT_NORMAL;
        public static Font FONT_BOLD;
        public static Font FONT_ITALIC;
        public static Font FONT_RESULT_BOLD; 

        static {
            try {
                InputStream fontStream = new ClassPathResource("fonts/arial.ttf").getInputStream();
                byte[] fontBytes = fontStream.readAllBytes();
                fontStream.close();
                
                BaseFont bf = BaseFont.createFont("arial.ttf", BaseFont.IDENTITY_H, BaseFont.EMBEDDED, false, fontBytes, null);

                FONT_TITLE = new Font(bf, 18, Font.BOLD, Color.BLACK);
                FONT_HEADER_BOLD = new Font(bf, 13, Font.BOLD, Color.BLACK);
                FONT_NORMAL = new Font(bf, 10, Font.NORMAL, Color.BLACK);
                FONT_BOLD = new Font(bf, 10, Font.BOLD, Color.BLACK);
                FONT_ITALIC = new Font(bf, 10, Font.ITALIC, Color.BLACK);
                FONT_RESULT_BOLD = new Font(bf, 10, Font.BOLD, Color.BLACK); 

            } catch (IOException | DocumentException e) {
                System.err.println("Error loading font: " + e.getMessage());
            }
        }
    }

    public ReportService(TestOrderRepository testOrderRepository, 
                         TestResultRepository testResultRepository, 
                         PatientServiceClient patientServiceClient) {
        this.testOrderRepository = testOrderRepository;
        this.testResultRepository = testResultRepository;
        this.patientServiceClient = patientServiceClient;
    }

    public byte[] generateExcelReportBytes(List<String> orderIds, String userId) {
        
        List<TestOrder> orders = testOrderRepository.findAllById(orderIds);

        try (XSSFWorkbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            
            XSSFSheet sheet = workbook.createSheet("Test Orders");
            
            // Header Row
            Row header = sheet.createRow(0);
            String[] columns = {"Id Test Orders", "Patient Name", "Gender", "Date of Birth", "Phone Number", 
                                "Status", "Created By", "Created On", "Run By", "Run On"};
            for (int i = 0; i < columns.length; i++) {
                header.createCell(i).setCellValue(columns[i]);
            }

            // Data Rows
            int rowNum = 1;
            for (TestOrder order : orders) {
                PatientSummaryDTO patient = patientServiceClient.getPatientByCode(order.getPatientCode()).orElse(null);
                String phone = (patient != null && patient.getPhone() != null) ? patient.getPhone() : "";

                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(order.getOrderCode());
                row.createCell(1).setCellValue(order.getPatientName());
                row.createCell(2).setCellValue(order.getGender());
                row.createCell(3).setCellValue(order.getDateOfBirth() != null ? dobFormatter.format(order.getDateOfBirth()) : "");
                row.createCell(4).setCellValue(phone);
                row.createCell(5).setCellValue(order.getStatus());
                row.createCell(6).setCellValue(order.getCreatedBy());
                row.createCell(7).setCellValue(order.getCreatedAt() != null ? signOffFormatter.format(order.getCreatedAt()) : "");

                boolean isCompleted = List.of("Completed", "Reviewed", "AI Reviewed").contains(order.getStatus());
                if (isCompleted && order.getRunAt() != null) {
                    row.createCell(8).setCellValue(order.getRunBy());
                    row.createCell(9).setCellValue(signOffFormatter.format(order.getRunAt()));
                } else {
                    row.createCell(8).setCellValue("");
                    row.createCell(9).setCellValue("");
                }
            }

         
            workbook.write(baos);
            return baos.toByteArray();

        } catch (IOException e) {
            throw new RuntimeException("Failed to generate Excel bytes", e);
        }
    }

    /**
     * Tạo file PDF trong bộ nhớ và trả về byte[] (Đồng bộ)
     */
    public byte[] generatePdfReportBytes(TestOrder order, PatientSummaryDTO patient) {
        
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A4);
            PdfWriter.getInstance(document, baos);
            document.open();

        
            document.add(createParagraph("XYZ HOSPITAL", FontHelper.FONT_HEADER_BOLD, Element.ALIGN_CENTER));
            document.add(createParagraph("LABORATORY DEPARTMENT", FontHelper.FONT_HEADER_BOLD, Element.ALIGN_CENTER));
            document.add(new Paragraph("\n")); 

        
            document.add(createParagraph("LABORATORY TEST RESULT", FontHelper.FONT_TITLE, Element.ALIGN_CENTER));
            document.add(new Paragraph("\n"));

        
            PdfPTable infoTable = new PdfPTable(2);
            infoTable.setWidthPercentage(100);
            infoTable.addCell(createPatientInfoLeft(order, patient));
            infoTable.addCell(createPatientInfoRight(order, patient)); 
            document.add(infoTable);
            
            document.add(new Paragraph("\n"));

      
            document.add(createParagraph("1. Test Results", FontHelper.FONT_HEADER_BOLD, Element.ALIGN_LEFT));
            document.add(new Paragraph("\n"));
            
            document.add(createResultsTable(order)); 
            document.add(new Paragraph("\n"));

      
            document.add(createParagraph("Note: Results in bold are outside the reference range.", FontHelper.FONT_ITALIC, Element.ALIGN_LEFT));
            document.add(new Paragraph("\n\n"));

           
            document.add(createSignatureTable(order));

            document.close();
            
            return baos.toByteArray();

        } catch (Exception e) {
            throw new RuntimeException("Failed to generate PDF bytes", e);
        }
    }

    private PdfPCell createInfoCell(String key, String value, Font keyFont, Font valueFont) {
        Phrase phrase = new Phrase();
        phrase.add(new Phrase(key + ": ", keyFont));
        phrase.add(new Phrase(value, valueFont));
        
        PdfPCell cell = new PdfPCell(phrase);
        cell.setBorder(PdfPCell.NO_BORDER);
        return cell;
    }

    private PdfPCell createPatientInfoLeft(TestOrder order, PatientSummaryDTO patient) {
        PdfPTable leftTable = new PdfPTable(1);
        leftTable.setWidthPercentage(100);

        String age = order.getAge() + " (" + new SimpleDateFormat("yyyy").format(order.getDateOfBirth()) + ")";
        String phone = (patient != null && patient.getPhone() != null) ? patient.getPhone() : "N/A";
        String createdBy = (order.getCreatedBy() != null) ? order.getCreatedBy() : "N/A";

        leftTable.addCell(createInfoCell("Patient Name", order.getPatientName(), FontHelper.FONT_NORMAL, FontHelper.FONT_BOLD));
        leftTable.addCell(createInfoCell("Age/YOB", age, FontHelper.FONT_NORMAL, FontHelper.FONT_NORMAL));
        leftTable.addCell(createInfoCell("Phone", phone, FontHelper.FONT_NORMAL, FontHelper.FONT_NORMAL));
        leftTable.addCell(createInfoCell("Ordered By", createdBy, FontHelper.FONT_NORMAL, FontHelper.FONT_NORMAL));
        
        PdfPCell mainCell = new PdfPCell(leftTable);
        mainCell.setBorder(PdfPCell.NO_BORDER);
        return mainCell;
    }

    private PdfPCell createPatientInfoRight(TestOrder order, PatientSummaryDTO patient) {
        PdfPTable rightTable = new PdfPTable(1);
        rightTable.setWidthPercentage(100);
        
        String createdOn = (order.getCreatedAt() != null) ? signOffFormatter.format(order.getCreatedAt()) : "N/A";
        String runOn = (order.getRunAt() != null) ? signOffFormatter.format(order.getRunAt()) : "N/A";

        rightTable.addCell(createInfoCell("Patient ID", order.getPatientCode(), FontHelper.FONT_NORMAL, FontHelper.FONT_NORMAL));
        rightTable.addCell(createInfoCell("Gender", order.getGender(), FontHelper.FONT_NORMAL, FontHelper.FONT_NORMAL));
        rightTable.addCell(createInfoCell("Status", order.getStatus(), FontHelper.FONT_NORMAL, FontHelper.FONT_BOLD));
        rightTable.addCell(createInfoCell("Ordered On", createdOn, FontHelper.FONT_NORMAL, FontHelper.FONT_NORMAL));
        rightTable.addCell(createInfoCell("Completed On", runOn, FontHelper.FONT_NORMAL, FontHelper.FONT_NORMAL));

        PdfPCell mainCell = new PdfPCell(rightTable);
        mainCell.setBorder(PdfPCell.NO_BORDER);
        return mainCell;
    }

    private PdfPTable createResultsTable(TestOrder order) throws DocumentException {
        PdfPTable table = new PdfPTable(new float[] { 1f, 5f, 3f, 3f, 2f, 3f });
        table.setWidthPercentage(100);

        table.addCell(createHeaderCell("No."));
        table.addCell(createHeaderCell("Test Name"));
        table.addCell(createHeaderCell("Reference Range"));
        table.addCell(createHeaderCell("Result"));
        table.addCell(createHeaderCell("Unit")); 
        table.addCell(createHeaderCell("Instrument/Method"));

        List<TestResult> results = testResultRepository.findAllById(order.getTestResultIds());
        int stt = 1;

        for (TestResult res : results) {
            boolean isAbnormal = checkAbnormal(res.getValue(), res.getReferenceRange());
            Font resultFont = isAbnormal ? FontHelper.FONT_RESULT_BOLD : FontHelper.FONT_NORMAL;
            String resultValue = res.getValue();
            
            String unit = (res.getUnitOfMeasure() != null) ? res.getUnitOfMeasure() : "";
            String instrument = (res.getInstrumentUsed() != null) ? res.getInstrumentUsed() : "";

            table.addCell(createCell(String.valueOf(stt++), FontHelper.FONT_NORMAL, Element.ALIGN_CENTER));
            table.addCell(createCell(res.getTestType(), FontHelper.FONT_NORMAL, Element.ALIGN_LEFT));
            table.addCell(createCell(res.getReferenceRange(), FontHelper.FONT_NORMAL, Element.ALIGN_CENTER));
            table.addCell(createCell(resultValue, resultFont, Element.ALIGN_CENTER)); 
            table.addCell(createCell(unit, FontHelper.FONT_NORMAL, Element.ALIGN_CENTER));
            table.addCell(createCell(instrument, FontHelper.FONT_NORMAL, Element.ALIGN_CENTER));
        }
        return table;
    }

    private PdfPTable createSignatureTable(TestOrder order) {
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        table.getDefaultCell().setBorder(PdfPCell.NO_BORDER);
        
        Date createdAt = order.getCreatedAt();
        Date runAt = order.getRunAt();
        Date signDate;

        if (runAt != null) {
            if (createdAt != null && runAt.before(createdAt)) {
                signDate = createdAt;
            } else {
                signDate = runAt;
            }
        } else {
            signDate = (createdAt != null) ? createdAt : new Date();
        }

        String dateStr = signOffFormatter.format(signDate);

        PdfPCell cellLeft = new PdfPCell();
        cellLeft.setBorder(PdfPCell.NO_BORDER);
        cellLeft.addElement(createParagraph(dateStr, FontHelper.FONT_ITALIC, Element.ALIGN_CENTER));
        cellLeft.addElement(createParagraph("HEAD OF DEPARTMENT", FontHelper.FONT_BOLD, Element.ALIGN_CENTER));
        cellLeft.addElement(new Paragraph("\n\n\n"));
        cellLeft.addElement(createParagraph("(Full Name)", FontHelper.FONT_NORMAL, Element.ALIGN_CENTER));
        table.addCell(cellLeft);

        String technicianName = (order.getRunBy() != null) ? order.getRunBy() : "(Full Name)";
        PdfPCell cellRight = new PdfPCell();
        cellRight.setBorder(PdfPCell.NO_BORDER);
        cellRight.addElement(createParagraph(dateStr, FontHelper.FONT_ITALIC, Element.ALIGN_CENTER));
        cellRight.addElement(createParagraph("TECHNICIAN", FontHelper.FONT_BOLD, Element.ALIGN_CENTER));
        cellRight.addElement(new Paragraph("\n\n\n"));
        cellRight.addElement(createParagraph(technicianName, FontHelper.FONT_NORMAL, Element.ALIGN_CENTER));
        table.addCell(cellRight);
        
        return table;
    }
    
    private boolean checkAbnormal(String valueStr, String rangeStr) {
        if (valueStr == null || rangeStr == null || rangeStr.trim().isEmpty()) return false;

        try {
            double value = Double.parseDouble(valueStr);
            String[] parts = rangeStr.split("-");
            if (parts.length != 2) return false; 

            double low = Double.parseDouble(parts[0].trim());
            double high = Double.parseDouble(parts[1].trim());

            return (value < low || value > high);
        } catch (NumberFormatException e) {
            return false; 
        }
    }

    private PdfPCell createCell(String content, Font font, int alignment) {
        String safeContent = (content != null) ? content : "";
        
        PdfPCell cell = new PdfPCell(new Phrase(safeContent, font));
        cell.setHorizontalAlignment(alignment);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cell.setPadding(5);
        return cell;
    }
    
    private PdfPCell createHeaderCell(String content) {
        PdfPCell cell = createCell(content, FontHelper.FONT_BOLD, Element.ALIGN_CENTER);
        cell.setBackgroundColor(Color.LIGHT_GRAY);
        return cell;
    }
    
    private Paragraph createParagraph(String content, Font font, int alignment) {
        String safeContent = (content != null) ? content : "";
        Paragraph p = new Paragraph(safeContent, font);
        p.setAlignment(alignment);
        return p;
    }
}