package com.labmanagement.warehouse.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDate;
import java.util.Date;


/**
 * DTO for displaying an immutable reagent supply history record to the client.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "DTO for displaying an immutable reagent supply history record")
public class ReagentSupplyOutputDTO {

    @Schema(description = "Unique identifier of this history record (Reagent Supply ID)", example = "701234abcd1234abcd5678ef")
    private String id;

    @Schema(description = "ID of the reagent record in the Instrument Service.", example = "651234abcd1234abcd5678ef")
    private String reagentId;
    
    @Schema(description = "Auto-generated unique reagent code from Instrument Service.", example = "REA-0042")
    private String reagentCode;
    
    @Schema(description = "Reagent name at the time of receipt.", example = "Blood Glucose Reagent")
    private String name;
    
    @Schema(description = "Catalog number used for ordering.", example = "CAT-12345")
    private String catalogNumber;
    
    @Schema(description = "Manufacturer name.", example = "Roche")
    private String manufacturer;
    
    @Schema(description = "Lot number of the received batch.", example = "LOT-2025-01A")
    private String lotNumber;
    
    @Schema(description = "Expiration date of the received batch (YYYY-MM-DD).", example = "2025-12-31")
    private LocalDate expirationDate;

    // --- Supply/Vendor Details ---
    @Schema(description = "Purchase Order (PO) number.", example = "PO-2025-5001")
    private PurchaseOrderOuputDTO purchaseOrderNumber;

    
    @Schema(description = "Code of the vendor who supplied the reagent.", example = "VE-0001")
    private String vendorCode;
    
    @Schema(description = "Name of the vendor who supplied the reagent.", example = "Fisher Scientific")
    private String vendorName;

    @Schema(description = "Contact info for the vendor (phone or email).", example = "9994561234")
    private String contact;
    
    @Schema(description = "Quantity of reagent units received.", example = "10")
    private Double quantityReceived;
    
    @Schema(description = "The unit of measure.", example = "mL")
    private UnitOutputDTO unitOfMeasure; 

    // --- Receipt/Audit Details ---
    @Schema(description = "Date and time the receipt was logged.")
    private Date receiptDate;
    
    @Schema(description = "ID of the user who received and logged the shipment.")
    private String receivedByUserId; //UserOutputDTO

    @Schema(description = "Initial physical storage location.", example = "Refrigerator A")
    private String initialStorageLocation;
    
    @Schema(description = "Current status of the history entry (Ready, Partial Shipment, Returned).", example = "Received")
    private String status; 

    @Schema(description = "ID of the vendor record in the Instrument Service.", example = "771234abcd1234abcd5678ef")
    private String vendorId;

    @Schema(description = "ID of catalog", example = "771234abcd1234abcd5678ef")
    private String catalogNumberId;

    @Schema(description = "ID of lot", example = "771234abcd1234abcd5678ef")
    private String lotNumberId;

    @Schema(description = "ID of manufacturer", example = "771234abcd1234abcd5678ef")
    private String manufacturerId;

     @Schema(description = "ID of unit", example = "771234abcd1234abcd5678ef")
    private String unitOfMeasureId;

     @Schema(description = "ID of PO", example = "771234abcd1234abcd5678ef")
    private String purchaseOrderNumberId;

    @Schema(description = "User who created the instrument", example = "admin")
    private String createdBy;//UserOutputDTO
}
