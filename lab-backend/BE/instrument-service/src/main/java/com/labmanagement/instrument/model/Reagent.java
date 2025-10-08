package com.labmanagement.instrument.model;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import jakarta.validation.constraints.*;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

@Document(collection = "reagents")
public class Reagent {

    @Id
    private String id;

    @NotBlank(message = "Name is required")
    private String name;

    @NotBlank(message = "Description is required")
    private String description;

    @NotBlank(message = "Catalog number is required")
    private String catalogNumber;

    @NotBlank(message = "Manufacturer is required")
    private String manufacturer;

    @Pattern(regexp = "^[A-Za-z0-9-_]+$", message = "Lot number is invalid (only accept letters, numbers, - and _)")
    @NotBlank(message = "Lot number is required")
    private String lotNumber;

    @NotNull(message = "Expiration date is required")
    @FutureOrPresent(message = "Expiration date must be in the current or future")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date expirationDate;

    @CreatedDate
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    @LastModifiedDate
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;

    // Constructors
    public Reagent() {}

    public Reagent(String name, String description, String catalogNumber,
                   String manufacturer, String lotNumber, Date expirationDate) {
        this.name = name;
        this.description = description;
        this.catalogNumber = catalogNumber;
        this.manufacturer = manufacturer;
        this.lotNumber = lotNumber;
        this.expirationDate = expirationDate;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCatalogNumber() { return catalogNumber; }
    public void setCatalogNumber(String catalogNumber) { this.catalogNumber = catalogNumber; }

    public String getManufacturer() { return manufacturer; }
    public void setManufacturer(String manufacturer) { this.manufacturer = manufacturer; }

    public String getLotNumber() { return lotNumber; }
    public void setLotNumber(String lotNumber) { this.lotNumber = lotNumber; }

    public Date getExpirationDate() { return expirationDate; }
    public void setExpirationDate(Date expirationDate) { this.expirationDate = expirationDate; }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    public Date getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Date updatedAt) { this.updatedAt = updatedAt; }

    // Custom validation method for expiration date (if you want extra logic)
    @AssertTrue(message = "Expiration date must be in the current or future")
    private boolean isExpirationDateValid() {
        if (expirationDate == null) return false;
        LocalDate today = LocalDate.now(ZoneId.systemDefault());
        LocalDate exp = expirationDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        return !exp.isBefore(today);
    }
}
