package com.example.iam.dto.request;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "Request DTO for updating an existing role")
public class UpdateRoleRequest {
    
    @NotBlank(message = "Role name is required")
    @Size(min = 3, max = 100, message = "Role name must be between 3 and 100 characters")
    @Schema(description = "Name of the role", example = "Lab Supervisor", requiredMode = Schema.RequiredMode.REQUIRED)
    private String roleName;
    
    @NotBlank(message = "Role code is required")
    @Size(min = 3, max = 50, message = "Role code must be between 3 and 50 characters")
    @Pattern(regexp = "^[A-Z_]+$", message = "Role code must contain only uppercase letters and underscores")
    @Schema(description = "Unique code for the role (uppercase letters and underscores only)", example = "ROLE_LAB_SUPERVISOR", requiredMode = Schema.RequiredMode.REQUIRED)
    private String roleCode;
    
    @NotBlank(message = "Description is required")
    @Size(max = 500, message = "Description cannot exceed 500 characters")
    @Schema(description = "Description of the role's responsibilities", example = "Supervises lab technicians and manages daily lab operations", requiredMode = Schema.RequiredMode.REQUIRED)
    private String description;
    
    @NotNull(message = "Privilege IDs are required")
    @Size(min = 1, message = "At least one privilege is required")
    @Schema(description = "List of privilege IDs assigned to this role (minimum 1 privilege required, cannot be empty)", 
            example = "[\"507f1f77bcf86cd799439011\", \"507f1f77bcf86cd799439012\"]", 
            requiredMode = Schema.RequiredMode.REQUIRED)
    private List<String> privilegeIds;
}
