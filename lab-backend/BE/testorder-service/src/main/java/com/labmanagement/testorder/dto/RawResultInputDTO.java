package com.labmanagement.testorder.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "DTO for ingesting raw HL7 data (SRS 3.5.2.1)")
public class RawResultInputDTO {

    @NotBlank(message = "Order code is required")
    @Schema(description = "The Order Code (e.g., ORD-0001) this result belongs to.")
    private String orderCode;

    @NotBlank(message = "Raw payload is required")
    @Schema(description = "The raw HL7 (v2) message string.")
    private String rawPayload;
}