package com.labmanagement.testorder.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "DTO for ingesting raw HL7 data (SRS 3.5.2.1)")
public class RawResultInputDTO {

    @NotBlank(message = "Order code is required")
    @Schema(description = "The Order Code (e.g., ORD-0001) this result belongs to.")
    private String orderCode;

    @Schema(description = "The raw HL7 (v2) message string.", 
        example = "MSH|^~\\\\&|LabSys|MainLab|ClinicalApp|Hospital|20251105110000||ORU^R01|MSG-MCV-MCH|P|2.5.1\nPID|1||PAT-0003||Le^Van^C||19851105|M\nOBR|1|ORD-0023||PANEL^CBC Panel 3^L|||20251105105000\nOBX|1|NM|MCV^MCV^L|1|85|fL|80-100|N|||F\nNTE|1|L|REAGENT_NAME:Diluent~LOT:DIL-XYZ~QTY:1.5~UNIT:ml\nNTE|2|L|REAGENT_NAME:Cleaner~LOT:CLEAN-123~QTY:1.0~UNIT:ml\nOBX|2|NM|MCH^MCH^L|1|30|pg|27-33|N|||F\nNTE|1|L|REAGENT_NAME:Diluent~LOT:DIL-XYZ~QTY:1.5~UNIT:ml\nNTE|2|L|REAGENT_NAME:Staining~LOT:STAIN-ABC~QTY:70.0~UNIT:µL\nOBX|3|NM|MCHC^MCHC^L|1|34|g/dL|32-36|N|||F\nNTE|1|L|REAGENT_NAME:Diluent~LOT:DIL-XYZ~QTY:1.5~UNIT:ml\nNTE|2|L|REAGENT_NAME:Lysing~LOT:LYS-DEF~QTY:50.0~UNIT:µL")
private String rawPayload;
}