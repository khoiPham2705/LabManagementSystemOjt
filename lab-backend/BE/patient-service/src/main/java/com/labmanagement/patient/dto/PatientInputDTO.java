package com.labmanagement.patient.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Patient input object used for creation and update requests")
public class PatientInputDTO {

    @NotBlank
    @Schema(description = "Full name of the patient", example = "Nguyen Van A")
    private String fullName;

    @NotNull
    @PastOrPresent
    @Schema(description = "Date of birth (YYYY-MM-DD)", example = "1995-07-12")
    private LocalDate dateOfBirth;

    @NotBlank
    @Pattern(regexp = "^(Male|Female)$", message = "Gender must be Male or Female")
    @Schema(description = "Gender of the patient", example = "Male")
    private String gender;

    @Email
    @Schema(description = "Email address of the patient", example = "nguyenvana@gmail.com")
    private String email;

    @Pattern(regexp = "^[0-9]{10,15}$", message = "Phone number must be 10–15 digits")
    @Schema(description = "Phone number of the patient", example = "0901234567")
    private String phone;

    @NotBlank
    @Schema(description = "Residential address of the patient", example = "123 Nguyen Trai, District 5, HCMC")
    private String address;

    @PastOrPresent
    @Schema(description = "Date of last test (YYYY-MM-DD)", example = "2024-09-15")
    private LocalDate lastTestDate;
}
