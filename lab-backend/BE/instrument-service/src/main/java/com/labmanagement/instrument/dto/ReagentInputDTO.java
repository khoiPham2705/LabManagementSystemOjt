package com.labmanagement.instrument.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Reagent input object used for creation and update requests")
public class ReagentInputDTO {


    @Schema(description = "Reagent name", example = "Blood Glucose Reagent")
    private String name;


    @Schema(description = "Short description of the reagent", example = "Used for glucose testing")
    private String description;


    @Schema(description = "Catalog number provided by manufacturer", example = "CAT-0001")
    private String catalogNumber;


    @Schema(description = "Manufacturer's name", example = "Roche")
    private String manufacturer;
    

    @Schema(description = "Batch/lot number of reagent", example = "LOT-2025-01A")
    private String lotNumber;


    @Schema(description = "Expiration date (YYYY-MM-DD)", example = "2025-12-31")
    private String expirationDate;

    @Schema(description = "Vendor information")
    private String vendorId;
}
