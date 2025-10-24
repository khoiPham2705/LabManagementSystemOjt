package com.labmanagement.testorder.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class TestResultAdjustmentDTO {
    
    @NotBlank(message = "Result ID is required for adjustment")
    private String resultId; 
    
    private String newValue; // Giá trị kết quả mới
    private String newInterpretation; // Nhận định mới
}