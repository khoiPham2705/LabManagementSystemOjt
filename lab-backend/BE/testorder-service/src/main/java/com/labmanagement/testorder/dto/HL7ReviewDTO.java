package com.labmanagement.testorder.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * DTO này được sử dụng khi review hoặc hiệu đính một TestOrder,
 * yêu cầu người dùng gửi một payload HL7 mới.
 */
@Data
public class HL7ReviewDTO {
    
    @NotBlank(message = "rawPayload is required for review.")
    private String rawPayload;
}