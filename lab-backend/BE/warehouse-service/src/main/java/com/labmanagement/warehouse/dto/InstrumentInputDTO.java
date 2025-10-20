package com.labmanagement.warehouse.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Input data required to create or update an instrument")
public class InstrumentInputDTO {

    @Schema(description = "Name of the instrument", example = "Blood Analyzer Model X", required = true)
    private String name;

    @Schema(
        description = "Operational status of the instrument",
        example = "Ready",
        allowableValues = {"Ready", "Maintenance", "Inactive"}
    )
    private String status;

    @Schema(
        description = "List of reagent IDs associated with this instrument",
        example = "[\"651234abcd1234abcd5678ef\", \"651234abcd1234abcd5678f0\"]"
    )
    private List<String> reagentIds;

    @Schema(description = "List of configuration IDs linked to this instrument", example = "[\"660123abcd1234abcd5678ef\"]")
    private List<String> configurations;

    @Schema(description = "User who created or modified this instrument", example = "admin")
    private String createdBy;
}
