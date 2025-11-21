package com.labmanagement.testorder.service;

import com.labmanagement.testorder.dto.TestResultInputDTO;
import com.labmanagement.testorder.model.RawResultQueue;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import java.util.List;

class Hl7ParserServiceTest {

    private final Hl7ParserService parserService = new Hl7ParserService();

    @Test
    void testParseRawHl7Message_ShouldExtractAllDetails() throws Exception {
        // 1. Prepare Mock Data (Giả lập chuỗi HL7 phức tạp)
        // Chú ý: Dùng \\F\\ để giả lập ký tự thoát
        String hl7Payload = 
            "MSH|^~\\&|InstrumentService||||20251119||ORU^R01|MSG001|P|2.5.1\r" +
            "OBR|1|ORD-0021|ORD-0021|MCH^MCH\r" +
            "OBX|1|NM|MCH^MCH^L|1|40|pg||H|||F\r" + 
            "NTE|1|L|INSTRUMENT:Blood Analyzer Model dfX\r" + // Test lấy tên máy
            "NTE|2|L|REAGENT_NAME:Glucose\\F\\LOT:LOT-123\\F\\QTY:1.0\\F\\UNIT:ml"; // Test cắt chuỗi \F\

        RawResultQueue rawQueue = new RawResultQueue();
        rawQueue.setOrderCode("ORD-0021");
        rawQueue.setRawPayload(hl7Payload);

        // 2. Act (Chạy hàm)
        List<TestResultInputDTO> results = parserService.parseRawHl7Message(rawQueue);

        // 3. Assert (Kiểm tra kết quả)
        Assertions.assertNotNull(results);
        Assertions.assertEquals(1, results.size());

        TestResultInputDTO result = results.get(0);
        
        // Kiểm tra thông tin cơ bản
        Assertions.assertEquals("ORD-0021", result.getOrderCode());
        Assertions.assertEquals("MCH", result.getTestType());
        Assertions.assertEquals("40", result.getValue());
        Assertions.assertEquals("pg", result.getUnitOfMeasure());
        
        // 🎯 Kiểm tra Logic tách tên Máy
        Assertions.assertEquals("Blood Analyzer Model dfX", result.getInstrumentUsed());
        
        // 🎯 Kiểm tra Logic tách Reagent với dấu \F\
        Assertions.assertNotNull(result.getReagentsUsed());
        Assertions.assertEquals(1, result.getReagentsUsed().size());
        Assertions.assertEquals("Glucose", result.getReagentsUsed().get(0).getReagentName());
        Assertions.assertEquals("LOT-123", result.getReagentsUsed().get(0).getReagentLot());
    }
}