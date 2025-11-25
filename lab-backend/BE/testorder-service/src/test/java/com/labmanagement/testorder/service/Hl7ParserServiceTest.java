package com.labmanagement.testorder.service;

import com.labmanagement.testorder.dto.TestResultInputDTO;
import com.labmanagement.testorder.model.RawResultQueue;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class Hl7ParserServiceTest {

    private final Hl7ParserService hl7ParserService = new Hl7ParserService();

    @Test
    @DisplayName("Should parse Real World HL7 with specific escape sequence \\E\\F\\E\\ correctly")
    void testParseRealWorldHL7_WithComplexEscaping() throws Exception {
        // Đây là chuỗi HL7 thực tế bạn cung cấp.
        // Lưu ý: Trong Java String, dấu '\' phải được escape thành '\\'.
        // Ví dụ: "\E\F\E\" trong thực tế phải viết là "\\E\\F\\E\\" trong code Java.
        String realHl7 = 
            "MSH|^~\\&|Alternative Device|691e7e9c8fdca70bded30b24|||20251124125426.502+0000||ORU^R01^ORU_R01|c252880c-9f70-46a4-b460-89c114ec18f5|P|2.5.1\r" +
            "OBR|1|ORD-0025|ORD-0025|MCV^MCV\r" +
            "OBX|1|ST|MCV^MCV||70|mL\r" +
            // NTE chứa thông tin Reagent với dấu phân cách đặc biệt \E\F\E\
            "NTE|||REAGENT_ID:69189ee8140b114d6bcf375f\\E\\F\\E\\REAGENT_NAME:Blood Glucose Reagent testtttttt\\E\\F\\E\\LOT_NUMBER_ID:6543221a1b2c3d4e5f678a03\\E\\F\\E\\QTY:2.5\\E\\F\\E\\UNIT:mL";

        RawResultQueue queue = new RawResultQueue();
        queue.setRawPayload(realHl7);
        queue.setOrderCode("ORD-0025"); // Phải khớp với OBR

        // Thực thi
        List<TestResultInputDTO> results = hl7ParserService.parseRawHl7Message(queue);

        // 1. Kiểm tra số lượng kết quả
        assertNotNull(results);
        assertEquals(1, results.size());

        TestResultInputDTO result = results.get(0);

        // 2. Kiểm tra thông tin kết quả chính
        assertEquals("ORD-0025", result.getOrderCode());
        assertEquals("MCV", result.getTestType());
        assertEquals("70", result.getValue());
        assertEquals("mL", result.getUnitOfMeasure());
        // Kiểm tra Instrument ID lấy từ MSH-4
        assertEquals("691e7e9c8fdca70bded30b24", result.getInstrumentId());

        // 3. KIỂM TRA PHẦN REAGENT (Quan trọng nhất)
        assertNotNull(result.getReagentsUsed());
        assertEquals(1, result.getReagentsUsed().size());

        var reagent = result.getReagentsUsed().get(0);

        // ID: verify lấy đúng chuỗi dài
        assertEquals("69189ee8140b114d6bcf375f", reagent.getReagentId(), "Reagent ID mismatch");
        
        // Name: verify lấy đúng tên
        assertEquals("Blood Glucose Reagent testtttttt", reagent.getReagentName(), "Reagent Name mismatch");
        
        // Lot: verify lấy đúng ID Lot dài
        assertEquals("6543221a1b2c3d4e5f678a03", reagent.getReagentLot(), "Lot Number mismatch");
        
        // Qty & Unit
        assertEquals(2.5, reagent.getQuantityUsed());
        assertEquals("mL", reagent.getUnitOfMeasure());
    }

    @Test
    @DisplayName("Should extract Order Code from OBR segment with correct HL7 2.5.1 format")
    void testExtractOrderCode() throws Exception {
        // Chuỗi này đảm bảo đúng cấu trúc để HAPI không báo lỗi Version hay thiếu trường
        // MSH-9: ORU^R01
        // MSH-10: MSGID123 (Message Control ID)
        // MSH-11: P (Processing ID)
        // MSH-12: 2.5.1 (Version ID - Phải khớp với import trong Service)
        String hl7 = "MSH|^~\\&|Analyzer||||||ORU^R01|MSGID123|P|2.5.1\r" +
                "PID|1||123\r" +
                "ORC|RE\r" +
                "OBR|1|ORD-5555|FILL-999|Test";

        String code = hl7ParserService.extractOrderCode(hl7);
        
        assertNotNull(code);
        assertEquals("ORD-5555", code);
    }
}