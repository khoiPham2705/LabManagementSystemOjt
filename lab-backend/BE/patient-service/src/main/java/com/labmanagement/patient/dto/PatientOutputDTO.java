package com.labmanagement.patient.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@JsonPropertyOrder({
    "patientId",
    "patientCode",
    "fullName",
    "dateOfBirth",
    "gender",
    "email",
    "phone",
    "address",
    "lastTestDate",
    "createdAt",
    "updatedAt"
})

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Patient Data Transfer Object used for responses")
public class PatientOutputDTO {
    
    private String patientId;

    private String patientId;

    @Schema(description = "Unique identifier of the patient", example = "6523abcd1f23ef4567890abc")
    private String patientCode;

    @Schema(description = "Full name of the patient", example = "Nguyen Van A")
    private String fullName;

    @Schema(description = "Date of birth (YYYY-MM-DD)", example = "1995-07-12")
    private LocalDate dateOfBirth;

    @Schema(description = "Gender of the patient (Male or Female)", example = "Male")
    private String gender;

    @Schema(description = "Email address of the patient", example = "nguyenvana@gmail.com")
    private String email;

    @Schema(description = "Phone number of the patient", example = "0901234567")
    private String phone;

    @Schema(description = "Residential address of the patient", example = "123 Nguyen Trai, District 5, HCMC")
    private String address;

    @Schema(description = "Date of the last test (YYYY-MM-DD)", example = "2024-09-15")
    private LocalDate lastTestDate;

    @Schema(description = "Timestamp when the record was created", example = "2025-09-10T12:34:56")
    private LocalDateTime createdAt;

    @Schema(description = "Timestamp when the record was last updated", example = "2025-09-15T10:20:30")
    private LocalDateTime updatedAt;
}
