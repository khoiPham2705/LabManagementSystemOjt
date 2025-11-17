package com.labmanagement.instrument.dto;

import lombok.Data;

@Data
public class BloodAnalysisInputDTO {
    private String orderId;
    private String testType;
    private String value;
    private String instrumentId;
    private String quantityUsed;
    private String unitOfMeasureId;
}
