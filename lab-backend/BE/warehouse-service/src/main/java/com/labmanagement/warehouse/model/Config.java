package com.labmanagement.warehouse.model;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import io.swagger.v3.oas.annotations.media.Schema;


import java.util.Date;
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

    @Schema(hidden = true)
    private boolean isDeleted = false; 
    // -----------------------------
    // Constructors
    // -----------------------------
    public Config() {}

    public Config(String name, String description, String value) {
        this.name = name;
        this.description = description;
        this.value = value;
    }

    // -----------------------------
    // Getters and Setters
    // -----------------------------
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getConfigCode() { return configCode; }
    public void setConfigCode(String configCode) { this.configCode = configCode; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getValue() { return value; }
    public void setValue(String value) { this.value = value; }
    
    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    public Date getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Date updatedAt) { this.updatedAt = updatedAt; }

    public boolean isDeleted() { return isDeleted; }
    public void setDeleted(boolean deleted) { isDeleted = deleted; }
}
