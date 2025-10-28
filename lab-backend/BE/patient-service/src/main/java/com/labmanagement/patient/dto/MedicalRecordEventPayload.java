package com.labmanagement.patient.dto; 

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import io.swagger.v3.oas.annotations.media.Schema;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "DTO for internal Kafka messages used to update MR results list.")
public class MedicalRecordEventPayload {

    private String medicalRecordCode;

    private String newResultId;
}
