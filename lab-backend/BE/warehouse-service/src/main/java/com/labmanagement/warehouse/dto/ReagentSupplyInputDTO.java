package com.labmanagement.warehouse.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * DTO for logging a new reagent supply receipt in the Warehouse Service.
 * Renamed from ReagentHistoryInputDTO to ReagentSupplyInputDTO.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "DTO for logging a new reagent supply receipt")
public class ReagentSupplyInputDTO {

    // Mandatory ID from Instrument Service to link the record
    @NotBlank(message = "Instrument Reagent ID is required for history snapshot.")
    @Schema(description = "ID of the master reagent record in the Instrument Service.", example = "651234abcd1234abcd5678ef")
    private String ReagentId;

    @NotBlank(message = "Purchase Order number is required.")
    @Schema(description = "Purchase Order (PO) number.", example = "PO-2025-5001")
    private String purchaseOrderNumber;
    
    @NotBlank(message = "Vendor name is required.")
    @Schema(description = "Name of the vendor who supplied the reagent.", example = "Fisher Scientific")
    private String vendorName;
    
    @NotNull(message = "Quantity received must be specified.")
    @Min(value = 1, message = "Quantity received must be at least 1.")
    @Schema(description = "Quantity of reagent units received.", example = "10")
    private Integer quantityReceived;
    
    @NotBlank(message = "Unit of measure is required.")
    @Schema(description = "The unit of measure (e.g., Box, Bottle).", example = "Bottle")
    private String unitOfMeasure; 

    @NotBlank(message = "Storage location is required.")
    @Schema(description = "Initial physical storage location.", example = "Refrigerator A")
    private String initialStorageLocation;
    
    @NotBlank(message = "User ID of the receiver is required.")
    @Schema(description = "ID of the user who received and logged the shipment.")
    private String receivedByUserId; 

    // Optional fields for vendor tracking or specific details
    @Schema(description = "Optional: Vendor's internal ID.", example = "V-987")
    private String vendorId; 
}
