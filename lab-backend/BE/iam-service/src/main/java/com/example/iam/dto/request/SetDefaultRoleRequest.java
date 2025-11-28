package com.example.iam.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "Request to set a role as the default role")
public class SetDefaultRoleRequest {
    
    @NotNull(message = "isDefault is required")
    @Schema(description = "Whether this role should be set as default", example = "true", requiredMode = Schema.RequiredMode.REQUIRED)
    private Boolean isDefault;
}
