package com.example.iam.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class ResendOtpRequest {
    
    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;
    
    @NotBlank(message = "OTP type is required")
    @Pattern(regexp = "^(REGISTER|FORGOT_PASSWORD)$", message = "OTP type must be REGISTER or FORGOT_PASSWORD")
    private String otpType;
}
