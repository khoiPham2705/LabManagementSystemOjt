package com.labmanagement.instrument.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "Input data for creating a blood analysis record")
public class BloodAnalysisInputDTO {
    
    @Schema(description = "Test order ID", example = "651234abcd1234abcd5678ef")
    private String orderId;
    
    @Schema(description = "Type of test being performed", example = "GLUCOSE")
    private String testType;
    
    @Schema(description = "Test result value", example = "95.5")
    private String value;
    
    @Schema(description = "Instrument ID used for the test", example = "651234abcd1234abcd5678ef")
    private String instrumentId;
    
    @Schema(description = "Specific reagent ID to use from the instrument (optional - if not provided, all instrument reagents will be used)", 
            example = "651234abcd1234abcd5678ef")
    private String reagentId;
    
    @Schema(description = "Quantity of reagent used", example = "2.5")
    private String quantityUsed;
    
    @Schema(description = "Unit of measure ID", example = "651234abcd1234abcd5678ef")
    private String unitOfMeasureId;
}
