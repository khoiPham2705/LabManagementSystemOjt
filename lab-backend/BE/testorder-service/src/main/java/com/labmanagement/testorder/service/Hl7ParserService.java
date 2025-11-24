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
        

        if (!(message instanceof ORU_R01)) {
            throw new Exception("Invalid HL7 message type. Expected ORU_R01.");
        }
        ORU_R01 oruMessage = (ORU_R01) message; 

        // =========================================================

        // =========================================================
        String mshInstrumentName = null;
        String mshInstrumentId = null;


        if (oruMessage.getMSH().getMsh3_SendingApplication() != null) {
            mshInstrumentName = oruMessage.getMSH().getMsh3_SendingApplication().getHd1_NamespaceID().getValue();
        }
        
  
        if (oruMessage.getMSH().getMsh4_SendingFacility() != null) {
            mshInstrumentId = oruMessage.getMSH().getMsh4_SendingFacility().getHd1_NamespaceID().getValue();
        }
        // =========================================================


        for (ORU_R01_PATIENT_RESULT patientResult : oruMessage.getPATIENT_RESULTAll()) {
            for (ORU_R01_ORDER_OBSERVATION orderObservation : patientResult.getORDER_OBSERVATIONAll()) {
                for (ORU_R01_OBSERVATION obsGroup : orderObservation.getOBSERVATIONAll()) {
                    
                    TestResultInputDTO dto = new TestResultInputDTO();
                    OBX obx = obsGroup.getOBX(); 
                    
  
                    String testName = obx.getObx3_ObservationIdentifier().getText().getValue();
                    String value = "";
                    if (obx.getObx5_ObservationValue(0).getData() != null) {
                        value = obx.getObx5_ObservationValue(0).getData().toString();
                    }
                    
                    String range = obx.getObx7_ReferencesRange().getValue();
                    String flag = (obx.getObx8_AbnormalFlags() != null && obx.getObx8_AbnormalFlags().length > 0) 
                                    ? obx.getObx8_AbnormalFlags(0).getValue() : null; 
                    

                    String unit = "";
                    if (obx.getObx6_Units() != null) {
                        unit = obx.getObx6_Units().getCe1_Identifier().getValue();
                        if (unit == null || unit.isEmpty()) {
                            unit = obx.getObx6_Units().getCe2_Text().getValue();
                        }
                    }

    
                    dto.setOrderCode(orderCode);
                    dto.setTestType(testName);
                    dto.setValue(value);
                    dto.setUnitOfMeasure(unit);
                    dto.setReferenceRange(range);
                    dto.setRawPayload(hl7String); 
                    
               
                    dto.setInstrumentUsed(mshInstrumentName);
                    dto.setInstrumentId(mshInstrumentId);


                    List<ReagentUsageDTO> parsedReagents = new ArrayList<>();
                    List<NTE> nteSegments = obsGroup.getNTEAll(); 

                    for (NTE nte : nteSegments) {
                        String fullComment = Arrays.stream(nte.getNte3_Comment())
                                                .map(FT::getValue) 
                                                .filter(Objects::nonNull)
                                                .collect(Collectors.joining("|")); 
                        

                        if (fullComment.startsWith("REAGENT_NAME:") || fullComment.startsWith("REAGENT_ID:")) {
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


            String cleanComment = nteComment
                                    .replace("\\E\\F\\E\\", "|") 
                                    .replace("\\F\\", "|")      
                                    .replace("\\", "|");         

            // 2. Cắt chuỗi bằng dấu '|'
            String[] tokens = cleanComment.split("\\|");

            for (String part : tokens) {
                String[] kv = part.split(":", 2); 
                if (kv.length == 2) {
                    parts.put(kv[0].trim(), kv[1].trim());
                }
            }
            
            String id = parts.get("REAGENT_ID");    
            String name = parts.get("REAGENT_NAME"); 
            String lot = parts.get("LOT_NUMBER_ID");           
            String unit = parts.get("UNIT");
            
            Double qty = 1.0;
            String qtyStr = parts.get("QTY");
            if (qtyStr != null) {
                try {
                    qty = Double.parseDouble(qtyStr);
                } catch (NumberFormatException e) { }
            }

            if ((id != null && !id.isBlank()) || (name != null && !name.isBlank())) {
                ReagentUsageDTO dto = new ReagentUsageDTO();
                
                dto.setReagentId(id);     
                dto.setReagentName(name); 
                
                dto.setReagentLot(lot != null ? lot : "Unknown");
                dto.setQuantityUsed(qty);
                dto.setUnitOfMeasure(unit);
                
                return dto;
            }
        } catch (Exception e) {
            System.err.println("Failed to parse Reagent NTE string: " + nteComment);
        }
        return null;
    }
}