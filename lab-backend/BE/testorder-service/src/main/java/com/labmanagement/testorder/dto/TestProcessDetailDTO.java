package com.labmanagement.testorder.dto;

import lombok.Builder;
import lombok.Data;
import java.util.Date;

@Data
@Builder
public class TestProcessDetailDTO {
    
 
    private String testType;      
    private String status;         
    private String orderCode;      
    
   
    private Date createdAt;        
    private String createdBy;     
    

    private String resultId;      
    private String value;          
    private String unitOfMeasure;  
    private String referenceRange; 
    private String flag;           
    private String instrumentName; 
    private Date runAt;            
    private String runBy;          
}