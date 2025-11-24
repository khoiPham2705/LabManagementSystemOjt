package com.labmanagement.instrument.service;

import ca.uhn.hl7v2.DefaultHapiContext;
import ca.uhn.hl7v2.HapiContext;
import ca.uhn.hl7v2.model.v251.message.ORU_R01;
import ca.uhn.hl7v2.model.v251.segment.MSH;
import ca.uhn.hl7v2.model.v251.segment.OBR;
import ca.uhn.hl7v2.model.v251.segment.OBX;
import ca.uhn.hl7v2.model.v251.segment.NTE;
import ca.uhn.hl7v2.parser.PipeParser;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class Hl7BuilderService {

    private final HapiContext context = new DefaultHapiContext();
    private final PipeParser parser = context.getPipeParser();

    public String buildOruFromBloodAnalysis(String orderCode,
                                            String testType,
                                            String value,
                                            // 1. ADDED: Parameter for the unique Instrument ID (e.g., INT-0009)
                                            String instrumentId, 
                                            // 2. Used for Instrument Name (e.g., Blood Analyzer Model dfX)
                                            String instrumentUsed,
                                            String reagentUsed,
                                            String reagentId,
                                            String reagentLotNumberId,
                                            Double quantityUsed,
                                            String unitOfMeasure) throws Exception {

        ORU_R01 oru = new ORU_R01();
        oru.initQuickstart("ORU", "R01", "P");

        // MSH - FIX INSTRUMENT IDENTIFICATION
        MSH msh = oru.getMSH();
        
        // FIX 1: Set MSH-3 (Sending Facility) to the unique Instrument ID
        if (instrumentId != null && !instrumentId.isBlank()) {
            msh.getSendingFacility().getHd1_NamespaceID().setValue(instrumentId);
        }
        
        // FIX 2: Set MSH-4 (Sending Application) to the Instrument Name
        msh.getSendingApplication().getNamespaceID().setValue(instrumentUsed); 
        
        msh.getMessageControlID().setValue(UUID.randomUUID().toString());

        // OBR and OBX segments remain the same (omitted for brevity)
        // ...
        
        // OBR
        OBR obr = oru.getPATIENT_RESULT().getORDER_OBSERVATION().getOBR();
        obr.getSetIDOBR().setValue("1");
        obr.getObr2_PlacerOrderNumber().getEi1_EntityIdentifier().setValue(orderCode);
        obr.getObr3_FillerOrderNumber().getEi1_EntityIdentifier().setValue(orderCode);
        obr.getObr4_UniversalServiceIdentifier().getCe1_Identifier().setValue(testType);
        obr.getObr4_UniversalServiceIdentifier().getText().setValue(testType);

        // OBX - primary numeric/text result
        OBX obx = oru.getPATIENT_RESULT()
                        .getORDER_OBSERVATION()
                        .getOBSERVATION()
                        .getOBX();

        obx.getSetIDOBX().setValue("1");
        obx.getValueType().setValue("ST");
        obx.getObx3_ObservationIdentifier().getCe1_Identifier().setValue(testType);
        obx.getObx3_ObservationIdentifier().getText().setValue(testType);
        // set observation value via Varies -> ST
        ca.uhn.hl7v2.model.Varies varies = obx.getObx5_ObservationValue(0);
        varies.setData(new ca.uhn.hl7v2.model.v251.datatype.ST(oru));
        ((ca.uhn.hl7v2.model.v251.datatype.ST) varies.getData()).setValue(value);

        if (unitOfMeasure != null) {
            obx.getObx6_Units().getCe1_Identifier().setValue(unitOfMeasure);
        }
        
        // REMOVE INSTRUMENT NTE: Instrument ID/Name is now in MSH.
        // The original logic for adding "INSTRUMENT:" has been deleted.

        // Add reagent usage as NTE with structured content (includes ID, name, quantity, and unit)
        if (reagentUsed != null && !reagentUsed.isBlank()) {
            // HAPI will correctly create the first NTE segment here.
            NTE nte = oru.getPATIENT_RESULT() 
                      .getORDER_OBSERVATION()
                      .getOBSERVATION()
                      .getNTE(); 
            
            String qty = quantityUsed != null ? String.valueOf(quantityUsed) : "";
            String reagentIdValue = reagentId != null ? reagentId : "";
            String lotNumberId = reagentLotNumberId != null ? reagentLotNumberId : "Unknown";
            
            // Include REAGENT_ID and LOT_NUMBER_ID in the NTE comment using HL7 field separator (\F\)
            String comment = String.format("REAGENT_ID:%s\\F\\REAGENT_NAME:%s\\F\\LOT_NUMBER_ID:%s\\F\\QTY:%s\\F\\UNIT:%s", 
                                            reagentIdValue,
                                            reagentUsed,
                                            lotNumberId,
                                            qty, 
                                            unitOfMeasure == null ? "" : unitOfMeasure);
            
            nte.getNte3_Comment(0).setValue(comment);
        }

        return parser.encode(oru);
    }
}