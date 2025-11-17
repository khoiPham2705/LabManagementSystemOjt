package com.labmanagement.instrument.model;
import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.annotation.Id;

import com.labmanagement.instrument.dto.ReagentResponseDTO;

import java.util.Date;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "bloodAnalysis")
public class BloodAnalysis {
    @Id
    private String id;
    private String orderId;
    private String orderCode;
    private String testType;
    private String instrumentId;
    private String instrumentUsed;
    private String value; 
    private Double quantityUsed;
    private String unit;
    private String unitOfMeasureId;
    private java.util.List<com.labmanagement.instrument.dto.ReagentResponseDTO> reagentsUsed;

        @CreatedDate
    private Date createdAt;

    @LastModifiedDate
    private Date updatedAt;

    private String createdBy;
    private String updatedBy;

    @Builder.Default
    private boolean isDeleted = false;

}
