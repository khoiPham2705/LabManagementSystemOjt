package com.labmanagement.testorder.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.util.Date;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import io.swagger.v3.oas.annotations.media.Schema;

@Data
@Builder
@NoArgsConstructor 
@AllArgsConstructor
public class TestResultOutputDTO {
    private String id;
    private String resultCode; 
    private String orderCode; 
    
    private String testType; 
    private String value; 
    private String referenceRange;
    private String flag; 
    private String instrumentUsed;
    
    @Schema(description = "List of reagents consumed for this result")
    private List<ReagentUsageDTO> reagentsUsed;
    
    private String createdBy;
    private Date createdAt;
}
