package com.labmanagement.testorder.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Represents the usage of a single reagent for a test")
public class ReagentUsageDTO {

    @NotBlank(message = "Reagent Id is required")
    @Schema(description = "Id thuốc thử", example = "Diluent")
    private String reagentId;

    private String reagentName;
    
    @NotBlank(message = "Reagent lot is required")
    @Schema(description = "Số LOT của thuốc thử", example = "LOT-456A")
    private String reagentLot;

    @NotNull(message = "Quantity used is required")
    @Positive(message = "Quantity used must be positive")
    @Schema(description = "Số lượng đã sử dụng", example = "1.5")
    private Double quantityUsed;

    @NotBlank(message = "Unit of measure is required")
    @Schema(description = "Đơn vị đo lường", example = "ml")
    private String unitOfMeasure;
}
