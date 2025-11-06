package com.labmanagement.testorder.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "DTO for creating/updating a test catalogue entry")
public class TestCatalogueDTO {

    

    @NotBlank(message = "Full Name is required")
    private String fullName;

    private String abbreviation;
    
    private String description;
    
    @NotBlank(message = "Unit of Measure is required")
    private String unitOfMeasure;
    
    private boolean active = true;
}
