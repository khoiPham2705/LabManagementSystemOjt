package com.labmanagement.testorder.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Test Order input object used for creation and update requests")
public class TestOrderInputDTO {


    @NotBlank(message = "Patient code is required")
    @Pattern(regexp = "^PAT-\\d{4}$", message = "Invalid patient code format. Expected PAT-XXXX")
    @Schema(description = "Patient Code this order belongs to", example = "PAT-0001")
    private String patientCode;
    
    @Schema(description = "Code of the associated Medical Record (optional)", example = "MR-0025")
    private String medicalRecordCode;

    @NotNull(message = "List of test types is required")
    @Size(min = 1, message = "At least one test type must be specified")
    @Schema(description = "List of test types requested", example = "[\"Blood Count\", \"Urine Analysis\"]")
    private List<String> testTypes;

    
    @Schema(description = "Current status of the test order", example = "Pending", defaultValue = "Pending")
    private String status;
    

    @Schema(description = "List of comments related to the test order", example = "[\"Urgent sample.\", \"Patient fasting.\"]")
    private List<String> comment; 
    
    @Schema(description = "Date the test was run/processed", example = "2025-10-17T10:30:00.000+00:00")
    private Date runAt; 
    
    @Schema(description = "User who ran the test", example = "labtech_01")
    private String runBy;
}