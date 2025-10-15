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

    @NotBlank
    @Schema(description = "Reagent name", example = "Blood Glucose Reagent")
    private String name;

    @NotBlank
    @Schema(description = "Short description of the reagent", example = "Used for glucose testing")
    private String description;

    @NotBlank
    @Schema(description = "Catalog number provided by manufacturer", example = "CAT-12345")
    private String catalogNumber;

    @NotBlank
    @Schema(description = "Manufacturer's name", example = "Roche")
    private String manufacturer;

   @Pattern(regexp = "^[A-Za-z0-9-_]+$", message = "Lot number is invalid (only accept letters, numbers, - and _)")
   @NotBlank
    @Schema(description = "Batch/lot number of reagent", example = "LOT-2025-01A")
    private String lotNumber;

    @NotNull
    @FutureOrPresent
    @Schema(description = "Expiration date (YYYY-MM-DD)", example = "2025-12-31")
    private LocalDate expirationDate;
}
