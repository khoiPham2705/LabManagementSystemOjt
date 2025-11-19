package com.labmanagement.warehouse.dto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.Date;
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Output data representing a configuration in the system")
public class ConfigOutputDTO {

    @Schema(description = "Unique identifier of the configuration", example = "651234abcd1234abcd5678ef")
    private String id;
    
    @Schema(description = "Unique auto-generated code for the configuration", example = "CON-0001")
    private String configCode;

    @Schema(description = "Name of the configuration", example = "Default Config")
    private String name;

    @Schema(description = "Description of the configuration", example = "Minimum reagent volume for operation")
    private String description;

    @Schema(description = "The actual value of the configuration setting.", example = "15 minutes")
    private String value;

    @Schema(description = "Timestamp when the configuration was created", example = "2025-10-09T14:57:00Z")
    private Date createdAt;

    @Schema(description = "Timestamp when the configuration was last updated", example = "2025-10-09T15:30:00Z")
    private Date updatedAt;

    @Schema(description = "User who created configuration", example = "admin")
    private String createdBy;//UserOutputDTO

    @Schema(description = "User who updated configuration", example = "manager")
    private String updatedBy;
}
