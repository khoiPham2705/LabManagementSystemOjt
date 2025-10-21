package com.example.iam.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * Request DTO for changing user password
 */
@Data
@Schema(description = "Change password request")
public class ChangePasswordRequest {
    
    @Schema(
        description = "The current password",
        example = "OldPassword123!",
        required = true
    )
    private String oldPassword;
    
    @Schema(
        description = "The new password (must be different from the old one)",
        example = "NewPassword123!",
        required = true
    )
    private String newPassword;
    
    @Schema(
        description = "Must match newPassword",
        example = "NewPassword123!",
        required = true
    )
    private String confirmPassword;
}
