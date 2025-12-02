package com.example.iam.service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.stream.Collectors;

import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.iam.dto.request.LoginRequest;
import com.example.iam.dto.request.RegisterRequest;
import com.example.iam.dto.response.ApiResponse;
import com.example.iam.dto.response.LoginResponse;
import com.example.iam.dto.response.RoleDTO;
import com.example.iam.dto.response.UserDTO;
import com.example.iam.exception.BusinessException;
import com.example.iam.model.Otp;
import com.example.iam.model.Otp.OtpType;
import com.example.iam.model.Privilege;
import com.example.iam.model.Role;
import com.example.iam.model.User;
import com.example.iam.repository.OtpRepository;
import com.example.iam.repository.PrivilegeRepository;
import com.example.iam.repository.RoleRepository;
import com.example.iam.repository.UserRepository;
import com.example.iam.security.JwtService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {
    
    // OTP Configuration
    private static final int OTP_EXPIRY_MINUTES = 5;
    
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PrivilegeRepository privilegeRepository;
    private final OtpRepository otpRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final UserService userService;
    private final EmailService emailService;
    
    @Value("${security.lock.threshold}")
    private int lockThreshold;
    
    @Value("${security.lock.duration-days}")
    private int lockDurationDays;
    
    @Value("${security.password.max-age-days}")
    private int passwordMaxAgeDays;
    
    @Value("${security.inactivity.lock-days}")
    private int inactivityLockDays;
    
    @Transactional
    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
            .orElseThrow(() -> new BusinessException(401, "Invalid email"));
        
        // Check if user is deleted
        if (Boolean.TRUE.equals(user.getIsDeleted())) {
            throw new BusinessException(403, "This account has been deleted and is no longer accessible");
        }
        
        // Check if user is not active (not verified email)
        if (Boolean.FALSE.equals(user.getIsActive())) {
            throw new BusinessException(403, "Please verify your email before logging in. Check your email for the OTP code.");
        }
        
        // Check if locked
        if (Boolean.TRUE.equals(user.getIsLocked())) {
            if (user.getLastLoginFailAt() != null) {
                Duration timeSinceLock = Duration.between(user.getLastLoginFailAt(), LocalDateTime.now());
                if (timeSinceLock.toDays() >= lockDurationDays) {
                    // Auto-unlock after duration
                    user.setIsLocked(false);
                    user.setLoginfailCount(0);
                    user.setLastLoginFailAt(null);
                    userRepository.save(user);
                } else {
                    throw new BusinessException(403, "Account is locked. Please try again after 24 hours.");
                }
            } else {
                throw new BusinessException(403, "Account is locked.");
            }
        }
        // Verify password
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            user.setLoginfailCount(user.getLoginfailCount() + 1);
            user.setLastLoginFailAt(LocalDateTime.now());
            
            if (user.getLoginfailCount() >= lockThreshold) {
                user.setIsLocked(true);
                userRepository.save(user);
                throw new BusinessException(403, "Account is locked due to too many failed login attempts. Try again after 24 hours.");
            }
            
            userRepository.save(user);
            throw new BusinessException(401, "Invalid password");
        }

        // Success: reset counters
        user.setLoginfailCount(0);
        user.setLastLoginFailAt(null);
        user.setIsLocked(false);
        user.setLastLoginAt(LocalDateTime.now());
        userRepository.save(user);
        
        String token = jwtService.generateToken(user, request.getRemember());
        UserDTO userDTO = mapToDTO(user);
        System.out.println("User " + user.getEmail() + " logged in successfully.");
        return new LoginResponse(token, userDTO);
    }

    public UserDTO getMe(String userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new BusinessException(404, "User not found"));
        return mapToDTO(user);
    }
    
    private UserDTO mapToDTO(User user) {
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setFullName(user.getFullName());
        dto.setEmail(user.getEmail());
        dto.setIdentifyNumber(user.getIdentifyNumber());
        dto.setPhoneNumber(user.getPhoneNumber());
        dto.setGender(user.getGender());
        dto.setDateOfBirth(user.getDateOfBirth() != null ? user.getDateOfBirth().toString() : null);
        dto.setAddress(user.getAddress());
        dto.setLastLoginAt(user.getLastLoginAt());
        
        // Load role from roleId
        if (user.getRoleId() != null) {
            Role role = roleRepository.findById(user.getRoleId()).orElse(null);
            if (role != null) {
                RoleDTO roleDTO = new RoleDTO();
                roleDTO.setId(role.getId());
                roleDTO.setName(role.getRoleName());
                roleDTO.setCode(role.getRoleCode());
                dto.setRole(roleDTO);
                
                // Load privileges from privilegeIds
                if (role.getPrivilegeIds() != null && !role.getPrivilegeIds().isEmpty()) {
                    // Convert ObjectId to String for repository query
                    List<String> privilegeIdStrings = role.getPrivilegeIds().stream()
                            .map(ObjectId::toHexString)
                            .collect(Collectors.toList());
                    
                    List<Privilege> privileges = privilegeRepository.findAllById(privilegeIdStrings);
                    List<String> privilegeCodes = privileges.stream()
                        .map(Privilege::getPrivilegeCode)
                        .collect(Collectors.toList());
                    dto.setPrivilegeCodes(privilegeCodes);
                }
            }
        }

        return dto;
    }
    
    /**
     * Register new user with OTP verification
     * OTP will be stored PERMANENTLY in separate 'otps' collection for audit and analysis
     * OTP will NEVER be auto-deleted, only marked as used when verified
     */
    @Transactional
    public ApiResponse<Map<String, String>> register(RegisterRequest request) {
        Map<String, String> errors = userService.validateUserFields(
            request.getFullName(),
            request.getEmail(),
            request.getPassword(),
            request.getIdentifyNumber(),
            request.getPhoneNumber(),
            request.getGender(),
            request.getDateOfBirth(),
            request.getAddress(),
            null
        );
        
        if (request.getConfirmPassword() == null || request.getConfirmPassword().isBlank()) {
            errors.put("confirmPassword", "Confirm password is required");
        } else if (!request.getPassword().equals(request.getConfirmPassword())) {
            errors.put("confirmPassword", "Confirm password does not match password");
        }
        
        if (!errors.isEmpty()) {
            log.warn("Registration validation failed for email: {}", request.getEmail());
            throw new BusinessException(400, "Validation failed", errors);
        }
        
        // Get default role or first role
        Role defaultRole = roleRepository.findAll().stream()
            .filter(r -> Boolean.TRUE.equals(r.getIsDefault()))
            .findFirst()
            .orElseGet(() -> roleRepository.findAll().stream().findFirst()
                .orElseThrow(() -> new BusinessException(500, "No role found in system")));
        
        // Generate OTP
        String otpCode = generateOTP();
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime otpExpiry = now.plusMinutes(OTP_EXPIRY_MINUTES);
        
        // Create user with pending verification status 
        User user = new User();
        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setIdentifyNumber(request.getIdentifyNumber());
        user.setPhoneNumber(request.getPhoneNumber());
        user.setGender(User.Gender.valueOf(request.getGender()));
        user.setDateOfBirth(LocalDate.parse(request.getDateOfBirth()));
        user.setAddress(request.getAddress());
        user.setRoleId(defaultRole.getId());
        
        // Set default values - user is NOT active until verified
        user.setLoginfailCount(0);
        user.setIsLocked(false);
        user.setIsActive(false); // NOT active until OTP verified
        user.setIsDeleted(false);
        
        User savedUser = userRepository.save(user);
        
        // Create OTP 
        Otp otp = new Otp();
        otp.setUserId(savedUser.getId());
        otp.setEmail(savedUser.getEmail());
        otp.setCode(otpCode);
        otp.setOtpType(OtpType.REGISTER);
        otp.setExpiresAt(otpExpiry);
        otp.setIsUsed(false);
        
        otpRepository.save(otp);
        
        log.info("User registered successfully with email: {}. OTP will expire at: {}", 
                savedUser.getEmail(), otpExpiry);
        
        // Generate verification token
        String verificationToken = java.util.UUID.randomUUID().toString();
        otp.setVerificationToken(verificationToken);
        otp.setTokenExpiresAt(now.plusHours(24));
        otpRepository.save(otp);
        
        // Send OTP via email with verification link
        try {
            emailService.sendRegistrationEmail(savedUser.getEmail(), savedUser.getFullName(), otpCode, verificationToken);
            log.info("Registration email sent successfully to: {}", savedUser.getEmail());
        } catch (Exception e) {
            log.error("Failed to send OTP email to: {}. Error: {}", savedUser.getEmail(), e.getMessage());
        }
        
        Map<String, String> data = Map.of(
            "email", savedUser.getEmail(),
            "fullName", savedUser.getFullName()
        );
        
        return ApiResponse.success(
            201,
            "Please verify your email using the OTP sent to your email address",
            data
        );
    }
    
    /**
     * Verify OTP for registration
     * Marks user as active after successful verification
     */
    @Transactional
    public ApiResponse<Void> verifyOTP(String email, String otpCode) {
        // Validate input
        if (email == null || email.isBlank()) {
            throw new BusinessException(400, "Email is required");
        }
        
        if (otpCode == null || otpCode.isBlank()) {
            throw new BusinessException(400, "OTP code is required");
        }
        
        // Find user by email
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new BusinessException(404, "User not found"));
        
        // Check if user is already active
        if (Boolean.TRUE.equals(user.getIsActive())) {
            throw new BusinessException(400, "Account is already verified");
        }
        
        // Find the latest unused OTP for this email and type REGISTER
        Otp otp = otpRepository.findFirstByEmailAndOtpTypeAndIsUsedOrderByCreatedAtDesc(
                email, 
                OtpType.REGISTER, 
                false
            )
            .orElseThrow(() -> new BusinessException(400, "No valid OTP found. Please request a new one."));
        
        // Check if OTP has expired
        if (LocalDateTime.now().isAfter(otp.getExpiresAt())) {
            throw new BusinessException(400, "OTP has expired. Please request a new one.");
        }
        
        // Verify OTP code
        if (!otp.getCode().equals(otpCode)) {
            throw new BusinessException(400, "Invalid OTP code");
        }
        
        // Mark OTP as used
        otp.setIsUsed(true);
        otp.setUsedAt(LocalDateTime.now());
        otpRepository.save(otp);
        
        // Activate user
        user.setIsActive(true);
        userRepository.save(user);
        
        log.info("User {} verified successfully and activated", email);
        
        return ApiResponse.success(200, "Email verified successfully");
    }
    
    /**
     * Resend OTP with cooldown period check (minimum 30 seconds between sends)
     * Works for both REGISTER and FORGOT_PASSWORD OTP types
     */
    @Transactional
    public ApiResponse<String> resendOTP(String email, String otpType) {
        if (email == null || email.isBlank()) {
            throw new BusinessException(400, "Email is required");
        }
        
        if (otpType == null || otpType.isBlank()) {
            throw new BusinessException(400, "OTP type is required");
        }
        
        OtpType type;
        try {
            type = OtpType.valueOf(otpType);
        } catch (IllegalArgumentException e) {
            throw new BusinessException(400, "Invalid OTP type. Valid types: REGISTER, FORGOT_PASSWORD");
        }
        
        // Find user by email
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new BusinessException(404, "User not found"));
        
        // For REGISTER type, user must not be active yet
        if (type == OtpType.REGISTER && Boolean.TRUE.equals(user.getIsActive())) {
            throw new BusinessException(400, "Email is already verified. Please login instead.");
        }
        
        // Find the latest OTP for this email and type
        Optional<Otp> latestOtpOpt = otpRepository
            .findByEmailAndOtpTypeOrderByCreatedAtDesc(email, type)
            .stream()
            .findFirst();
        
        // Check cooldown period (30 seconds)
        if (latestOtpOpt.isPresent()) {
            Otp latestOtp = latestOtpOpt.get();
            LocalDateTime now = LocalDateTime.now();
            Duration timeSinceLastOtp = Duration.between(latestOtp.getCreatedAt(), now);
            
            if (timeSinceLastOtp.getSeconds() < 30) {
                long remainingSeconds = 30 - timeSinceLastOtp.getSeconds();
                throw new BusinessException(
                    429, 
                    String.format("Please wait %d seconds before requesting a new OTP", remainingSeconds)
                );
            }
        }
        
        String otpCode = generateOTP();
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime otpExpiry = now.plusMinutes(OTP_EXPIRY_MINUTES);
        
        Otp otp = new Otp();
        otp.setUserId(user.getId());
        otp.setEmail(user.getEmail());
        otp.setCode(otpCode);
        otp.setOtpType(type);
        otp.setExpiresAt(otpExpiry);
        otp.setIsUsed(false);
        
        // Generate verification token
        String verificationToken = java.util.UUID.randomUUID().toString();
        otp.setVerificationToken(verificationToken);
        otp.setTokenExpiresAt(now.plusHours(24));
        
        otpRepository.save(otp);
        
        log.info("New OTP generated for email: {}. Type: {}. Expires at: {}", 
                email, otpType, otpExpiry);
        
        try {
            if (type == OtpType.REGISTER) {
                emailService.sendRegistrationEmail(user.getEmail(), user.getFullName(), otpCode, verificationToken);
            } else if (type == OtpType.FORGOT_PASSWORD) {
                emailService.sendPasswordResetEmail(user.getEmail(), user.getFullName(), otpCode, verificationToken);
            }
            log.info("Resend OTP email sent successfully to: {}", user.getEmail());
        } catch (Exception e) {
            log.error("Failed to send OTP email to: {}. Error: {}", user.getEmail(), e.getMessage());
            throw new BusinessException(500, "Failed to send OTP email. Please try again later.");
        }
        
        return ApiResponse.success(
            200,
            "OTP has been resent to your email address",
            null);
    }
    
    /**
     * Initiate forgot password flow
     * Sends OTP to user's email for password reset
     */
    @Transactional
    public ApiResponse<Void> forgotPassword(String email) {
        if (email == null || email.isBlank()) {
            throw new BusinessException(400, "Email is required");
        }
        
        // Find user by email
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new BusinessException(404, "User not found with this email"));
        
        // Check if user is deleted
        if (Boolean.TRUE.equals(user.getIsDeleted())) {
            throw new BusinessException(403, "This account has been deleted");
        }
        
        // Check if user is active
        if (Boolean.FALSE.equals(user.getIsActive())) {
            throw new BusinessException(403, "Please verify your email first");
        }
        
        // Generate OTP
        String otpCode = generateOTP();
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime otpExpiry = now.plusMinutes(OTP_EXPIRY_MINUTES);
        
        // Create OTP for FORGOT_PASSWORD
        Otp otp = new Otp();
        otp.setUserId(user.getId());
        otp.setEmail(user.getEmail());
        otp.setCode(otpCode);
        otp.setOtpType(OtpType.FORGOT_PASSWORD);
        otp.setExpiresAt(otpExpiry);
        otp.setIsUsed(false);
        
        // Generate verification token
        String verificationToken = java.util.UUID.randomUUID().toString();
        otp.setVerificationToken(verificationToken);
        otp.setTokenExpiresAt(now.plusHours(24));
        
        otpRepository.save(otp);
        
        log.info("Forgot password OTP generated for email: {}. Expires at: {}", email, otpExpiry);
        
        // Send OTP via email with reset link
        try {
            emailService.sendPasswordResetEmail(user.getEmail(), user.getFullName(), otpCode, verificationToken);
            log.info("Forgot password email sent successfully to: {}", user.getEmail());
        } catch (Exception e) {
            log.error("Failed to send forgot password OTP email to: {}. Error: {}", user.getEmail(), e.getMessage());
            throw new BusinessException(500, "Failed to send OTP email. Please try again later.");
        }
        
        return ApiResponse.success(200, "Password reset OTP has been sent to your email");
    }
    
    /**
     * Verify OTP for forgot password
     * Returns success if OTP is valid and not expired
     */
    @Transactional
    public ApiResponse<Void> verifyForgotPasswordOTP(String email, String otpCode) {
        if (email == null || email.isBlank()) {
            throw new BusinessException(400, "Email is required");
        }
        
        if (otpCode == null || otpCode.isBlank()) {
            throw new BusinessException(400, "OTP code is required");
        }
        
        // Find user by email
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new BusinessException(404, "User not found"));
        
        // Find the latest unused OTP for this email and type FORGOT_PASSWORD
        Otp otp = otpRepository.findFirstByEmailAndOtpTypeAndIsUsedOrderByCreatedAtDesc(
                email, 
                OtpType.FORGOT_PASSWORD, 
                false
            )
            .orElseThrow(() -> new BusinessException(400, "No valid OTP found. Please request a new one."));
        
        // Check if OTP has expired
        if (LocalDateTime.now().isAfter(otp.getExpiresAt())) {
            throw new BusinessException(400, "OTP has expired. Please request a new one.");
        }
        
        // Verify OTP code
        if (!otp.getCode().equals(otpCode)) {
            throw new BusinessException(400, "Invalid OTP code");
        }
        
        log.info("Forgot password OTP verified successfully for email: {}", email);
        
        // Don't mark as used yet - will be marked when password is reset
        return ApiResponse.success(200, "OTP verified successfully. You can now reset your password.");
    }
    
    /**
     * Reset password after OTP verification
     * Marks OTP as used after successful password reset
     */
    @Transactional
    public ApiResponse<Void> resetPassword(String email, String otpCode, String newPassword, String confirmPassword) {
        if (email == null || email.isBlank()) {
            throw new BusinessException(400, "Email is required");
        }
        
        if (otpCode == null || otpCode.isBlank()) {
            throw new BusinessException(400, "OTP code is required");
        }
        
        if (newPassword == null || newPassword.isBlank()) {
            throw new BusinessException(400, "New password is required");
        }
        
        if (confirmPassword == null || confirmPassword.isBlank()) {
            throw new BusinessException(400, "Confirm password is required");
        }
        
        // Validate password strength only (no need to validate other user fields)
        Map<String, String> errors = new HashMap<>();
        
        // Validate newPassword field
        Map<String, String> newPasswordErrors = userService.validatePasswordOnly(newPassword, "newPassword");
        errors.putAll(newPasswordErrors);
        
        // Validate confirmPassword field
        if (confirmPassword == null || confirmPassword.isEmpty()) {
            errors.put("confirmPassword", "Confirm password is required");
        } else if (!newPassword.equals(confirmPassword)) {
            errors.put("confirmPassword", "Passwords do not match");
        }
        
        if (!errors.isEmpty()) {
            throw new BusinessException(400, "Password validation failed", errors);
        }
        
        // Find user by email
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new BusinessException(404, "User not found"));
        
        // Find the latest unused OTP for this email and type FORGOT_PASSWORD
        Otp otp = otpRepository.findFirstByEmailAndOtpTypeAndIsUsedOrderByCreatedAtDesc(
                email, 
                OtpType.FORGOT_PASSWORD, 
                false
            )
            .orElseThrow(() -> new BusinessException(400, "No valid OTP found. Please verify OTP first."));
        
        // Check if OTP has expired
        if (LocalDateTime.now().isAfter(otp.getExpiresAt())) {
            throw new BusinessException(400, "OTP has expired. Please request a new one.");
        }
        
        // Verify OTP code
        if (!otp.getCode().equals(otpCode)) {
            throw new BusinessException(400, "Invalid OTP code");
        }
        
        // Update password
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        
        // Reset login fail counters
        user.setLoginfailCount(0);
        user.setLastLoginFailAt(null);
        user.setIsLocked(false);
        
        userRepository.save(user);
        
        // Mark OTP as used
        otp.setIsUsed(true);
        otp.setUsedAt(LocalDateTime.now());
        otpRepository.save(otp);
        
        log.info("Password reset successfully for email: {}", email);
        
        return ApiResponse.success(200, "Password has been reset successfully. You can now login with your new password.");
    }
    
    /**
     * Verify email by verification token (click link in email)
     * Allows user to verify email without entering OTP code
     */
    @Transactional
    public ApiResponse<Map<String, String>> verifyByToken(String token, String type) {
        if (token == null || token.isBlank()) {
            throw new BusinessException(400, "Verification token is required");
        }
        
        if (type == null || type.isBlank()) {
            throw new BusinessException(400, "Verification type is required");
        }
        
        OtpType otpType;
        try {
            otpType = OtpType.valueOf(type);
        } catch (IllegalArgumentException e) {
            throw new BusinessException(400, "Invalid verification type. Valid types: REGISTER, FORGOT_PASSWORD");
        }
        
        // Find OTP by verification token
        Otp otp = otpRepository.findByVerificationToken(token)
            .orElseThrow(() -> new BusinessException(400, "Invalid or expired verification link"));
        
        // Check if token matches the expected type
        if (otp.getOtpType() != otpType) {
            throw new BusinessException(400, "Invalid verification link for this operation");
        }
        
        // Check if already used
        if (Boolean.TRUE.equals(otp.getIsUsed())) {
            throw new BusinessException(400, "This verification link has already been used");
        }
        
        // Check if token expired
        if (otp.getTokenExpiresAt() != null && LocalDateTime.now().isAfter(otp.getTokenExpiresAt())) {
            throw new BusinessException(400, "Verification link has expired. Please request a new one.");
        }
        
        // Find user
        User user = userRepository.findByEmail(otp.getEmail())
            .orElseThrow(() -> new BusinessException(404, "User not found"));
        
        Map<String, String> data = Map.of(
            "email", user.getEmail(),
            "fullName", user.getFullName()
        );
        
        if (otpType == OtpType.REGISTER) {
            // Check if already verified
            if (Boolean.TRUE.equals(user.getIsActive())) {
                return ApiResponse.success(
                    200,
                    "Email is already verified. You can login now.",
                    data
                );
            }
            
            // Activate user
            user.setIsActive(true);
            userRepository.save(user);
            
            // Mark OTP as used
            otp.setIsUsed(true);
            otp.setUsedAt(LocalDateTime.now());
            otpRepository.save(otp);
            
            log.info("User {} verified successfully via token", user.getEmail());
            
            return ApiResponse.success(
                200,
                "Email verified successfully! You can now login with your account.",
                data
            );
            
        } else if (otpType == OtpType.FORGOT_PASSWORD) {
            // For forgot password, return token info so frontend can show reset password form
            // Don't mark as used yet - will be marked when password is actually reset
            
            data = Map.of(
                "email", user.getEmail(),
                "fullName", user.getFullName(),
                "otpCode", otp.getCode() // Return OTP code for frontend to use in reset password API
            );
            
            log.info("Password reset token verified for user {}", user.getEmail());
            
            return ApiResponse.success(
                200,
                "Verification link is valid. You can now reset your password.",
                data
            );
        }
        
        throw new BusinessException(400, "Unsupported verification type");
    }
    
    /**
     * Generate random 6-digit OTP
     */
    private String generateOTP() {
        Random random = new Random();
        int otp = 100000 + random.nextInt(900000);
        return String.valueOf(otp);
    }
}