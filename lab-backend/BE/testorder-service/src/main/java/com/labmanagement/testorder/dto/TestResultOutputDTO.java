package com.labmanagement.testorder.dto;

import lombok.Data;
import lombok.Builder;
import java.util.Date;
import java.util.List;

@Data
@Builder
public class TestResultOutputDTO {
    private String id;
    private String resultCode; 
    private String orderCode; 
    
    private String testType; 
    private String value; 
    private String referenceRange;
    private String interpretation; 
    private String instrumentUsed;
    private String reagentBatch;
    private String reagentLot;
    
    private String createdBy;
    private Date createdAt;
}
