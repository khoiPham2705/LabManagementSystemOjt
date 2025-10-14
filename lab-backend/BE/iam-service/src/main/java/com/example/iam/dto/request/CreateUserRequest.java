package com.example.iam.dto.request;

import com.example.iam.model.User.Gender;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

@Data
public class CreateUserRequest {
    
    @NotBlank(message = "Full name is required")
    @Size(min = 2, max = 100, message = "Full name must be between 2-100 characters")
    private String fullName;
    
    @NotBlank(message = "Email is required")
    @Email(message = "Email is invalid")
    private String email;
    
    @NotBlank(message = "Password is required")
    @Size(min = 8, max = 50, message = "Password must be between 8-50 characters")
    @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d)(?=.*[@$!%*#?&])[A-Za-z\\d@$!%*#?&]{6,}$", 
             message = "Password must contain at least 1 letter, 1 number and 1 special character")
    private String password;
    
    @NotBlank(message = "Identify number is required")
    @Pattern(regexp = "^\\d{9,12}$", message = "Identify number must be 9-12 digits")
    private String identifyNumber;
    
    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^(\\+84|0)\\d{9,10}$", message = "Phone number is invalid")
    private String phoneNumber;
    
    @NotNull(message = "Gender is required")
    private Gender gender;
    
    @NotNull(message = "Date of birth is required")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dateOfBirth;
    
    @NotBlank(message = "Address is required")
    @Size(max = 200, message = "Address must not exceed 200 characters")
    private String address;
    
    @NotBlank(message = "Role is required")
    private String role; // Role ID (MongoDB ObjectId string)
}