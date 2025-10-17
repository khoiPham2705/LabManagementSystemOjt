package com.labmanagement.patient.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Medical Record input object used for creation and update requests")
public class MedicalRecordInputDTO {

    @NotBlank
    @Schema(description = "Patient Code this record belongs to", example = "PAT-0001")
    private String patientCode;

    @PastOrPresent
    @Schema(description = "Date of the patient’s visit (YYYY-MM-DD)", example = "2025-10-10")
    private LocalDate visitDate;

    @Schema(description = "List of linked test result IDs (can be empty)", example = "[\"\"]")
    private List<String> testResultIds;

    @NotBlank
    @Schema(description = "Doctor’s diagnosis for this visit", example = "Hypertension")
    private String diagnosis;

    @Schema(description = "Clinical notes or additional comments", example = "Patient reported dizziness and fatigue.")
    private String clinicalNotes;
}
