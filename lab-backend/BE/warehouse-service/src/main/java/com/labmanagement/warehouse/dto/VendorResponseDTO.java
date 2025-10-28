package com.labmanagement.warehouse.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "Vendor information associated with a reagent (fetched from Instrument Service)")
public class VendorResponseDTO {

    @Schema(description = "Vendor unique ID", example = "651234abcd1234abcd5678ef")
    private String id;

    @Schema(description = "Vender code", example = "VE-0001")
    private String vendorCode;

    @Schema(description = "Vendor name", example = "Thermo Fisher Scientific")
    private String vendorName;

    @Schema(description = "Vendor contact phone number", example = "0901234567")
    private String contact;

}
