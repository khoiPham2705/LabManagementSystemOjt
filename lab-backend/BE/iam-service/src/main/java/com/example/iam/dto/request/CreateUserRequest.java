package com.example.iam.dto.request;

import lombok.Data;

/**
 * Request DTO for creating user
 * All fields are strings to allow comprehensive validation
 * and return all errors at once
 */
@Data
public class CreateUserRequest {
    private String fullName;
    private String email;
    private String password;
    private String identifyNumber;
    private String phoneNumber;
    private String gender;  // String instead of enum
    private String dateOfBirth;  // String instead of LocalDate
    private String address;
    private String role;
}