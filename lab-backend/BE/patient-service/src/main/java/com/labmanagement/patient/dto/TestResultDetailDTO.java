package com.labmanagement.patient.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.util.Date;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "DTO (Contract) representing a single test result line item fetched from TestOrder-Service.")
public class TestResultDetailDTO {


    
    @Schema(description = "Unique ID of the result line item", example = "RES-0001")
    private String resultCode;

    @Schema(description = "Name of the test performed", example = "Complete Blood Count")
    private String testType; 

    @Schema(description = "The measured value of the test", example = "14.5")
    private String value; 

    @Schema(description = "The normal reference range for this test", example = "13.5-17.5")
    private String referenceRange; 

    @Schema(description = "Automated or manual flag (N=Normal, H=High, L=Low)", example = "N")
    private String interpretation; 

    @Schema(description = "Instrument used for the test", example = "Sysmex XN-1000")
    private String instrumentUsed;

    @Schema(description = "List of reagents consumed for this result")
    private List<ReagentUsageDTO> reagentsUsed;

    @Schema(description = "Timestamp when the result was created")
    private Date createdAt;
}