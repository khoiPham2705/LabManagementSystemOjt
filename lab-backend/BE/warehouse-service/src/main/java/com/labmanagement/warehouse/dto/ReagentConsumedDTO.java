package com.labmanagement.warehouse.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReagentConsumedDTO {
    private String reagentName;
    private String reagentLot;
    private Double quantityUsed; 
    private String unitOfMeasure;
}
