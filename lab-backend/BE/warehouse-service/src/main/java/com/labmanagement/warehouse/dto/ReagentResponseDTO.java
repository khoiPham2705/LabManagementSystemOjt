package com.labmanagement.warehouse.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDate;

/**
 * Lightweight DTO for receiving reagent data from the Instrument Service.
 * Mirrors the response shape of Instrument Service's ReagentOutputDTO.
 */
@Data
@Schema(description = "Response model for reagent data fetched from Instrument Service")
public class ReagentResponseDTO {

    @Schema(description = "Unique reagent ID from Instrument Service", example = "651234abcd1234abcd5678ef")
    private String id;

    @Schema(description = "Auto-generated reagent code", example = "REA-0042")
    private String reagentCode;

    @Schema(description = "Reagent name", example = "Blood Glucose Reagent")
    private String name;

    @Schema(description = "Catalog number used for ordering", example = "771234abcd1234abcd5678ef")
    private String catalogNumberId;

    @Schema(description = "Manufacturer name", example = "771234abcd1234abcd5678ef")
    private String manufacturerId;

    @Schema(description = "Lot number of the reagent", example = "771234abcd1234abcd5678efA")
    private String lotNumberId;

    @Schema(description = "Expiration date of the reagent", example = "2025-12-31")
    private LocalDate expirationDate;

    @Schema(description = "ID of the associated vendor", example = "771234abcd1234abcd5678ef")
    private String vendorId;
}
