package com.labmanagement.instrument.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDate;
import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BloodAnalysisOutputDTO {
    private String id;
    private String orderId;
    private String orderCode;
    private String testType;
    private String instrumentUsed;
    private String value;
    private Double quantityUsed;
    private String unitOfMeasure;
    private String unitOfMeasureId;
    private String instrumentId;
    private java.util.List<com.labmanagement.instrument.dto.ReagentResponseDTO> reagentsUsed;
}
