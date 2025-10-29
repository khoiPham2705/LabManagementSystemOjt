package com.labmanagement.testorder.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*; // Cần cho @Pattern, @Size
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "DTO for updating mutable Test Order fields (Snapshot correction and Order details)")
public class TestOrderUpdateDTO {



    @Schema(description = "Updated patient's full name", example = "Tran Thi B")
    private String patientName; 
    

    @PastOrPresent(message = "Date of birth cannot be in the future")
    @Schema(description = "Updated patient's date of birth (YYYY-MM-DD)", example = "1998-03-22")
    private Date dateOfBirth; 

    @Pattern(regexp = "^(Male|Female)$", message = "Gender must be Male or Female")
    @Schema(description = "Updated gender of the patient", example = "Female")
    private String gender;

    @Schema(description = "Updated code of the associated Medical Record", example = "MR-0030")
    private String medicalRecordCode;

    
    @Schema(description = "List of new test types requested")
    private List<String> testTypes;
    
   
    @Schema(description = "Updated status of the test order", example = "Completed")
    @Pattern(regexp = "^(Pending|Completed|Cancelled)$", message = "Status must be Pending, Completed or Cancelled")
    private String status;
    
    
    @Schema(description = "Comment to be added to the order", example = "Review needed.")
    private String commentToAdd;
}