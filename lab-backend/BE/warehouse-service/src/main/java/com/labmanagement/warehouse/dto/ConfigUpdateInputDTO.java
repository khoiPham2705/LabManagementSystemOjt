package com.labmanagement.warehouse.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "Input data for creating or updating a Config")
public class ConfigUpdateInputDTO {

    @Schema(example = "Default Config")
    private String name;

    @Schema(example = "Minimum reagent volume for operation")
    private String description;

    @Schema(description = "The actual value of the configuration setting.", example = "15 minutes")
    private String value;
}
