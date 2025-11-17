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
                                            String instrumentUsed,
                                            String reagentUsed,
                                            Double quantityUsed,
                                            String unitOfMeasure) throws Exception {

        ORU_R01 oru = new ORU_R01();
        oru.initQuickstart("ORU", "R01", "P");

        // MSH
        MSH msh = oru.getMSH();
        msh.getSendingApplication().getNamespaceID().setValue("InstrumentService");
        msh.getMessageControlID().setValue(UUID.randomUUID().toString());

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

        // Add NTE for instrument
        if (instrumentUsed != null && !instrumentUsed.isBlank()) {
            NTE nte = oru.getPATIENT_RESULT()
                    .getORDER_OBSERVATION()
                    .getOBSERVATION()
                    .getNTE();
            nte.getNte3_Comment(0).setValue("INSTRUMENT:" + instrumentUsed);
        }

        // Add reagent usage as NTE with structured content
        if (reagentUsed != null && !reagentUsed.isBlank()) {
            NTE nte2 = oru.getPATIENT_RESULT()
                    .getORDER_OBSERVATION()
                    .getOBSERVATION()
                    .getNTE();
            String qty = quantityUsed != null ? String.valueOf(quantityUsed) : "";
            String comment = String.format("REAGENT_NAME:%s|QTY:%s|UNIT:%s", reagentUsed, qty, unitOfMeasure == null ? "" : unitOfMeasure);
            nte2.getNte3_Comment(0).setValue(comment);
        }

        return parser.encode(oru);
    }
}
