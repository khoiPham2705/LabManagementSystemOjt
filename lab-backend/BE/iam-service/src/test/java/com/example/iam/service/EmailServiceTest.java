package com.example.iam.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.util.ReflectionTestUtils;

import jakarta.mail.MessagingException;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class EmailServiceTest {

    @Mock
    private JavaMailSender mailSender;

    @InjectMocks
    private EmailService emailService;

    private MimeMessage mimeMessage;

    @BeforeEach
    void setUp() {
        // Set the frontendUrl using ReflectionTestUtils
        ReflectionTestUtils.setField(emailService, "frontendUrl", "http://localhost:5173");
        
        // Create a mock MimeMessage
        mimeMessage = new MimeMessage((Session) null);
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);
    }

    @Test
    void shouldSendAccountCreationEmailSuccessfully() {
        // Arrange
        String toEmail = "newuser@example.com";
        String fullName = "John Doe";
        String email = "newuser@example.com";
        String temporaryPassword = "TempPass123!";

        // Act
        emailService.sendAccountCreationEmail(toEmail, fullName, email, temporaryPassword);

        // Assert
        verify(mailSender).createMimeMessage();
        verify(mailSender).send(any(MimeMessage.class));
    }

    @Test
    void shouldThrowExceptionWhenAccountCreationEmailFails() {
        // Arrange
        String toEmail = "invalid@example.com";
        String fullName = "John Doe";
        String email = "invalid@example.com";
        String temporaryPassword = "TempPass123!";

        doThrow(new RuntimeException("Mail server error")).when(mailSender).send(any(MimeMessage.class));

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            emailService.sendAccountCreationEmail(toEmail, fullName, email, temporaryPassword);
        });

        assertTrue(exception.getMessage().contains("Failed to send account creation email"));
        verify(mailSender).createMimeMessage();
        verify(mailSender).send(any(MimeMessage.class));
    }

    @Test
    void shouldSendRegistrationEmailSuccessfully() {
        // Arrange
        String toEmail = "user@example.com";
        String fullName = "Jane Smith";
        String otpCode = "123456";
        String verificationToken = "token123";

        // Act
        emailService.sendRegistrationEmail(toEmail, fullName, otpCode, verificationToken);

        // Assert
        verify(mailSender).createMimeMessage();
        verify(mailSender).send(any(MimeMessage.class));
    }

    @Test
    void shouldThrowExceptionWhenRegistrationEmailFails() {
        // Arrange
        String toEmail = "user@example.com";
        String fullName = "Jane Smith";
        String otpCode = "123456";
        String verificationToken = "token123";

        doThrow(new RuntimeException("Mail server error")).when(mailSender).send(any(MimeMessage.class));

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            emailService.sendRegistrationEmail(toEmail, fullName, otpCode, verificationToken);
        });

        assertTrue(exception.getMessage().contains("Failed to send registration email"));
        verify(mailSender).createMimeMessage();
        verify(mailSender).send(any(MimeMessage.class));
    }

    @Test
    void shouldSendPasswordResetEmailSuccessfully() {
        // Arrange
        String toEmail = "user@example.com";
        String fullName = "Bob Johnson";
        String otpCode = "654321";
        String verificationToken = "reset-token456";

        // Act
        emailService.sendPasswordResetEmail(toEmail, fullName, otpCode, verificationToken);

        // Assert
        verify(mailSender).createMimeMessage();
        verify(mailSender).send(any(MimeMessage.class));
    }

    @Test
    void shouldThrowExceptionWhenPasswordResetEmailFails() {
        // Arrange
        String toEmail = "user@example.com";
        String fullName = "Bob Johnson";
        String otpCode = "654321";
        String verificationToken = "reset-token456";

        doThrow(new RuntimeException("Mail server error")).when(mailSender).send(any(MimeMessage.class));

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            emailService.sendPasswordResetEmail(toEmail, fullName, otpCode, verificationToken);
        });

        assertTrue(exception.getMessage().contains("Failed to send password reset email"));
        verify(mailSender).createMimeMessage();
        verify(mailSender).send(any(MimeMessage.class));
    }
}
