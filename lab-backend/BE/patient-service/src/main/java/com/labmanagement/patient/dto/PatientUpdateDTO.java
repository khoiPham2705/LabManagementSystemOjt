package com.labmanagement.patient.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "Patient update request - Use this DTO to update one or more fields. Fields left null will not be updated.")
public class PatientUpdateDTO {

   
    
    @NotBlank(message = "Full name cannot be blank")
    @Schema(description = "Patient's updated full name", example = "Tran Van C")
    private String fullName;

    @PastOrPresent(message = "Date of birth must be in the past or today")
    @Schema(description = "Updated date of birth (YYYY-MM-DD)", example = "1990-04-20")
    private LocalDate dateOfBirth;

    @NotBlank(message = "Gender is required")
    @Schema(description = "Updated gender of the patient", allowableValues = {"Male", "Female"}, example = "Female")
    private String gender;

    @Email(message = "Invalid email format")
    @Schema(description = "Updated email address of the patient", example = "tranvan_c@newcorp.com")
    private String email;

    @Pattern(regexp = "^[0-9]{9,15}$", message = "Phone number must contain 9–15 digits")
    @Schema(description = "Updated phone number (9-15 digits)", example = "0987123456")
    private String phone;

    @Schema(description = "Updated residential address of the patient", example = "456 Le Lai Street, Tan Binh District, HCMC")
    private String address;
    
   
    @PastOrPresent
    @Schema(description = "Date of last test (YYYY-MM-DD)", example = "2025-01-10")
    private LocalDate lastTestDate;

}