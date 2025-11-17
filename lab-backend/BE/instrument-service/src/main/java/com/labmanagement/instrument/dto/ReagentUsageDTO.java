package com.labmanagement.instrument.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO used to pass detailed reagent usage information,
 * typically constructed in the service layer and used for HL7 generation.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReagentUsageDTO {
    private String reagentId;
    private String reagentName;
    private Double quantityUsed;
    private String unit;
    private String unitOfMeasureId;
}