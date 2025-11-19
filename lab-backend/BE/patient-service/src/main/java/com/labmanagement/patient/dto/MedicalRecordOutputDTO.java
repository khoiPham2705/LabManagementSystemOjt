package com.labmanagement.patient.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Medical Record Data Transfer Object used for responses")
public class MedicalRecordOutputDTO {

    private String medicalRecordId;

    @Schema(description = "Unique identifier of the medical record", example = "MR0003")
    private String medicalRecordCode;

    @Schema(description = "Patient Code this record belongs to", example = "PAT0001")
    private String patientCode;

    @Schema(description = "Patient's name'", example = "Nguyen Van A")
    private String fullName;

    @Schema(description = "Date of the patient’s visit (YYYY-MM-DD)", example = "2025-10-10")
    private LocalDate visitDate;

    @Schema(description = "List of linked test result IDs", example = "[\"6701a9f2b45d1234abcd5678\"]")
    private List<String> testResultIds;

    @Schema(description = "Doctor’s diagnosis for this visit", example = "Hypertension")
    private String diagnosis;

    @Schema(description = "Clinical notes or additional comments", example = "Patient reported dizziness and fatigue.")
    private String clinicalNotes;

    @Schema(description = "User who last updated this record", example = "anonymous")
    private String updatedBy;

    @Schema(description = "Whether the record has been soft deleted", example = "false")
    private boolean deleted;

    @Schema(description = "Timestamp when the record was created", example = "2025-09-30T08:45:37")
    private LocalDateTime createdAt;

    @Schema(description = "Timestamp when the record was last updated", example = "2025-10-07T06:20:06")
    private LocalDateTime updatedAt;
}
