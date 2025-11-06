package com.labmanagement.testorder.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "DTO for ingesting raw HL7 data (SRS 3.5.2.1)")
public class RawResultInputDTO {


    @Schema(description = "The raw HL7 (v2) message string.", 
        example = "string")
private String rawPayload;
}