package com.labmanagement.patient.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "Patient update request")
public class PatientUpdateDTO {

    @NotBlank(message = "Full name cannot be blank")
    private String fullName;

    @PastOrPresent(message = "Date of birth must be in the past or today")
    private LocalDate dateOfBirth;

    @NotBlank(message = "Gender is required")
    private String gender;

    @Email(message = "Invalid email format")
    private String email;

    @Pattern(regexp = "^[0-9]{9,15}$", message = "Phone number must contain 9–15 digits")
    private String phone;

    private String address;
}
