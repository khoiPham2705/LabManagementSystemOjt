package com.labmanagement.patient.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.time.LocalDate;
import java.time.ZoneId;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Basic patient information summary")
public class PatientSummaryDTO {
    private String id;
    private String fullName;
    private LocalDate dateOfBirth;
    private String contactInfo; 

    public static PatientSummaryDTO from(com.labmanagement.patient.model.Patient p) {
        return PatientSummaryDTO.builder()
                .id(p.getId())
                .fullName(p.getFullName())
                .dateOfBirth(p.getDateOfBirth() == null ? null :
                    p.getDateOfBirth().toInstant().atZone(ZoneId.systemDefault()).toLocalDate())
                .contactInfo(p.getPhone()) 
                .build();
    }
}
