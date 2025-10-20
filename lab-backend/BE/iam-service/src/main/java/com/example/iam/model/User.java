package com.example.iam.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Document(collection = "users")
@Data
public class User {
    
    @Id
    private String id;
    
    @NotBlank(message = "fullName is required")
    private String fullName;
    
    @NotBlank(message = "email is required")
    @Email(message = "email is invalid")
    @Indexed(unique = true)
    private String email;
    
    @NotBlank(message = "passwordHash is required")
    private String passwordHash;
    
    @NotBlank(message = "identifyNumber is required")
    @Pattern(regexp = "^\\d{9,12}$", message = "identifyNumber must be 9-12 digits")
    @Indexed(unique = true, sparse = true)
    private String identifyNumber;
    
    @NotBlank(message = "phoneNumber is required")
    @Pattern(regexp = "^(\\+84|0)\\d{9,10}$", message = "phoneNumber is invalid")
    @Indexed(unique = true, sparse = true)
    private String phoneNumber;
    
    @NotNull(message = "gender is required")
    private Gender gender;
    
    @NotNull(message = "dateOfBirth is required")
    private LocalDate dateOfBirth;
    
    @NotBlank(message = "address is required")
    @Size(max = 200, message = "address must not exceed 200 characters")
    private String address;
    
    @NotBlank(message = "roleId is required")
    private String roleId;
    
    private Integer loginfailCount = 0;
    
    private LocalDateTime lastLoginFailAt;
    
    private LocalDateTime lastLoginAt;
    
    private LocalDateTime passwordChangedAt;
    
    private Boolean isLocked = false;
    
    private Boolean isActive = true;
    
    private Boolean isDeleted = false;
    
    private String deletedBy; // User ID of who deleted this user
    
    private LocalDateTime deletedAt;
    
    @CreatedDate
    private LocalDateTime createdAt;
    
    @LastModifiedDate
    private LocalDateTime updatedAt;
    
    public enum Gender {
        MALE, FEMALE
    }
}