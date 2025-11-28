package com.example.iam.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "Request to verify email using token from email link")
public class VerifyTokenRequest {
    
    @NotBlank(message = "Verification token is required")
    @Schema(description = "Verification token from email link", example = "550e8400-e29b-41d4-a716-446655440000", requiredMode = Schema.RequiredMode.REQUIRED)
    private String token;
}
