package com.labmanagement.testorder.service;

import com.labmanagement.testorder.dto.TestResultInputDTO;
import com.labmanagement.testorder.model.RawResultQueue;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import java.util.List;

class Hl7ParserServiceTest {

    private final Hl7ParserService parserService = new Hl7ParserService();

    @Test
    void testParseRawHl7Message_ShouldExtractAllDetails_IncludingMSHAndNTE() throws Exception {
        // 1. Prepare Mock Data
        // MSH-3: "Blood Analyzer X"
        // MSH-4: "INST-ID-6900"
        // NTE: Chứa Reagent với dấu phân cách \E\F\E\
        String hl7Payload = 
            "MSH|^~\\&|Blood Analyzer X|INST-ID-6900|||20251119||ORU^R01|MSG001|P|2.5.1\r" +
            "OBR|1|ORD-0021|ORD-0021|MCH^MCH\r" +
            "OBX|1|NM|MCH^MCH^L|1|40|mL||H|||F\r" + 
            "NTE|1|L|REAGENT_ID:REAG-123\\E\\F\\E\\REAGENT_NAME:Glucose Reagent\\E\\F\\E\\LOT:L-999\\E\\F\\E\\QTY:1.0";

        RawResultQueue rawQueue = new RawResultQueue();
        rawQueue.setOrderCode("ORD-0021");
        rawQueue.setRawPayload(hl7Payload);

        // 2. Act
        List<TestResultInputDTO> results = parserService.parseRawHl7Message(rawQueue);

        // 3. Assert
        Assertions.assertNotNull(results);
        Assertions.assertEquals(1, results.size());

        TestResultInputDTO result = results.get(0);
        
        // Check Instrument (Lấy từ MSH)
        Assertions.assertEquals("Blood Analyzer X", result.getInstrumentUsed());
        Assertions.assertEquals("INST-ID-6900", result.getInstrumentId());
        
        // Check Reagent (Lấy từ NTE)
        Assertions.assertNotNull(result.getReagentsUsed());
        Assertions.assertEquals(1, result.getReagentsUsed().size());
        
        var reagent = result.getReagentsUsed().get(0);
        Assertions.assertEquals("REAG-123", reagent.getReagentId());
        Assertions.assertEquals("Glucose Reagent", reagent.getReagentName());
        Assertions.assertEquals("L-999", reagent.getReagentLot());
    }
}