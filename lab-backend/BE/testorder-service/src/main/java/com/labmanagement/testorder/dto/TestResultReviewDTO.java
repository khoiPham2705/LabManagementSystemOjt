package com.labmanagement.testorder.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.util.List;

// DTO tổng hợp cho quá trình Review
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TestResultReviewDTO {
    
    @NotBlank(message = "Review status is required")
    private String reviewStatus; 
    

    private List<TestResultAdjustmentDTO> adjustments; 
}