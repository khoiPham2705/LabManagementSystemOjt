// File: MedicalRecordDetailsDTO.java 
// (Bản sao của MedicalRecordOutputDTO, chỉ cần các trường cần thiết)
package com.labmanagement.testorder.dto; 

import lombok.Data;

@Data
public class MedicalRecordDetailsDTO {
    // Trường cần thiết để kiểm tra quyền sở hữu
    private String patientCode; 
    
    // Các trường khác có thể thêm nếu cần
    private String medicalRecordCode;
}