package com.example.iam.model;

import java.time.LocalDateTime;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Data;

/**
 * OTP Model
 * Stores OTP codes permanently for various purposes (registration, password reset, etc.)
 * OTP records are NEVER auto-deleted - kept for audit and analysis purposes
 * Only marked as 'isUsed=true' when verified
 */
@Document(collection = "otps")
@Data
public class Otp {
    
    @Id
    private String id;
    
    @Indexed
    private String userId; // User ID this OTP belongs to
    
    @Indexed
    private String email; // Email for OTP delivery and lookup
    
    private String code; // 6-digit OTP code
    
    private OtpType otpType; // Type of OTP (REGISTER, FORGOT_PASSWORD, etc.)
    
    private LocalDateTime expiresAt; // OTP expiration time (for validation only, NOT auto-deleted)
    
    private Boolean isUsed = false; // Whether OTP has been used (never deleted, only marked)
    
    private LocalDateTime usedAt; // Timestamp when OTP was used
    
    @Indexed
    private String verificationToken; // Token for email link verification (UUID)
    
    private LocalDateTime tokenExpiresAt; // Token expiration time (usually longer than OTP)
    
    @CreatedDate
    private LocalDateTime createdAt; // Timestamp when OTP was created
    
    public enum OtpType {
        CREATE_USER,        // Admin creates user (no OTP, just notification)
        REGISTER,           // User self-registration (with OTP + verification link)
        FORGOT_PASSWORD,    // User forgot password (with OTP + reset link)
        CHANGE_EMAIL,       // User changes email (with OTP)
        TWO_FACTOR_AUTH     // Two-factor authentication (with OTP)
    }
}