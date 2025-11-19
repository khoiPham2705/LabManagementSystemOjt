package com.labmanagement.instrument.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Reagent Data Transfer Object used for responses")
public class ReagentOutputDTO {

    @Schema(description = "Unique identifier of the reagent", example = "651234abcd1234abcd5678ef")
    private String id;

    @Schema(description = "Auto-generated unique reagent code", example = "REA-0042")
    private String reagentCode;
    
    @Schema(description = "Reagent name", example = "Blood Glucose Reagent")
    private String name;

    @Schema(description = "Short description of the reagent", example = "Used for glucose testing")
    private String description;
   
    @Schema(description = "Full manufacturer info")
    private ManufacturerOutputDTO manufacturer;

    @Schema(description = "Full catalogNumber")
    private CatalogNumberOutputDTO catalogNumber;
    
    @Schema(description = "Full lotNumber")
    private LotNumberOutputDTO lotNumber;

    @Schema(description = "Expiration date (YYYY-MM-DD)", example = "2025-12-31")
    private String expirationDate;
   
    @Schema(description = "Full vendor information")
    private VendorOutputDTO vendor;

    @Schema(description = "Vendor id")
    private String vendorId;

    @Schema(description = "Catalog number id")
    private String catalogNumberId;

    @Schema(description = "Manufacturer id")
    private String manufacturerId;

    @Schema(description = "Lot number id")
    private String lotNumberId;

    @Schema(description = "Created timestamp", example = "2025-09-10T12:34:56")
    private Date createdAt;

    @Schema(description = "Updated timestamp", example = "2025-09-15T10:20:30")
    private Date updatedAt;

    @Schema(description = "User who create reagent", example = "admin")
    private String createdBy;//UserOutputDTO

    @Schema(description = "User who update reagent", example = "manager")
    private String updatedBy;
}
