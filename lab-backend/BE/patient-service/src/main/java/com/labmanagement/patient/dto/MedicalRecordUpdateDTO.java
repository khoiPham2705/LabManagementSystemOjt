package com.labmanagement.patient.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.PastOrPresent;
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
@Schema(description = "Medical Record object for update requests")
public class MedicalRecordUpdateDTO {

    @PastOrPresent
    @Schema(description = "Date of the patient's visit (optional, YYYY-MM-DD)", example = "2025-10-13")
    private LocalDate visitDate;

    @Schema(description = "List of linked test result IDs (optional)", example = "[\"\"]")
    private List<String> testResultIds;

    @Schema(description = "Doctor’s diagnosis for this visit (optional)", example = "Hypertension")
    private String diagnosis;

    @Schema(description = "Clinical notes or additional comments (optional)", example = "Updated follow-up instructions after 2 weeks.")
    private String clinicalNotes;
}
