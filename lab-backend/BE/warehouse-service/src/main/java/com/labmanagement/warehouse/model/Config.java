package com.labmanagement.warehouse.model;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.annotation.Transient;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Builder; 
import lombok.AllArgsConstructor; 
import lombok.NoArgsConstructor;
import lombok.Data;

import io.swagger.v3.oas.annotations.media.Schema;


import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "configs")
public class Config {

    @Id
    private String id;
     
    @Schema(hidden = true)
    private String configCode;

    private String name;

    private String description;

    private String value;

    @CreatedDate
    private Date createdAt;

    @LastModifiedDate
    private Date updatedAt;

    private String createdBy;

    private String updatedBy;


    @Builder.Default
    private boolean isDeleted = false; 
 
}
