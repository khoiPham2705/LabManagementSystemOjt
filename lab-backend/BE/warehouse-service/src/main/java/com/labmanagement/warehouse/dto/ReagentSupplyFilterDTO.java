package com.labmanagement.warehouse.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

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

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Schema(description = "Start date for the receipt date range (YYYY-MM-DD).", example = "2024-01-01")
    private LocalDate startDate;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Schema(description = "End date for the receipt date range (YYYY-MM-DD).", example = "2024-03-31")
    private LocalDate endDate;
}
