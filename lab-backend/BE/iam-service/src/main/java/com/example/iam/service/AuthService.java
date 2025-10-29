package com.example.iam.service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.stream.Collectors;

import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.iam.dto.request.LoginRequest;
import com.example.iam.dto.request.RegisterRequest;
import com.example.iam.dto.response.LoginResponse;
import com.example.iam.dto.response.RegisterResponse;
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
    public RegisterResponse register(RegisterRequest request) {
        Map<String, String> errors = new HashMap<>();
        
        if (request.getConfirmPassword() == null || request.getConfirmPassword().isBlank()) {
            errors.put("confirmPassword", "Confirm password is required");
        } else if (!request.getPassword().equals(request.getConfirmPassword())) {
            errors.put("confirmPassword", "Confirm password does not match password");
        }
        
        try {
            userService.validateUserFields(
                request.getFullName(),
                request.getEmail(),
                request.getPassword(),
                request.getIdentifyNumber(),
                request.getPhoneNumber(),
                request.getGender(),
                request.getDateOfBirth(),
                request.getAddress()
            );
        } catch (BusinessException e) {
            if (e.getErrors() != null) {
                errors.putAll(e.getErrors());
            }
        }
        
        // If there are validation errors, throw exception
        if (!errors.isEmpty()) {
            log.warn("Registration validation failed for email: {}", request.getEmail());
            throw new BusinessException(400, "Validation failed", errors);
        }
        
        // Get default role (first role with isDefault=true or first role)
        Role defaultRole = roleRepository.findAll().stream()
            .filter(r -> Boolean.TRUE.equals(r.getIsDefault()))
            .findFirst()
            .orElseGet(() -> roleRepository.findAll().stream().findFirst()
                .orElseThrow(() -> new BusinessException(500, "No role found in system")));
        
        // Generate OTP
        String otpCode = generateOTP();
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime otpExpiry = now.plusMinutes(OTP_EXPIRY_MINUTES);
        
        // Create user with pending verification status (NOT verified yet)
        User user = new User();
        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setIdentifyNumber(request.getIdentifyNumber());
        user.setPhoneNumber(request.getPhoneNumber());
        user.setGender(User.Gender.valueOf(request.getGender()));
        user.setDateOfBirth(request.getDateOfBirth());
        user.setAddress(request.getAddress());
        user.setRoleId(defaultRole.getId());
        
        // Set default values - user is NOT active until verified
        user.setLoginfailCount(0);
        user.setIsLocked(false);
        user.setIsActive(false); // NOT active until OTP verified
        user.setIsDeleted(false);
        
        // Save user first to get userId
        User savedUser = userRepository.save(user);
        
        // Create OTP record (separate collection for analysis and audit)
        Otp otp = new Otp();
        otp.setUserId(savedUser.getId());
        otp.setEmail(savedUser.getEmail());
        otp.setCode(otpCode);
        otp.setOtpType(OtpType.REGISTER);
        otp.setExpiresAt(otpExpiry);
        otp.setIsUsed(false);
        
        // Save OTP permanently (will NEVER be deleted, only marked as used for audit/analysis)
        otpRepository.save(otp);
        
        log.info("User registered successfully with email: {}. OTP will expire at: {}", 
                savedUser.getEmail(), otpExpiry);
        
        // Send OTP via email
        try {
            emailService.sendOTP(savedUser.getEmail(), otpCode, "REGISTER");
            log.info("OTP email sent successfully to: {}", savedUser.getEmail());
        } catch (Exception e) {
            log.error("Failed to send OTP email to: {}. Error: {}", savedUser.getEmail(), e.getMessage());
        }
        
        RegisterResponse.RegisterData data = new RegisterResponse.RegisterData();
        data.setEmail(savedUser.getEmail());
        data.setFullName(savedUser.getFullName());
        
        return RegisterResponse.builder()
            .status("201")
            .message("Please verify your email using the OTP sent to your email address")
            .data(data)
            .build();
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