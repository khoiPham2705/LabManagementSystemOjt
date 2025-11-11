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

public class ReagentSupplyHistory {

    @Id
    private String id; // Unique ID for this history record

    // --- Core Reagent Data Snapshot (Fetched from Instrument Service) ---
    private String reagentId;
    private String name;
    private String catalogNumberId;
    private String catalogNumber;
    private String manufacturerId;
    private String manufacturer;
    private String lotNumberId;
    private String lotNumber;
    private LocalDate expirationDate;
    private String reagentCode; 

    // --- Supply/Vendor Details ---
    private String purchaseOrderNumberId;
    private String vendorId; 
    private String vendorCode; 
    private String vendorName; 
    private String contact; 
    private Double quantityReceived;
    private String unit;
    private String unitOfMeasureId; 

    // --- Receipt/Audit Details ---
    @CreatedDate
    @Builder.Default
    private Date receiptDate = new Date(); 
    private String receivedByUserId; 
    private String initialStorageLocation;
    private String status; 
    private String createdBy;
}
