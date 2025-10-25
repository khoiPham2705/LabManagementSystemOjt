package com.labmanagement.warehouse.dto;



import io.swagger.v3.oas.annotations.media.Schema;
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

    @Schema(description = "ID of the master reagent record in the Instrument Service.", example = "651234abcd1234abcd5678ef")
    private String ReagentId;

    @Schema(description = "Purchase Order (PO) number.", example = "PO-2025-5001")
    private String purchaseOrderNumber;
    
    @Schema(description = "Name of the vendor who supplied the reagent.", example = "Fisher Scientific")
    private String vendorName;
      
    @Schema(description = "Quantity of reagent units received.", example = "10")
    private String quantityReceived;
    
    @Schema(description = "The unit of measure (e.g., Box, Bottle).", example = "Bottle")
    private String unitOfMeasure; 

    @Schema(description = "Initial physical storage location.", example = "Refrigerator A")
    private String initialStorageLocation;
    
    @Schema(description = "ID of the user who received and logged the shipment.")
    private String receivedByUserId; 

    @Schema(description = "Vendor's internal ID.", example = "VE-0001")
    private String vendorId; 
}
