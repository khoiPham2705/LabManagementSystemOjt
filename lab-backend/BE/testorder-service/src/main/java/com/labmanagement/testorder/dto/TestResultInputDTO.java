package com.labmanagement.testorder.dto;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Test Result input object used for creation and update requests")
public class TestResultInputDTO {

    @NotBlank(message = "Order code is required")
    private String orderCode;

    @NotBlank(message = "Test type is required")
    private String testType;
    
    @NotBlank(message = "Result value is required")
    private String value;
    
   
    private String referenceRange;
    private String interpretation;
    private String unitOfMeasure;
    private String instrumentId;
    private String instrumentUsed;
    
    @Schema(description = "List of reagents consumed for this result")
    @Valid 
    private List<ReagentUsageDTO> reagentsUsed;
    
 
    @NotBlank(message = "Raw payload data is required")
    private String rawPayload;
}
