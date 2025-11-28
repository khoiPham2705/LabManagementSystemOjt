package com.labmanagement.testorder.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@Schema(description = "DTO for creating or updating a flagging rule")
public class FlaggingRuleDTO {

    @NotBlank(message = "Test Type is required")
    @Schema(description = "The specific Test Type code this rule applies to", example = "string")
    private String testType;

    private String gender;

    @NotNull(message = "Low threshold is required")
    @Schema(description = "Lower boundary of the normal range", example = "4.0")
    private Double lowThreshold;

    @NotNull(message = "High threshold is required")
    @Schema(description = "Upper boundary of the normal range", example = "10.0")
    private Double highThreshold;

    @Schema(description = "Flag for results below the low threshold", example = "L")
    private String lowFlag = "L";

    @Schema(description = "Flag for results above the high threshold", example = "H")
    private String highFlag = "H";
    
    @Schema(description = "Flag for normal results (optional)", example = "N")
    private String normalFlag = "N";

    @Schema(description = "Rule is currently active", example = "true")
    private boolean active = true;
}