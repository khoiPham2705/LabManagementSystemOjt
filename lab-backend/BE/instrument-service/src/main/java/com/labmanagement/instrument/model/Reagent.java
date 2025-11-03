package com.labmanagement.instrument.model;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Builder; 
import lombok.AllArgsConstructor; 
import lombok.NoArgsConstructor;
import lombok.Data;

import java.time.LocalDate; 
import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "reagents")
public class Reagent {

    @Id
    private String id;
    
    private String reagentCode;

    private String name;

    private String description;

    private String catalogNumberId;

    private String manufacturerId;

    private String lotNumberId;

    private String vendorId;


    private LocalDate expirationDate;

    @CreatedDate
    private Date createdAt;

    @LastModifiedDate
    private Date updatedAt;

    private String createdBy;

    private String updatedBy;

    @Builder.Default
   private boolean isDeleted = false;


 
}
