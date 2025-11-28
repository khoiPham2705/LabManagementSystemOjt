package com.example.iam.service;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.iam.exception.BusinessException;
import com.example.iam.model.Otp;
import com.example.iam.model.Otp.OtpType;
import com.example.iam.model.User;
import com.example.iam.repository.OtpRepository;
import com.example.iam.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Shared Email Verification Service
 * Handles OTP generation, validation, and token-based verification for both registration and password reset
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EmailVerificationService {
    
    private static final int OTP_LENGTH = 6;
    private static final int OTP_EXPIRY_MINUTES = 5;
    private static final int TOKEN_EXPIRY_HOURS = 24;
    
    private final UserRepository userRepository;
    private final OtpRepository otpRepository;
    private final EmailService emailService;
    private final AuditLogService auditLogService;
    
    @Value("${app.frontend.url:http://localhost:5173}")
    private String frontendUrl;
    
    /**
     * Generate and send OTP with email verification link
     * @param user User to send OTP to
     * @param otpType Type of OTP (REGISTER or FORGOT_PASSWORD)
     * @return OTP record
     */
    @Transactional
    public Otp generateAndSendOTP(User user, OtpType otpType) {
        // Generate OTP code
        String otpCode = generateOTPCode();
        
        // Generate verification token for email link
        String verificationToken = UUID.randomUUID().toString();
        
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime otpExpiry = now.plusMinutes(OTP_EXPIRY_MINUTES);
        LocalDateTime tokenExpiry = now.plusHours(TOKEN_EXPIRY_HOURS);
        
        // Create OTP record
        Otp otp = new Otp();
        otp.setUserId(user.getId());
        otp.setEmail(user.getEmail());
        otp.setCode(otpCode);
        otp.setOtpType(otpType);
        otp.setExpiresAt(otpExpiry);
        otp.setIsUsed(false);
        otp.setVerificationToken(verificationToken);
        otp.setTokenExpiresAt(tokenExpiry);
        
        Otp savedOtp = otpRepository.save(otp);
        
        log.info("Generated OTP for user {} (type: {}). OTP expires at: {}, Token expires at: {}", 
                user.getEmail(), otpType, otpExpiry, tokenExpiry);
        
        // Build verification link
        String verificationLink = buildVerificationLink(verificationToken, otpType);
        
        // Send email with both OTP and verification link
        try {
            if (otpType == OtpType.REGISTER) {
                emailService.sendRegistrationEmail(user.getEmail(), user.getFullName(), otpCode, verificationToken);
            } else if (otpType == OtpType.FORGOT_PASSWORD) {
                emailService.sendPasswordResetEmail(user.getEmail(), user.getFullName(), otpCode, verificationToken);
            }
            log.info("Verification email sent successfully to: {}", user.getEmail());
        } catch (Exception e) {
            log.error("Failed to send verification email to: {}. Error: {}", user.getEmail(), e.getMessage());
            // Don't throw exception, OTP is still saved and can be used manually
        }
        
        return savedOtp;
    }
    
    /**
     * Verify OTP code
     * @param email User email
     * @param otpCode OTP code to verify
     * @param otpType Expected OTP type
     * @return Verified user
     */
    @Transactional
    public User verifyOTPCode(String email, String otpCode, OtpType otpType) {
        // Validate input
        if (email == null || email.isBlank()) {
            throw new BusinessException(400, "Email is required");
        }
        
        if (otpCode == null || otpCode.isBlank()) {
            throw new BusinessException(400, "OTP code is required");
        }
        
        // Find user
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new BusinessException(404, "User not found"));
        
        // Find the latest unused OTP for this email and type
        Otp otp = otpRepository.findFirstByEmailAndOtpTypeAndIsUsedOrderByCreatedAtDesc(email, otpType, false)
            .orElseThrow(() -> new BusinessException(404, "No valid OTP found. Please request a new one."));
        
        // Check if OTP has expired
        if (LocalDateTime.now().isAfter(otp.getExpiresAt())) {
            throw new BusinessException(400, "OTP has expired. Please request a new one.");
        }
        
        // Verify OTP code
        if (!otp.getCode().equals(otpCode)) {
            log.warn("Invalid OTP attempt for email: {}. Expected: {}, Got: {}", email, otp.getCode(), otpCode);
            throw new BusinessException(400, "Invalid OTP code");
        }
        
        // Mark OTP as used
        otp.setIsUsed(true);
        otpRepository.save(otp);
        
        log.info("OTP verified successfully for user: {} (type: {})", email, otpType);
        
        return user;
    }
    
    /**
     * Verify using token (from email link)
     * @param token Verification token
     * @param otpType Expected OTP type
     * @return Verified user
     */
    @Transactional
    public User verifyToken(String token, OtpType otpType) {
        if (token == null || token.isBlank()) {
            throw new BusinessException(400, "Verification token is required");
        }
        
        // Find OTP by token
        Otp otp = otpRepository.findByVerificationTokenAndOtpType(token, otpType)
            .orElseThrow(() -> new BusinessException(404, "Invalid or expired verification link"));
        
        // Check if already used
        if (otp.getIsUsed()) {
            throw new BusinessException(400, "This verification link has already been used");
        }
        
        // Check if token has expired
        if (otp.getTokenExpiresAt() != null && LocalDateTime.now().isAfter(otp.getTokenExpiresAt())) {
            throw new BusinessException(400, "Verification link has expired");
        }
        
        // Find user
        User user = userRepository.findById(otp.getUserId())
            .orElseThrow(() -> new BusinessException(404, "User not found"));
        
        // Mark OTP as used
        otp.setIsUsed(true);
        otpRepository.save(otp);
        
        log.info("Token verified successfully for user: {} (type: {})", user.getEmail(), otpType);
        
        return user;
    }
    
    /**
     * Resend OTP
     * @param email User email
     * @param otpType OTP type
     */
    @Transactional
    public void resendOTP(String email, OtpType otpType) {
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new BusinessException(404, "User not found"));
        
        generateAndSendOTP(user, otpType);
    }
    
    /**
     * Generate random OTP code
     */
    private String generateOTPCode() {
        StringBuilder otp = new StringBuilder();
        for (int i = 0; i < OTP_LENGTH; i++) {
            otp.append((int) (Math.random() * 10));
        }
        return otp.toString();
    }
    
    /**
     * Build verification link for email
     */
    private String buildVerificationLink(String token, OtpType otpType) {
        String path = otpType == OtpType.REGISTER ? "/verify-email" : "/reset-password";
        return frontendUrl + path + "?token=" + token;
    }
}
