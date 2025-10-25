package com.labmanagement.warehouse.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "DTO for filtering reagent supply history records")
public class ReagentSupplyFilterDTO {

    @Schema(description = "Filter by Reagent name.", example = "Blood Glucose")
    private String reagentName;

    @Schema(description = "Filter by vendor name.", example = "Fisher")
    private String vendorName;

    @Schema(description = "Filter by unit of measure.", example = "Bottle")
    private String unitOfMeasure;

    @Schema(description = "Filter by quantity received (service applies exact match in-memory).", example = "10.0")
    private String quantity;

    @Schema(description = "Start date for the receipt date range (YYYY-MM-DD).", example = "2024-01-01")
    private String startDate;

    @Schema(description = "End date for the receipt date range (YYYY-MM-DD).", example = "2024-03-31")
    private String endDate;
}
