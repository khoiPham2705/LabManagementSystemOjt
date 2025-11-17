package com.labmanagement.warehouse.model;
import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "reagentUsageHistory")
public class ReagentUsageHistory {
    @Id
 private String id;   

 //Reagent info from test result
    private String reagentLot;   
    private String reagentName;      
    private Double quantityUsed; 
    private String unitOfMeasure;
 //Test result info
private String resultId;
private String resultCode;
private String orderCode;
private String testType;
private Date processedAt;
 //Remaining quantity

 private Double remainQuantity;
private String createdBy;

@CreatedDate
@Builder.Default
private Date createDate = new Date();

    @Builder.Default
    private boolean isDeleted = false;


}
