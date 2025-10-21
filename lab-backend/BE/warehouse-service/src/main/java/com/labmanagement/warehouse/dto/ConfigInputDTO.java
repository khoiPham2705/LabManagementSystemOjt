package com.labmanagement.warehouse.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "Input data for creating or updating a Config")
public class ConfigInputDTO {

    @NotBlank(message = "Config name cannot be empty.")
    @Schema(example = "Default Config")
    private String name;

    @NotBlank(message = "Config description cannot be empty.")
    @Schema(example = "Minimum reagent volume for operation")
    private String description;

    @NotBlank(message = "Config value cannot be empty.")
    @Schema(description = "The actual value of the configuration setting.", example = "15 minutes")
    private String value;
}
