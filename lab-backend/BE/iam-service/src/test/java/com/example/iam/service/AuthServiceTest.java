package com.example.iam.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.bson.types.ObjectId;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import com.example.iam.dto.request.LoginRequest;
import com.example.iam.dto.request.RegisterRequest;
import com.example.iam.dto.response.ApiResponse;
import com.example.iam.dto.response.LoginResponse;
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

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthService Tests")
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;
    
    @Mock
    private RoleRepository roleRepository;
    
    @Mock
    private PrivilegeRepository privilegeRepository;
    
    @Mock
    private OtpRepository otpRepository;
    
    @Mock
    private PasswordEncoder passwordEncoder;
    
    @Mock
    private JwtService jwtService;
    
    @Mock
    private UserService userService;
    
    @Mock
    private EmailService emailService;
    
    @InjectMocks
    private AuthService authService;
    
    private User testUser;
    private Role testRole;
    private Privilege testPrivilege;
    
    @BeforeEach
    void setUp() {
        // Set configuration properties
        ReflectionTestUtils.setField(authService, "lockThreshold", 3);
        ReflectionTestUtils.setField(authService, "lockDurationDays", 1);
        ReflectionTestUtils.setField(authService, "passwordMaxAgeDays", 90);
        ReflectionTestUtils.setField(authService, "inactivityLockDays", 30);
        
        // Setup test data
        testPrivilege = new Privilege();
        testPrivilege.setId("priv1");
        testPrivilege.setPrivilegeName("View Users");
        testPrivilege.setPrivilegeCode("USER_VIEW");
        
        testRole = new Role();
        testRole.setId("674a1b2c3d4e5f6a7b8c9d0e");
        testRole.setRoleName("Admin");
        testRole.setRoleCode("ADMIN");
        testRole.setPrivilegeIds(List.of(new ObjectId("674a1b2c3d4e5f6a7b8c9d0f")));
        testRole.setIsDefault(true);
        
        testUser = new User();
        testUser.setId("674a1b2c3d4e5f6a7b8c9d1a");
        testUser.setFullName("John Doe");
        testUser.setEmail("john@example.com");
        testUser.setPasswordHash("$2a$10$hashedPassword");
        testUser.setIdentifyNumber("123456789");
        testUser.setPhoneNumber("0987654321");
        testUser.setGender(User.Gender.MALE);
        testUser.setDateOfBirth(LocalDate.of(1990, 1, 1));
        testUser.setAddress("123 Main St");
        testUser.setRoleId("674a1b2c3d4e5f6a7b8c9d0e");
        testUser.setLoginfailCount(0);
        testUser.setIsLocked(false);
        testUser.setIsActive(true);
        testUser.setIsDeleted(false);
    }
    
    @Nested
    @DisplayName("Login Tests")
    class LoginTests {
        
        @Test
        @DisplayName("Should login successfully with correct credentials")
        void shouldLoginSuccessfully() {
            // Given
            LoginRequest request = new LoginRequest();
            request.setEmail("john@example.com");
            request.setPassword("Password@123");
            request.setRemember(false);
            
            when(userRepository.findByEmail(request.getEmail())).thenReturn(Optional.of(testUser));
            when(passwordEncoder.matches(request.getPassword(), testUser.getPasswordHash())).thenReturn(true);
            when(roleRepository.findById(testUser.getRoleId())).thenReturn(Optional.of(testRole));
            when(privilegeRepository.findAllById(anyList())).thenReturn(List.of(testPrivilege));
            when(jwtService.generateToken(eq(testUser), eq(false))).thenReturn("jwt-token");
            
            // When
            LoginResponse response = authService.login(request);
            
            // Then
            assertNotNull(response);
            assertEquals("jwt-token", response.getToken());
            assertNotNull(response.getUser());
            assertEquals("john@example.com", response.getUser().getEmail());
            assertEquals(0, testUser.getLoginfailCount());
            assertFalse(testUser.getIsLocked());
            
            verify(userRepository, times(1)).save(testUser);
            verify(jwtService).generateToken(testUser, false);
        }
        
        @Test
        @DisplayName("Should fail login with invalid email")
        void shouldFailLoginWithInvalidEmail() {
            // Given
            LoginRequest request = new LoginRequest();
            request.setEmail("wrong@example.com");
            request.setPassword("Password@123");
            
            when(userRepository.findByEmail(request.getEmail())).thenReturn(Optional.empty());
            
            // When & Then
            BusinessException exception = assertThrows(BusinessException.class, () -> {
                authService.login(request);
            });
            
            assertEquals(401, exception.getStatus());
            assertEquals("Invalid email", exception.getMessage());
        }
        
        @Test
        @DisplayName("Should fail login with invalid password")
        void shouldFailLoginWithInvalidPassword() {
            // Given
            LoginRequest request = new LoginRequest();
            request.setEmail("john@example.com");
            request.setPassword("WrongPassword");
            
            when(userRepository.findByEmail(request.getEmail())).thenReturn(Optional.of(testUser));
            when(passwordEncoder.matches(request.getPassword(), testUser.getPasswordHash())).thenReturn(false);
            
            // When & Then
            BusinessException exception = assertThrows(BusinessException.class, () -> {
                authService.login(request);
            });
            
            assertEquals(401, exception.getStatus());
            assertEquals("Invalid password", exception.getMessage());
            assertEquals(1, testUser.getLoginfailCount());
            verify(userRepository).save(testUser);
        }
        
        @Test
        @DisplayName("Should lock account after 3 failed login attempts")
        void shouldLockAccountAfterFailedAttempts() {
            // Given
            testUser.setLoginfailCount(2);
            LoginRequest request = new LoginRequest();
            request.setEmail("john@example.com");
            request.setPassword("WrongPassword");
            
            when(userRepository.findByEmail(request.getEmail())).thenReturn(Optional.of(testUser));
            when(passwordEncoder.matches(request.getPassword(), testUser.getPasswordHash())).thenReturn(false);
            
            // When & Then
            BusinessException exception = assertThrows(BusinessException.class, () -> {
                authService.login(request);
            });
            
            assertEquals(403, exception.getStatus());
            assertTrue(exception.getMessage().contains("locked"));
            assertTrue(testUser.getIsLocked());
            assertEquals(3, testUser.getLoginfailCount());
        }
        
        @Test
        @DisplayName("Should fail login for deleted user")
        void shouldFailLoginForDeletedUser() {
            // Given
            testUser.setIsDeleted(true);
            LoginRequest request = new LoginRequest();
            request.setEmail("john@example.com");
            request.setPassword("Password@123");
            
            when(userRepository.findByEmail(request.getEmail())).thenReturn(Optional.of(testUser));
            
            // When & Then
            BusinessException exception = assertThrows(BusinessException.class, () -> {
                authService.login(request);
            });
            
            assertEquals(403, exception.getStatus());
            assertTrue(exception.getMessage().contains("deleted"));
        }
        
        @Test
        @DisplayName("Should fail login for unverified user")
        void shouldFailLoginForUnverifiedUser() {
            // Given
            testUser.setIsActive(false);
            LoginRequest request = new LoginRequest();
            request.setEmail("john@example.com");
            request.setPassword("Password@123");
            
            when(userRepository.findByEmail(request.getEmail())).thenReturn(Optional.of(testUser));
            
            // When & Then
            BusinessException exception = assertThrows(BusinessException.class, () -> {
                authService.login(request);
            });
            
            assertEquals(403, exception.getStatus());
            assertTrue(exception.getMessage().contains("verify your email"));
        }
        
        @Test
        @DisplayName("Should fail login for locked user")
        void shouldFailLoginForLockedUser() {
            // Given
            testUser.setIsLocked(true);
            testUser.setLastLoginFailAt(LocalDateTime.now().minusHours(12));
            LoginRequest request = new LoginRequest();
            request.setEmail("john@example.com");
            request.setPassword("Password@123");
            
            when(userRepository.findByEmail(request.getEmail())).thenReturn(Optional.of(testUser));
            
            // When & Then
            BusinessException exception = assertThrows(BusinessException.class, () -> {
                authService.login(request);
            });
            
            assertEquals(403, exception.getStatus());
            assertTrue(exception.getMessage().contains("locked"));
        }
    }
    
    @Nested
    @DisplayName("Register Tests")
    class RegisterTests {
        
        @Test
        @DisplayName("Should register user successfully")
        void shouldRegisterUserSuccessfully() {
            // Given
            RegisterRequest request = new RegisterRequest();
            request.setFullName("Jane Doe");
            request.setEmail("jane@example.com");
            request.setPassword("Password@123");
            request.setConfirmPassword("Password@123");
            request.setIdentifyNumber("987654321");
            request.setPhoneNumber("0912345678");
            request.setGender("FEMALE");
            request.setDateOfBirth("1995-05-15");
            request.setAddress("456 Oak Ave");
            
            when(userService.validateUserFields(any(), any(), any(), any(), any(), any(), any(), any(), isNull()))
                .thenReturn(Map.of());
            when(roleRepository.findAll()).thenReturn(List.of(testRole));
            when(passwordEncoder.encode(request.getPassword())).thenReturn("hashedPassword");
            when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
                User user = invocation.getArgument(0);
                user.setId("newUserId");
                return user;
            });
            when(otpRepository.save(any(Otp.class))).thenAnswer(invocation -> invocation.getArgument(0));
            doNothing().when(emailService).sendRegistrationEmail(any(), any(), any(), any());
            
            // When
            ApiResponse<Map<String, String>> response = authService.register(request);
            
            // Then
            assertNotNull(response);
            assertEquals(201, response.getStatus());
            assertTrue(response.getMessage().contains("verify your email"));
            assertEquals("jane@example.com", response.getData().get("email"));
            assertEquals("Jane Doe", response.getData().get("fullName"));
            
            verify(userRepository).save(any(User.class));
            verify(otpRepository, times(2)).save(any(Otp.class));
            verify(emailService).sendRegistrationEmail(eq("jane@example.com"), eq("Jane Doe"), anyString(), anyString());
        }
        
        @Test
        @DisplayName("Should fail registration with mismatched passwords")
        void shouldFailRegistrationWithMismatchedPasswords() {
            // Given
            RegisterRequest request = new RegisterRequest();
            request.setFullName("Jane Doe");
            request.setEmail("jane@example.com");
            request.setPassword("Password@123");
            request.setConfirmPassword("DifferentPassword@123");
            request.setIdentifyNumber("987654321");
            request.setPhoneNumber("0912345678");
            request.setGender("FEMALE");
            request.setDateOfBirth("1995-05-15");
            request.setAddress("456 Oak Ave");
            
            when(userService.validateUserFields(any(), any(), any(), any(), any(), any(), any(), any(), isNull()))
                .thenReturn(new java.util.HashMap<>());
            
            // When & Then
            BusinessException exception = assertThrows(BusinessException.class, () -> {
                authService.register(request);
            });
            
            assertEquals(400, exception.getStatus());
            assertTrue(exception.getErrors().containsKey("confirmPassword"));
        }
        
        @Test
        @DisplayName("Should fail registration with validation errors")
        void shouldFailRegistrationWithValidationErrors() {
            // Given
            RegisterRequest request = new RegisterRequest();
            request.setFullName("Jane Doe");
            request.setEmail("invalid-email");
            request.setPassword("weak");
            request.setConfirmPassword("weak");
            request.setIdentifyNumber("123");
            request.setPhoneNumber("invalid");
            request.setGender("FEMALE");
            request.setDateOfBirth("1995-05-15");
            request.setAddress("456 Oak Ave");
            
            Map<String, String> validationErrors = Map.of(
                "email", "Invalid email format",
                "password", "Password too weak"
            );
            
            when(userService.validateUserFields(any(), any(), any(), any(), any(), any(), any(), any(), isNull()))
                .thenReturn(validationErrors);
            
            // When & Then
            BusinessException exception = assertThrows(BusinessException.class, () -> {
                authService.register(request);
            });
            
            assertEquals(400, exception.getStatus());
            assertTrue(exception.getErrors().containsKey("email"));
            assertTrue(exception.getErrors().containsKey("password"));
        }
    }
    
    @Nested
    @DisplayName("Verify OTP Tests")
    class VerifyOtpTests {
        
        @Test
        @DisplayName("Should verify OTP successfully")
        void shouldVerifyOtpSuccessfully() {
            // Given
            String email = "john@example.com";
            String otpCode = "123456";
            testUser.setIsActive(false);
            
            Otp otp = new Otp();
            otp.setId("otp1");
            otp.setUserId(testUser.getId());
            otp.setEmail(email);
            otp.setCode(otpCode);
            otp.setOtpType(OtpType.REGISTER);
            otp.setExpiresAt(LocalDateTime.now().plusMinutes(5));
            otp.setIsUsed(false);
            
            when(userRepository.findByEmail(email)).thenReturn(Optional.of(testUser));
            when(otpRepository.findFirstByEmailAndOtpTypeAndIsUsedOrderByCreatedAtDesc(email, OtpType.REGISTER, false))
                .thenReturn(Optional.of(otp));
            
            // When
            ApiResponse<Void> response = authService.verifyOTP(email, otpCode);
            
            // Then
            assertNotNull(response);
            assertEquals(200, response.getStatus());
            assertTrue(testUser.getIsActive());
            assertTrue(otp.getIsUsed());
            
            verify(userRepository).save(testUser);
            verify(otpRepository).save(otp);
        }
        
        @Test
        @DisplayName("Should fail verification with invalid OTP code")
        void shouldFailVerificationWithInvalidOtp() {
            // Given
            String email = "john@example.com";
            String otpCode = "123456";
            String wrongCode = "654321";
            testUser.setIsActive(false); // User NOT verified yet
            
            Otp otp = new Otp();
            otp.setCode(otpCode);
            otp.setOtpType(OtpType.REGISTER);
            otp.setExpiresAt(LocalDateTime.now().plusMinutes(5));
            otp.setIsUsed(false);
            
            when(userRepository.findByEmail(email)).thenReturn(Optional.of(testUser));
            when(otpRepository.findFirstByEmailAndOtpTypeAndIsUsedOrderByCreatedAtDesc(email, OtpType.REGISTER, false))
                .thenReturn(Optional.of(otp));
            
            // When & Then
            BusinessException exception = assertThrows(BusinessException.class, () -> {
                authService.verifyOTP(email, wrongCode);
            });
            
            assertEquals(400, exception.getStatus());
            assertEquals("Invalid OTP code", exception.getMessage());
        }
        
        @Test
        @DisplayName("Should fail verification with expired OTP")
        void shouldFailVerificationWithExpiredOtp() {
            // Given
            String email = "john@example.com";
            String otpCode = "123456";
            
            Otp otp = new Otp();
            otp.setCode(otpCode);
            otp.setOtpType(OtpType.REGISTER);
            otp.setExpiresAt(LocalDateTime.now().minusMinutes(10)); // Expired
            otp.setIsUsed(false);
            testUser.setIsActive(false); // User NOT verified yet
            
            when(userRepository.findByEmail(email)).thenReturn(Optional.of(testUser));
            when(otpRepository.findFirstByEmailAndOtpTypeAndIsUsedOrderByCreatedAtDesc(email, OtpType.REGISTER, false))
                .thenReturn(Optional.of(otp));
            
            // When & Then
            BusinessException exception = assertThrows(BusinessException.class, () -> {
                authService.verifyOTP(email, otpCode);
            });
            
            assertEquals(400, exception.getStatus());
            assertTrue(exception.getMessage().contains("expired"));
        }
        
        @Test
        @DisplayName("Should fail verification for already verified user")
        void shouldFailVerificationForAlreadyVerifiedUser() {
            // Given
            String email = "john@example.com";
            String otpCode = "123456";
            testUser.setIsActive(true); // Already verified
            
            when(userRepository.findByEmail(email)).thenReturn(Optional.of(testUser));
            
            // When & Then
            BusinessException exception = assertThrows(BusinessException.class, () -> {
                authService.verifyOTP(email, otpCode);
            });
            
            assertEquals(400, exception.getStatus());
            assertTrue(exception.getMessage().contains("already verified"));
        }
    }
    
    @Nested
    @DisplayName("Verify By Token Tests")
    class VerifyByTokenTests {
        
        @Test
        @DisplayName("Should verify registration by token successfully")
        void shouldVerifyRegistrationByTokenSuccessfully() {
            // Given
            String token = "test-verification-token";
            testUser.setIsActive(false);
            
            Otp otp = new Otp();
            otp.setEmail(testUser.getEmail());
            otp.setOtpType(OtpType.REGISTER);
            otp.setVerificationToken(token);
            otp.setTokenExpiresAt(LocalDateTime.now().plusHours(24));
            otp.setIsUsed(false);
            
            when(otpRepository.findByVerificationToken(token)).thenReturn(Optional.of(otp));
            when(userRepository.findByEmail(testUser.getEmail())).thenReturn(Optional.of(testUser));
            
            // When
            ApiResponse<Map<String, String>> response = authService.verifyByToken(token, "REGISTER");
            
            // Then
            assertNotNull(response);
            assertEquals(200, response.getStatus());
            assertTrue(testUser.getIsActive());
            assertTrue(otp.getIsUsed());
            assertEquals(testUser.getEmail(), response.getData().get("email"));
            
            verify(userRepository).save(testUser);
            verify(otpRepository).save(otp);
        }
        
        @Test
        @DisplayName("Should verify forgot password by token successfully")
        void shouldVerifyForgotPasswordByTokenSuccessfully() {
            // Given
            String token = "test-reset-token";
            String otpCode = "123456";
            
            Otp otp = new Otp();
            otp.setEmail(testUser.getEmail());
            otp.setCode(otpCode);
            otp.setOtpType(OtpType.FORGOT_PASSWORD);
            otp.setVerificationToken(token);
            otp.setTokenExpiresAt(LocalDateTime.now().plusHours(24));
            otp.setIsUsed(false);
            
            when(otpRepository.findByVerificationToken(token)).thenReturn(Optional.of(otp));
            when(userRepository.findByEmail(testUser.getEmail())).thenReturn(Optional.of(testUser));
            
            // When
            ApiResponse<Map<String, String>> response = authService.verifyByToken(token, "FORGOT_PASSWORD");
            
            // Then
            assertNotNull(response);
            assertEquals(200, response.getStatus());
            assertEquals(testUser.getEmail(), response.getData().get("email"));
            assertEquals(otpCode, response.getData().get("otpCode"));
            assertFalse(otp.getIsUsed()); // Should NOT be marked as used yet for password reset
        }
        
        @Test
        @DisplayName("Should fail verification with invalid token")
        void shouldFailVerificationWithInvalidToken() {
            // Given
            String token = "invalid-token";
            
            when(otpRepository.findByVerificationToken(token)).thenReturn(Optional.empty());
            
            // When & Then
            BusinessException exception = assertThrows(BusinessException.class, () -> {
                authService.verifyByToken(token, "REGISTER");
            });
            
            assertEquals(400, exception.getStatus());
            assertTrue(exception.getMessage().contains("Invalid or expired"));
        }
        
        @Test
        @DisplayName("Should fail verification with expired token")
        void shouldFailVerificationWithExpiredToken() {
            // Given
            String token = "expired-token";
            
            Otp otp = new Otp();
            otp.setEmail(testUser.getEmail());
            otp.setOtpType(OtpType.REGISTER);
            otp.setVerificationToken(token);
            otp.setTokenExpiresAt(LocalDateTime.now().minusHours(1)); // Expired
            otp.setIsUsed(false);
            
            when(otpRepository.findByVerificationToken(token)).thenReturn(Optional.of(otp));
            lenient().when(userRepository.findByEmail(testUser.getEmail())).thenReturn(Optional.of(testUser));
            
            // When & Then
            BusinessException exception = assertThrows(BusinessException.class, () -> {
                authService.verifyByToken(token, "REGISTER");
            });
            
            assertEquals(400, exception.getStatus());
            assertTrue(exception.getMessage().contains("expired"));
        }
    }
    
    @Nested
    @DisplayName("Forgot Password Tests")
    class ForgotPasswordTests {
        
        @Test
        @DisplayName("Should send forgot password OTP successfully")
        void shouldSendForgotPasswordOtpSuccessfully() {
            // Given
            String email = "john@example.com";
            
            when(userRepository.findByEmail(email)).thenReturn(Optional.of(testUser));
            when(otpRepository.save(any(Otp.class))).thenAnswer(invocation -> invocation.getArgument(0));
            doNothing().when(emailService).sendPasswordResetEmail(any(), any(), any(), any());
            
            // When
            ApiResponse<Void> response = authService.forgotPassword(email);
            
            // Then
            assertNotNull(response);
            assertEquals(200, response.getStatus());
            assertTrue(response.getMessage().contains("OTP has been sent"));
            
            verify(otpRepository).save(any(Otp.class));
            verify(emailService).sendPasswordResetEmail(eq(email), eq(testUser.getFullName()), anyString(), anyString());
        }
        
        @Test
        @DisplayName("Should fail forgot password for non-existent user")
        void shouldFailForgotPasswordForNonExistentUser() {
            // Given
            String email = "nonexistent@example.com";
            
            when(userRepository.findByEmail(email)).thenReturn(Optional.empty());
            
            // When & Then
            BusinessException exception = assertThrows(BusinessException.class, () -> {
                authService.forgotPassword(email);
            });
            
            assertEquals(404, exception.getStatus());
            assertTrue(exception.getMessage().contains("not found"));
        }
    }
    
    @Nested
    @DisplayName("Reset Password Tests")
    class ResetPasswordTests {
        
        @Test
        @DisplayName("Should reset password successfully")
        void shouldResetPasswordSuccessfully() {
            // Given
            String email = "john@example.com";
            String otpCode = "123456";
            String newPassword = "NewPassword@123";
            String confirmPassword = "NewPassword@123";
            
            Otp otp = new Otp();
            otp.setCode(otpCode);
            otp.setOtpType(OtpType.FORGOT_PASSWORD);
            otp.setExpiresAt(LocalDateTime.now().plusMinutes(5));
            otp.setIsUsed(false);
            
            when(userService.validateUserFields(isNull(), isNull(), eq(newPassword), isNull(), isNull(), 
                isNull(), isNull(), isNull(), isNull())).thenReturn(Map.of());
            when(userRepository.findByEmail(email)).thenReturn(Optional.of(testUser));
            when(otpRepository.findFirstByEmailAndOtpTypeAndIsUsedOrderByCreatedAtDesc(email, OtpType.FORGOT_PASSWORD, false))
                .thenReturn(Optional.of(otp));
            when(passwordEncoder.encode(newPassword)).thenReturn("newHashedPassword");
            
            // When
            ApiResponse<Void> response = authService.resetPassword(email, otpCode, newPassword, confirmPassword);
            
            // Then
            assertNotNull(response);
            assertEquals(200, response.getStatus());
            assertTrue(otp.getIsUsed());
            assertEquals(0, testUser.getLoginfailCount());
            assertFalse(testUser.getIsLocked());
            
            verify(userRepository).save(testUser);
            verify(otpRepository).save(otp);
        }
        
        @Test
        @DisplayName("Should fail reset password with mismatched passwords")
        void shouldFailResetPasswordWithMismatchedPasswords() {
            // Given
            String email = "john@example.com";
            String otpCode = "123456";
            String newPassword = "NewPassword@123";
            String confirmPassword = "DifferentPassword@123";
            
            // When & Then
            BusinessException exception = assertThrows(BusinessException.class, () -> {
                authService.resetPassword(email, otpCode, newPassword, confirmPassword);
            });
            
            assertEquals(400, exception.getStatus());
            assertTrue(exception.getMessage().contains("do not match"));
        }
    }
    
    @Nested
    @DisplayName("Resend OTP Tests")
    class ResendOtpTests {
        
        @Test
        @DisplayName("Should resend OTP successfully")
        void shouldResendOtpSuccessfully() {
            // Given
            String email = "john@example.com";
            testUser.setIsActive(false);
            
            Otp lastOtp = new Otp();
            lastOtp.setCreatedAt(LocalDateTime.now().minusMinutes(2)); // 2 minutes ago (> 30 seconds)
            
            when(userRepository.findByEmail(email)).thenReturn(Optional.of(testUser));
            when(otpRepository.findByEmailAndOtpTypeOrderByCreatedAtDesc(email, OtpType.REGISTER))
                .thenReturn(List.of(lastOtp));
            when(otpRepository.save(any(Otp.class))).thenAnswer(invocation -> invocation.getArgument(0));
            doNothing().when(emailService).sendRegistrationEmail(any(), any(), any(), any());
            
            // When
            ApiResponse<String> response = authService.resendOTP(email, "REGISTER");
            
            // Then
            assertNotNull(response);
            assertEquals(200, response.getStatus());
            assertTrue(response.getMessage().contains("resent"));
            
            verify(otpRepository).save(any(Otp.class));
            verify(emailService).sendRegistrationEmail(eq(email), eq(testUser.getFullName()), anyString(), anyString());
        }
        
        @Test
        @DisplayName("Should fail resend OTP within cooldown period")
        void shouldFailResendOtpWithinCooldown() {
            // Given
            String email = "john@example.com";
            testUser.setIsActive(false);
            
            Otp lastOtp = new Otp();
            lastOtp.setCreatedAt(LocalDateTime.now().minusSeconds(10)); // 10 seconds ago (< 30 seconds)
            
            when(userRepository.findByEmail(email)).thenReturn(Optional.of(testUser));
            when(otpRepository.findByEmailAndOtpTypeOrderByCreatedAtDesc(email, OtpType.REGISTER))
                .thenReturn(List.of(lastOtp));
            
            // When & Then
            BusinessException exception = assertThrows(BusinessException.class, () -> {
                authService.resendOTP(email, "REGISTER");
            });
            
            assertEquals(429, exception.getStatus());
            assertTrue(exception.getMessage().contains("wait"));
        }
    }
    
    @Nested
    @DisplayName("Get Me Tests")
    class GetMeTests {
        
        @Test
        @DisplayName("Should get current user successfully")
        void shouldGetCurrentUserSuccessfully() {
            // Given
            String userId = "user1";
            
            when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
            when(roleRepository.findById(testUser.getRoleId())).thenReturn(Optional.of(testRole));
            when(privilegeRepository.findAllById(anyList())).thenReturn(List.of(testPrivilege));
            
            // When
            UserDTO response = authService.getMe(userId);
            
            // Then
            assertNotNull(response);
            assertEquals(testUser.getId(), response.getId());
            assertEquals("john@example.com", response.getEmail());
            assertEquals("John Doe", response.getFullName());
            assertNotNull(response.getRole());
            assertEquals("Admin", response.getRole().getName());
        }
        
        @Test
        @DisplayName("Should fail to get non-existent user")
        void shouldFailToGetNonExistentUser() {
            // Given
            String userId = "nonexistent";
            
            when(userRepository.findById(userId)).thenReturn(Optional.empty());
            
            // When & Then
            BusinessException exception = assertThrows(BusinessException.class, () -> {
                authService.getMe(userId);
            });
            
            assertEquals(404, exception.getStatus());
            assertEquals("User not found", exception.getMessage());
        }
    }
}
