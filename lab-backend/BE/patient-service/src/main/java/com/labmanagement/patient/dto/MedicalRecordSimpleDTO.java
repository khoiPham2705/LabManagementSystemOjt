package com.labmanagement.patient.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MedicalRecordSimpleDTO {

    private String medicalRecordCode;
    private Date createdAt;


}
