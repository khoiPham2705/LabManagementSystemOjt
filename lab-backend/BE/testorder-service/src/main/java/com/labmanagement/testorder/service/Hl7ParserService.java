package com.labmanagement.testorder.service;

import com.labmanagement.testorder.model.RawResultQueue;
import com.labmanagement.testorder.dto.TestResultInputDTO;
import com.labmanagement.testorder.dto.ReagentUsageDTO; // (Cần DTO này)

// Import HAPI HL7
import ca.uhn.hl7v2.DefaultHapiContext;
import ca.uhn.hl7v2.HapiContext;
import ca.uhn.hl7v2.model.Message;
import ca.uhn.hl7v2.model.v251.message.ORU_R01;
import ca.uhn.hl7v2.model.v251.group.ORU_R01_PATIENT_RESULT;
import ca.uhn.hl7v2.model.v251.group.ORU_R01_OBSERVATION; 
import ca.uhn.hl7v2.model.v251.group.ORU_R01_ORDER_OBSERVATION;
import ca.uhn.hl7v2.model.v251.segment.NTE;
import ca.uhn.hl7v2.model.v251.segment.OBR;
import ca.uhn.hl7v2.model.v251.segment.OBX;
import ca.uhn.hl7v2.parser.PipeParser;
import ca.uhn.hl7v2.model.v251.datatype.FT; 

import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class Hl7ParserService {

    // 1. Chuyển HAPI Context và Parser về đây
    private final HapiContext context = new DefaultHapiContext();
    private final PipeParser parser = context.getPipeParser();

    /**
     * Trích xuất Order Code (OBR-2) từ HL7.
     */
    public String extractOrderCode(String hl7String) throws Exception {
        Message message = parser.parse(hl7String);
        if (!(message instanceof ORU_R01)) {
            throw new Exception("Invalid HL7 message type. Expected ORU_R01.");
        }
        ORU_R01 oruMessage = (ORU_R01) message;

        OBR obr = oruMessage.getPATIENT_RESULT().getORDER_OBSERVATION().getOBR();
        String orderCode = obr.getObr2_PlacerOrderNumber().getEi1_EntityIdentifier().getValue();

        if (orderCode == null || orderCode.isBlank()) {
            orderCode = obr.getObr3_FillerOrderNumber().getEi1_EntityIdentifier().getValue();
        }
        
        if (orderCode == null || orderCode.isBlank()) {
            throw new Exception("HL7 message is missing Order Code (OBR-2 or OBR-3).");
        }
        return orderCode;
    }

    /**
     * Phân tích (parse) toàn bộ tin nhắn HL7 thành danh sách DTOs.
     */
    public List<TestResultInputDTO> parseRawHl7Message(RawResultQueue rawMessage) throws Exception {
        List<TestResultInputDTO> results = new ArrayList<>();
        String hl7String = rawMessage.getRawPayload();
        String orderCode = rawMessage.getOrderCode(); 
        
        Message message = parser.parse(hl7String);
        ORU_R01 oruMessage = (ORU_R01) message; // Giả định đã kiểm tra type

        for (ORU_R01_PATIENT_RESULT patientResult : oruMessage.getPATIENT_RESULTAll()) {
            for (ORU_R01_ORDER_OBSERVATION orderObservation : patientResult.getORDER_OBSERVATIONAll()) {
                for (ORU_R01_OBSERVATION obsGroup : orderObservation.getOBSERVATIONAll()) {
                    
                    TestResultInputDTO dto = new TestResultInputDTO();
                    OBX obx = obsGroup.getOBX(); 
                    
                    String testName = obx.getObx3_ObservationIdentifier().getText().getValue();
                    String unit = "";
                    if (obx.getObx6_Units() != null) {
                        unit = obx.getObx6_Units().getCe1_Identifier().getValue();
                        if (unit == null || unit.isEmpty()) {
                            unit = obx.getObx6_Units().getCe2_Text().getValue();
                        }
                    }
                    String value = obx.getObx5_ObservationValue(0).getData().toString();
                    String range = obx.getObx7_ReferencesRange().getValue();
                    String flag = (obx.getObx8_AbnormalFlags() != null && obx.getObx8_AbnormalFlags().length > 0) 
                                    ? obx.getObx8_AbnormalFlags(0).getValue() : null; 
                    
                    dto.setOrderCode(orderCode);
                    dto.setTestType(testName);
                    dto.setValue(value);
                    dto.setUnitOfMeasure(unit);
                    dto.setReferenceRange(range);
                    dto.setInterpretation(flag); 
                    dto.setRawPayload(hl7String); 
                    
                    List<ReagentUsageDTO> parsedReagents = new ArrayList<>();
                    List<NTE> nteSegments = obsGroup.getNTEAll(); 

                    for (NTE nte : nteSegments) {
                        String fullComment = Arrays.stream(nte.getNte3_Comment())
                                                .map(FT::getValue) 
                                                .filter(Objects::nonNull)
                                                .collect(Collectors.joining("|")); 
                        
                        if (fullComment.startsWith("REAGENT_NAME:")) {
                            ReagentUsageDTO reagentDto = parseReagentFromNTE(fullComment);
                            if (reagentDto != null) {
                                parsedReagents.add(reagentDto);
                            }
                        }
                    }
                    dto.setReagentsUsed(parsedReagents);
                    results.add(dto);
                }
            }
        }
        
        if (results.isEmpty()) {
            throw new Exception("HL7 message processed, but no OBX (Result) segments were found.");
        }
        return results;
    }

    /**
     * Helper private cho việc parse Reagent.
     */
    private ReagentUsageDTO parseReagentFromNTE(String nteComment) {
        try {
            Map<String, String> parts = new HashMap<>();
            for (String part : nteComment.split("\\|")) {
                String[] kv = part.split(":", 2); 
                if (kv.length == 2) {
                    parts.put(kv[0], kv[1]);
                }
            }
            
            String name = parts.get("REAGENT_NAME");
            String lot = parts.get("LOT");
            Double qty = Double.parseDouble(parts.get("QTY"));
            String unit = parts.get("UNIT");

            if (name != null && lot != null && qty != null && unit != null) {
                return new ReagentUsageDTO(name, lot, qty, unit);
            }
        } catch (Exception e) {
            System.err.println("Failed to parse Reagent NTE string: " + nteComment);
        }
        return null;
    }
}