package com.example.iam.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * Request DTO for updating user
 * All fields are strings to allow comprehensive validation
 * and return all errors at once
 */
@Data
@Schema(description = "Request body for updating user information")
public class UpdateUserRequest {
    
    @Schema(
        description = "Full name of the user (letters and spaces only)",
        example = "Nguyen Van A",
        required = true
    )
    private String fullName;
    
    @Schema(
        description = "Email address (must be unique)",
        example = "nguyenvana@example.com",
        required = true
    )
    private String email;
    
    @Schema(
        description = "Phone number (Vietnamese format: +84 or 0 followed by 9-10 digits)",
        example = "0987654321",
        required = true
    )
    private String phoneNumber;
    
    @Schema(
        description = "Gender (MALE or FEMALE)",
        example = "MALE",
        allowableValues = {"MALE", "FEMALE"},
        required = true
    )
    private String gender;
    
    @Schema(
        description = "Date of birth in YYYY-MM-DD format",
        example = "1990-05-15",
        required = true,
        pattern = "^\\d{4}-\\d{2}-\\d{2}$"
    )
    private String dateOfBirth;
    
    @Schema(
        description = "Address (maximum 200 characters)",
        example = "123 Duong ABC, Quan 1, TP HCM",
        required = true,
        maxLength = 200
    )
    private String address;
    
    @Schema(
        description = "Role ID (must be a valid role ID from the system)",
        example = "507f1f77bcf86cd799439011",
        required = true
    )
    private String roleId;
}
