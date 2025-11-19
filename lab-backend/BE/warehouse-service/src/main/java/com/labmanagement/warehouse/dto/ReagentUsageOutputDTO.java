package com.labmanagement.warehouse.dto;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.Date;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReagentUsageOutputDTO {
    private String id;
    private String resultId;
    private String resultCode;
private String orderCode;
private String testType;
private Date processedAt;

    private String reagentLot;   
    private String reagentName;      
    private Double quantityUsed; 
    private String unitOfMeasure;

 private Double remainQuantity;
private String createdBy;

}
