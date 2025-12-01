package com.example.iam.service;

import com.example.iam.exception.BusinessException;
import com.example.iam.model.Otp;
import com.example.iam.model.Otp.OtpType;
import com.example.iam.model.User;
import com.example.iam.repository.OtpRepository;
import com.example.iam.repository.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class EmailVerificationServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private OtpRepository otpRepository;

    @Mock
    private EmailService emailService;

    @Mock
    private AuditLogService auditLogService;

    @InjectMocks
    private EmailVerificationService emailVerificationService;

    private User testUser;
    private Otp testOtp;

    @BeforeEach
    void setUp() {
        // Set frontendUrl
        ReflectionTestUtils.setField(emailVerificationService, "frontendUrl", "http://localhost:5173");

        // Setup test user
        testUser = new User();
        testUser.setId("user123");
        testUser.setEmail("test@example.com");
        testUser.setFullName("Test User");
        testUser.setIsActive(false);

        // Setup test OTP
        testOtp = new Otp();
        testOtp.setUserId(testUser.getId());
        testOtp.setEmail(testUser.getEmail());
        testOtp.setCode("123456");
        testOtp.setOtpType(OtpType.REGISTER);
        testOtp.setExpiresAt(LocalDateTime.now().plusMinutes(5));
        testOtp.setIsUsed(false);
        testOtp.setVerificationToken("test-token");
        testOtp.setTokenExpiresAt(LocalDateTime.now().plusHours(24));
    }

    @Test
    void shouldGenerateAndSendOTPForRegistration() {
        // Arrange
        when(otpRepository.save(any(Otp.class))).thenAnswer(invocation -> invocation.getArgument(0));
        doNothing().when(emailService).sendRegistrationEmail(anyString(), anyString(), anyString(), anyString());

        // Act
        Otp result = emailVerificationService.generateAndSendOTP(testUser, OtpType.REGISTER);

        // Assert
        assertNotNull(result);
        assertEquals(testUser.getId(), result.getUserId());
        assertEquals(testUser.getEmail(), result.getEmail());
        assertEquals(OtpType.REGISTER, result.getOtpType());
        assertFalse(result.getIsUsed());
        assertNotNull(result.getCode());
        assertEquals(6, result.getCode().length());
        verify(otpRepository).save(any(Otp.class));
        verify(emailService).sendRegistrationEmail(eq(testUser.getEmail()), eq(testUser.getFullName()), anyString(), anyString());
    }

    @Test
    void shouldGenerateAndSendOTPForPasswordReset() {
        // Arrange
        when(otpRepository.save(any(Otp.class))).thenAnswer(invocation -> invocation.getArgument(0));
        doNothing().when(emailService).sendPasswordResetEmail(anyString(), anyString(), anyString(), anyString());

        // Act
        Otp result = emailVerificationService.generateAndSendOTP(testUser, OtpType.FORGOT_PASSWORD);

        // Assert
        assertNotNull(result);
        assertEquals(testUser.getId(), result.getUserId());
        assertEquals(testUser.getEmail(), result.getEmail());
        assertEquals(OtpType.FORGOT_PASSWORD, result.getOtpType());
        assertFalse(result.getIsUsed());
        verify(otpRepository).save(any(Otp.class));
        verify(emailService).sendPasswordResetEmail(eq(testUser.getEmail()), eq(testUser.getFullName()), anyString(), anyString());
    }

    @Test
    void shouldVerifyOTPCodeSuccessfully() {
        // Arrange
        when(userRepository.findByEmail(testUser.getEmail())).thenReturn(Optional.of(testUser));
        when(otpRepository.findFirstByEmailAndOtpTypeAndIsUsedOrderByCreatedAtDesc(testUser.getEmail(), OtpType.REGISTER, false))
            .thenReturn(Optional.of(testOtp));
        when(otpRepository.save(any(Otp.class))).thenReturn(testOtp);

        // Act
        User result = emailVerificationService.verifyOTPCode(testUser.getEmail(), "123456", OtpType.REGISTER);

        // Assert
        assertNotNull(result);
        assertEquals(testUser.getEmail(), result.getEmail());
        verify(userRepository).findByEmail(testUser.getEmail());
        verify(otpRepository).findFirstByEmailAndOtpTypeAndIsUsedOrderByCreatedAtDesc(testUser.getEmail(), OtpType.REGISTER, false);
        verify(otpRepository).save(argThat(otp -> otp.getIsUsed()));
    }

    @Test
    void shouldThrowExceptionWhenOTPCodeIsInvalid() {
        // Arrange
        when(userRepository.findByEmail(testUser.getEmail())).thenReturn(Optional.of(testUser));
        when(otpRepository.findFirstByEmailAndOtpTypeAndIsUsedOrderByCreatedAtDesc(testUser.getEmail(), OtpType.REGISTER, false))
            .thenReturn(Optional.of(testOtp));

        // Act & Assert
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            emailVerificationService.verifyOTPCode(testUser.getEmail(), "999999", OtpType.REGISTER);
        });

        assertEquals(400, exception.getStatus());
        assertEquals("Invalid OTP code", exception.getMessage());
        verify(otpRepository, never()).save(any(Otp.class));
    }

    @Test
    void shouldThrowExceptionWhenOTPIsExpired() {
        // Arrange
        testOtp.setExpiresAt(LocalDateTime.now().minusMinutes(10)); // Expired OTP
        when(userRepository.findByEmail(testUser.getEmail())).thenReturn(Optional.of(testUser));
        when(otpRepository.findFirstByEmailAndOtpTypeAndIsUsedOrderByCreatedAtDesc(testUser.getEmail(), OtpType.REGISTER, false))
            .thenReturn(Optional.of(testOtp));

        // Act & Assert
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            emailVerificationService.verifyOTPCode(testUser.getEmail(), "123456", OtpType.REGISTER);
        });

        assertEquals(400, exception.getStatus());
        assertTrue(exception.getMessage().contains("expired"));
        verify(otpRepository, never()).save(any(Otp.class));
    }

    @Test
    void shouldThrowExceptionWhenUserNotFoundForOTPVerification() {
        // Arrange
        when(userRepository.findByEmail(testUser.getEmail())).thenReturn(Optional.empty());

        // Act & Assert
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            emailVerificationService.verifyOTPCode(testUser.getEmail(), "123456", OtpType.REGISTER);
        });

        assertEquals(404, exception.getStatus());
        assertEquals("User not found", exception.getMessage());
    }

    @Test
    void shouldVerifyTokenSuccessfully() {
        // Arrange
        when(otpRepository.findByVerificationTokenAndOtpType("test-token", OtpType.REGISTER))
            .thenReturn(Optional.of(testOtp));
        when(userRepository.findById(testUser.getId())).thenReturn(Optional.of(testUser));
        when(otpRepository.save(any(Otp.class))).thenReturn(testOtp);

        // Act
        User result = emailVerificationService.verifyToken("test-token", OtpType.REGISTER);

        // Assert
        assertNotNull(result);
        assertEquals(testUser.getEmail(), result.getEmail());
        verify(otpRepository).findByVerificationTokenAndOtpType("test-token", OtpType.REGISTER);
        verify(userRepository).findById(testUser.getId());
        verify(otpRepository).save(argThat(otp -> otp.getIsUsed()));
    }

    @Test
    void shouldThrowExceptionWhenTokenIsExpired() {
        // Arrange
        testOtp.setTokenExpiresAt(LocalDateTime.now().minusHours(1)); // Expired token
        when(otpRepository.findByVerificationTokenAndOtpType("test-token", OtpType.REGISTER))
            .thenReturn(Optional.of(testOtp));

        // Act & Assert
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            emailVerificationService.verifyToken("test-token", OtpType.REGISTER);
        });

        assertEquals(400, exception.getStatus());
        assertTrue(exception.getMessage().contains("expired"));
        verify(otpRepository, never()).save(any(Otp.class));
    }

    @Test
    void shouldThrowExceptionWhenTokenIsAlreadyUsed() {
        // Arrange
        testOtp.setIsUsed(true);
        when(otpRepository.findByVerificationTokenAndOtpType("test-token", OtpType.REGISTER))
            .thenReturn(Optional.of(testOtp));

        // Act & Assert
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            emailVerificationService.verifyToken("test-token", OtpType.REGISTER);
        });

        assertEquals(400, exception.getStatus());
        assertTrue(exception.getMessage().contains("already been used"));
        verify(otpRepository, never()).save(any(Otp.class));
    }

    @Test
    void shouldThrowExceptionWhenTokenNotFound() {
        // Arrange
        when(otpRepository.findByVerificationTokenAndOtpType("invalid-token", OtpType.REGISTER))
            .thenReturn(Optional.empty());

        // Act & Assert
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            emailVerificationService.verifyToken("invalid-token", OtpType.REGISTER);
        });

        assertEquals(404, exception.getStatus());
        assertTrue(exception.getMessage().contains("Invalid or expired"));
    }

    @Test
    void shouldResendOTPSuccessfully() {
        // Arrange
        when(userRepository.findByEmail(testUser.getEmail())).thenReturn(Optional.of(testUser));
        when(otpRepository.save(any(Otp.class))).thenAnswer(invocation -> invocation.getArgument(0));
        doNothing().when(emailService).sendRegistrationEmail(anyString(), anyString(), anyString(), anyString());

        // Act
        emailVerificationService.resendOTP(testUser.getEmail(), OtpType.REGISTER);

        // Assert
        verify(userRepository).findByEmail(testUser.getEmail());
        verify(otpRepository).save(any(Otp.class));
        verify(emailService).sendRegistrationEmail(eq(testUser.getEmail()), eq(testUser.getFullName()), anyString(), anyString());
    }

    @Test
    void shouldThrowExceptionWhenUserNotFoundForResendOTP() {
        // Arrange
        when(userRepository.findByEmail(testUser.getEmail())).thenReturn(Optional.empty());

        // Act & Assert
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            emailVerificationService.resendOTP(testUser.getEmail(), OtpType.REGISTER);
        });

        assertEquals(404, exception.getStatus());
        assertEquals("User not found", exception.getMessage());
    }
}
