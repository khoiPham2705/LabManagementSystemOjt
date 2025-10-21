package com.labmanagement.testorder.dto;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import java.util.Date;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class PatientSummaryDTO {
    
    private String patientCode;
    private String fullName;
    private Date dateOfBirth;
    private String gender;
    
    private String phone;
    private String email;

}
