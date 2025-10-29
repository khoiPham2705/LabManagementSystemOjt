package com.labmanagement.instrument.model;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Data;

import java.util.Date;

/**
 * Represents a Vendor entity in the Instrument Service, providing a master list
 * of suppliers for reagents.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "vendors")
public class Vendor {

    @Id
    private String id;

    private String vendorCode; // Unique business key for external reference
    
    private String vendorName;

    private String contact; // General contact information (phone, email, etc.)

    @CreatedDate
    private Date createdAt;

    @LastModifiedDate
    private Date updatedAt;


    @Builder.Default
    private boolean isDeleted = false;
}
