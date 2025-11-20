package com.labmanagement.patient.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Represents the usage of a single reagent (Contract DTO)")
public class ReagentUsageDTO {


    private String reagentId;

    
    @Schema(description = "Reagent Name", example = "Diluent")
    private String reagentName;

    @Schema(description = "Reagent Lot", example = "LOT-456A")
    private String reagentLot;

    @Schema(description = "Quantities Used", example = "1.5")
    private Double quantityUsed;

    @Schema(description = "Unit Of Measure", example = "ml")
    private String unitOfMeasure;
}
