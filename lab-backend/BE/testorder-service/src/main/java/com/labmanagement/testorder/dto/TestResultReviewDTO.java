package com.labmanagement.testorder.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class TestResultReviewDTO {
    
    @NotBlank(message = "Review status is required")
    @Schema(example = "Reviewed")
    private String reviewStatus; 
    

    private List<TestResultAdjustmentDTO> adjustments; 
}