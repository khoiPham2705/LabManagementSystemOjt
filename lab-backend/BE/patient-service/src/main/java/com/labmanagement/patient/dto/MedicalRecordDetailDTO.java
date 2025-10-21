package com.labmanagement.patient.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.time.LocalDate;
import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Detailed medical record view (excluding test results)")
public class MedicalRecordDetailDTO {
    private String recordId;
    private LocalDate visitDate;
    private String diagnosis;
    private String clinicalNotes;

    private PatientSummaryDTO patient;

    private Date createdAt;
    private String createdBy;
    private Date updatedAt;
    private String updatedBy;
}
