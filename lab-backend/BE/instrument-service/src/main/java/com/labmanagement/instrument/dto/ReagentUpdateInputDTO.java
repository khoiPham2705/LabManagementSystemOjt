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
public class ReagentUpdateInputDTO {

    
    @Schema(description = "Reagent name", example = "Blood Glucose")
    private String name;


    @Schema(description = "Short description of the reagent", example = "Used for glucose testing")
    private String description;



    @Schema(description = "Catalog number id", example = "651234abcd1234abcd5678f0")
    private String catalogNumberId;

 
    @Schema(description = "Manufacturer id", example = "651234abcd1234abcd5678f0")
    private String manufacturerId;

  
    @Schema(description = "Batch/lot number id", example = "651234abcd1234abcd5678f0")
    private String lotNumberId;


    @Schema(description = "Expiration date (YYYY-MM-DD)", example = "2025-10-05")
    private String expirationDate;

    @Schema(description = "Vendor information", example = "651234abcd1234abcd5678f0")
    private String vendorId;
}
