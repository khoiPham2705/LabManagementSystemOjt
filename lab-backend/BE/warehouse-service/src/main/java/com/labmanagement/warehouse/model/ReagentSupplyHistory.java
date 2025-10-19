package com.labmanagement.warehouse.model;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "reagentSupplyHistory")
// This entity holds the immutable record of a reagent shipment receipt,
// combining details from the vendor supply process with a snapshot of the reagent's master data.
public class ReagentSupplyHistory {

    @Id
    private String id; // Unique ID for this history record

    // --- Core Reagent Data Snapshot (Fetched from Instrument Service) ---
    private String ReagentId;
    private String name;
    private String catalogNumber;
    private String manufacturer;
    private String lotNumber;
    private LocalDate expirationDate;
    private String reagentCode; 

    // --- Supply/Vendor Details ---
    private String purchaseOrderNumber;
    private String vendorName;
    private String vendorId; // Optional: if your system tracks vendor IDs
    private Double quantityReceived;
    private String unitOfMeasure; // e.g., "Box", "mL", "Kit"

    // --- Receipt/Audit Details ---
    @CreatedDate
    @Builder.Default
    private Date receiptDate = new Date(); 
    private String receivedByUserId; 
    private String initialStorageLocation;
    private String status; 
}
