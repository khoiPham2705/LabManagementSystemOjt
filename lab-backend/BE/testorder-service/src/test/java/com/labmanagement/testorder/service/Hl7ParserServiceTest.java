package com.labmanagement.testorder.service;

import com.labmanagement.testorder.dto.TestResultInputDTO;
import com.labmanagement.testorder.model.RawResultQueue;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("HL7 Parser Service Tests (BDD)")
class Hl7ParserServiceTest {

    private final Hl7ParserService hl7ParserService = new Hl7ParserService();

    @Nested
    @DisplayName("Parsing Raw HL7 Messages")
    class ParseMessageTests {

        @Test
        @DisplayName("Should extract all details correctly from a real-world HL7 message")
        void testParseRealWorldHL7() throws Exception {
            // Given
            String realHl7 = 
                "MSH|^~\\&|Alternative Device|691e7e9c8fdca70bded30b24|||20251124125426.502+0000||ORU^R01^ORU_R01|c252880c-9f70-46a4-b460-89c114ec18f5|P|2.5.1\r" +
                "OBR|1|ORD-0025|ORD-0025|MCV^MCV\r" +
                "OBX|1|ST|MCV^MCV||70|mL\r" +
                "NTE|||REAGENT_ID:69189ee8140b114d6bcf375f\\E\\F\\E\\REAGENT_NAME:Blood Glucose Reagent testtttttt\\E\\F\\E\\LOT_NUMBER_ID:6543221a1b2c3d4e5f678a03\\E\\F\\E\\QTY:2.5\\E\\F\\E\\UNIT:mL";

            RawResultQueue queue = new RawResultQueue();
            queue.setRawPayload(realHl7);
            queue.setOrderCode("ORD-0025");

            // When
            List<TestResultInputDTO> results = hl7ParserService.parseRawHl7Message(queue);

            // Then
            assertNotNull(results);
            assertEquals(1, results.size());

            TestResultInputDTO result = results.get(0);
            
            // Verify Basic Info
            assertAll("Basic Information",
                () -> assertEquals("ORD-0025", result.getOrderCode()),
                () -> assertEquals("MCV", result.getTestType()),
                () -> assertEquals("70", result.getValue()),
                () -> assertEquals("mL", result.getUnitOfMeasure()),
                () -> assertEquals("691e7e9c8fdca70bded30b24", result.getInstrumentId())
            );

            // Verify Reagent Info
            assertNotNull(result.getReagentsUsed());
            assertEquals(1, result.getReagentsUsed().size());
            
            var reagent = result.getReagentsUsed().get(0);
            assertAll("Reagent Details",
                () -> assertEquals("69189ee8140b114d6bcf375f", reagent.getReagentId(), "Reagent ID"),
                () -> assertEquals("Blood Glucose Reagent testtttttt", reagent.getReagentName(), "Reagent Name"),
                () -> assertEquals("6543221a1b2c3d4e5f678a03", reagent.getReagentLot(), "Lot Number"),
                () -> assertEquals(2.5, reagent.getQuantityUsed(), "Quantity"),
                () -> assertEquals("mL", reagent.getUnitOfMeasure(), "Unit")
            );
        }
    }

    @Nested
    @DisplayName("Extracting Order Code")
    class ExtractOrderCodeTests {

        @Test
        @DisplayName("Should extract code successfully from valid HL7 2.5.1")
        void testExtractSuccess() throws Exception {
            // Given
            String hl7 = "MSH|^~\\&|Analyzer||||||ORU^R01|MSGID123|P|2.5.1\r" +
                    "PID|1||123\r" +
                    "ORC|RE\r" +
                    "OBR|1|ORD-5555|FILL-999|Test";

            // When
            String code = hl7ParserService.extractOrderCode(hl7);

            // Then
            assertEquals("ORD-5555", code);
        }
    }
}