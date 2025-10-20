package com.labmanagement.instrument.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Reagent input object used for creation and update requests")
public class ReagentInputDTO {

    @NotBlank(message = "Reagent name is required")
    @Schema(description = "Reagent name", example = "Blood Glucose Reagent")
    private String name;

    @NotBlank(message = "Description is required")
    @Schema(description = "Short description of the reagent", example = "Used for glucose testing")
    private String description;

    @NotBlank(message = "Catalog number is required")
    @Pattern(regexp = "^[A-Za-z0-9-_]+$", message = "Catalog number format is invalid.  Only letters, numbers, hyphens (-), and underscores (_) are allowed.")
    @Schema(description = "Catalog number provided by manufacturer", example = "CAT-0001")
    private String catalogNumber;

    @NotBlank(message = "Manufacturer is required")
    @Schema(description = "Manufacturer's name", example = "Roche")
    private String manufacturer;

    @NotBlank(message = "Lot number is required")
    @Pattern(regexp = "^[A-Za-z0-9-_]+$", message = "Lot number format is invalid. Only letters, numbers, hyphens (-), and underscores (_) are allowed.")
    @Schema(description = "Batch/lot number of reagent", example = "LOT-2025-01A")
    private String lotNumber;

    @NotNull(message = "Expiration date is required")
    @FutureOrPresent(message = "Expiration date must be today or in the future")
    @Schema(description = "Expiration date (YYYY-MM-DD)", example = "2025-12-31")
    private LocalDate expirationDate;
}
