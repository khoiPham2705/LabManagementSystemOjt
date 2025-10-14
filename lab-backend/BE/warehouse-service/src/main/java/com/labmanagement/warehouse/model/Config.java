package com.labmanagement.warehouse.model;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import jakarta.validation.constraints.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;


import java.util.Date;
@Document(collection = "configs")
@Schema(description = "Configuration settings for instruments")
public class Config {

    @Id
    @Schema(description = "Unique identifier of the configuration", example = "651234abcd1234abcd5678ef")
    private String id;
     
  @Field("configCode")
    @Schema(hidden = true)
    private String configCode;

    @NotBlank(message = "Config name is required")
    @Schema(description = "Name of the configuration", example = "Default Config")
    private String name;

    @NotBlank(message = "Description is required")
    @Schema(description = "Short description of the configuration", example = "Minimum reagent volume for operation")
    private String description;

    @NotBlank(message = "Config value is required")
    @Schema(description = "The actual value of the configuration setting (e.g., '15 minutes', '5 times', 'on', 'off').", example = "15 minutes")
    private String value;

    @CreatedDate
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "Timestamp when the configuration was created", example = "2025-10-09 14:57:00")
    private Date createdAt;

    @LastModifiedDate
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "Timestamp when the configuration was last updated", example = "2025-10-09 15:30:00")
    private Date updatedAt;

    @Field("isDeleted")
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
