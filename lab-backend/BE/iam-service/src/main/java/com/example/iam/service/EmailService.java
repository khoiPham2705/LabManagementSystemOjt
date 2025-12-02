package com.example.iam.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Email Service - Handles all email sending for IAM
 * 3 main types:
 * 1. Account Creation - Admin creates user (email + temporary password)
 * 2. Registration - User self-registration (OTP + verification link)
 * 3. Password Reset - Forgot password (OTP + reset link)
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;
    
    @Value("${app.frontend-url:https://fsa-labm.vercel.app}")
    private String frontendUrl;

    /**
     * 1. Send account creation email (Admin creates user)
     * No OTP needed - just notification with temporary password
     */
    public void sendAccountCreationEmail(String toEmail, String fullName, String email, String temporaryPassword) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom("noreply@labmanagement.com");
            helper.setTo(toEmail);
            helper.setSubject("👋 Your Account Has Been Created - Laboratory Management System");
            helper.setText(buildAccountCreationHtml(fullName, email, temporaryPassword), true);

            mailSender.send(message);
            log.info("Account creation email sent successfully to: {}", toEmail);

        } catch (Exception e) {
            log.error("Failed to send account creation email to: {}. Error: {}", toEmail, e.getMessage(), e);
            throw new RuntimeException("Failed to send account creation email: " + e.getMessage());
        }
    }
    
    /**
     * 2. Send registration email (User self-registration)
     * Includes both OTP code and clickable verification link
     */
    public void sendRegistrationEmail(String toEmail, String fullName, String otpCode, String verificationToken) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            String verificationLink = frontendUrl + "/verify-email?token=" + verificationToken;
            
            helper.setFrom("noreply@labmanagement.com");
            helper.setTo(toEmail);
            helper.setSubject("✅ Verify Your Email - Laboratory Management System");
            helper.setText(buildRegistrationHtml(fullName, otpCode, verificationLink), true);

            mailSender.send(message);
            log.info("Registration email sent successfully to: {} (with OTP and verification link)", toEmail);

        } catch (Exception e) {
            log.error("Failed to send registration email to: {}. Error: {}", toEmail, e.getMessage(), e);
            throw new RuntimeException("Failed to send registration email: " + e.getMessage());
        }
    }
    
    /**
     * 3. Send password reset email (Forgot password)
     * Includes both OTP code and clickable reset link
     */
    public void sendPasswordResetEmail(String toEmail, String fullName, String otpCode, String verificationToken) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            String resetLink = frontendUrl + "/reset-password?token=" + verificationToken;
            
            helper.setFrom("noreply@labmanagement.com");
            helper.setTo(toEmail);
            helper.setSubject("🔒 Password Reset - Laboratory Management System");
            helper.setText(buildPasswordResetHtml(fullName, otpCode, resetLink), true);

            mailSender.send(message);
            log.info("Password reset email sent successfully to: {} (with OTP and reset link)", toEmail);

        } catch (Exception e) {
            log.error("Failed to send password reset email to: {}. Error: {}", toEmail, e.getMessage(), e);
            throw new RuntimeException("Failed to send password reset email: " + e.getMessage());
        }
    }

    // ====================== HTML TEMPLATES ======================
    
    /**
     * Common HTML styles for all emails
     */
    private String getCommonStyles() {
        return """
            body { font-family: 'Inter', 'Segoe UI', sans-serif; background: #f4f6f9; margin: 0; padding: 0; color: #333; }
            .container { max-width: 600px; margin: 40px auto; background: #fff; border-radius: 16px; box-shadow: 0 4px 20px rgba(0,0,0,0.05); overflow: hidden; }
            .header { color: #fff; text-align: center; padding: 40px 20px; }
            .header h1 { font-size: 24px; margin: 0; font-weight: 600; }
            .content { padding: 40px 30px; }
            .content h2 { font-size: 20px; margin-bottom: 10px; color: #111; }
            .content p { font-size: 15px; line-height: 1.7; margin-bottom: 20px; color: #555; }
            .btn { display: inline-block; padding: 15px 40px; color: #fff; text-decoration: none; border-radius: 8px; font-weight: 600; margin: 20px 0; text-align: center; }
            .otp-box { text-align: center; padding: 30px; border-radius: 10px; margin: 25px 0; }
            .otp-code { font-size: 36px; font-weight: 700; letter-spacing: 10px; font-family: 'Courier New', monospace; }
            .note { padding: 15px 20px; border-left: 4px solid; border-radius: 6px; font-size: 14px; margin-top: 25px; }
            .footer { background: #f9f9f9; text-align: center; font-size: 13px; padding: 20px; color: #777; }
            .cred-box { background: #e3f2fd; border: 2px dashed #1976d2; border-radius: 10px; padding: 25px; margin: 25px 0; }
            .cred-item { display: flex; justify-content: space-between; margin-bottom: 12px; font-size: 15px; }
            .cred-label { color: #555; font-weight: 600; }
            .cred-value { font-family: 'Courier New', monospace; font-size: 16px; font-weight: 700; color: #1565c0; }
            """;
    }
    
    /**
     * 1. HTML template for account creation (admin creates user)
     */
    private String buildAccountCreationHtml(String fullName, String email, String temporaryPassword) {
        return String.format("""
        <!DOCTYPE html>
        <html lang="en">
        <head>
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <style>%s</style>
        </head>
        <body>
            <div class="container">
                <div class="header" style="background: linear-gradient(135deg, #1976d2, #2196f3);">
                    <h1>👋 Welcome to Laboratory Management System</h1>
                </div>
                <div class="content">
                    <h2>Hello, %s!</h2>
                    <p>Your account has been created successfully by the administrator. Here are your login credentials:</p>
                    <div class="cred-box">
                        <div class="cred-item">
                            <span class="cred-label">Email:</span>
                            <span class="cred-value">%s</span>
                        </div>
                        <div class="cred-item">
                            <span class="cred-label">Temporary Password:</span>
                            <span class="cred-value">%s</span>
                        </div>
                    </div>
                    <div class="note" style="background: #fff3e0; border-color: #f57c00; color: #7b3e00;">
                        ⚠️ <strong>Important:</strong> Please log in and change your password immediately for security reasons.
                    </div>
                </div>
                <div class="footer">
                    <p><strong>Laboratory Management System</strong></p>
                    <p>This is an automated email, please do not reply.</p>
                </div>
            </div>
        </body>
        </html>
        """, getCommonStyles(), fullName, email, temporaryPassword);
    }
    
    /**
     * 2. HTML template for user registration (with OTP + verification link)
     */
    private String buildRegistrationHtml(String fullName, String otpCode, String verificationLink) {
        return String.format("""
        <!DOCTYPE html>
        <html lang="en">
        <head>
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <style>%s</style>
        </head>
        <body>
            <div class="container">
                <div class="header" style="background: linear-gradient(135deg, #1976d2, #2196f3);">
                    <h1>✅ Email Verification</h1>
                </div>
                <div class="content">
                    <h2>Welcome, %s!</h2>
                    <p>Thank you for registering! Please verify your email to complete your registration.</p>
                    
                    <p><strong>Option 1: Click the button below</strong></p>
                    <div style="text-align: center;">
                        <a href="%s" class="btn" style="background: linear-gradient(135deg, #1976d2, #2196f3);">
                            ✅ Verify Email Now
                        </a>
                    </div>
                    
                    <p style="margin-top: 30px;"><strong>Option 2: Enter this OTP code</strong></p>
                    <div class="otp-box" style="background: #e3f2fd; border: 2px dashed #1976d2;">
                        <div class="otp-code" style="color: #1976d2;">%s</div>
                    </div>
                    
                    <div class="note" style="background: #fff3cd; border-color: #ffc107; color: #6b4f00;">
                        ⏰ The verification link is valid for <strong>24 hours</strong>. The OTP code expires in <strong>5 minutes</strong>.
                    </div>
                </div>
                <div class="footer">
                    <p><strong>Laboratory Management System</strong></p>
                    <p>This is an automated email, please do not reply.</p>
                </div>
            </div>
        </body>
        </html>
        """, getCommonStyles(), fullName, verificationLink, otpCode);
    }
    
    /**
     * 3. HTML template for password reset (with OTP + reset link)
     */
    private String buildPasswordResetHtml(String fullName, String otpCode, String resetLink) {
        return String.format("""
        <!DOCTYPE html>
        <html lang="en">
        <head>
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <style>%s</style>
        </head>
        <body>
            <div class="container">
                <div class="header" style="background: linear-gradient(135deg, #c62828, #ef5350);">
                    <h1>🔒 Password Reset</h1>
                </div>
                <div class="content">
                    <h2>Hello, %s!</h2>
                    <p>We received a request to reset your password.</p>
                    
                    <p><strong>Option 1: Click the button below</strong></p>
                    <div style="text-align: center;">
                        <a href="%s" class="btn" style="background: linear-gradient(135deg, #c62828, #ef5350);">
                            🔓 Reset Password Now
                        </a>
                    </div>
                    
                    <p style="margin-top: 30px;"><strong>Option 2: Enter this OTP code</strong></p>
                    <div class="otp-box" style="background: #ffebee; border: 2px dashed #c62828;">
                        <div class="otp-code" style="color: #c62828;">%s</div>
                    </div>
                    
                    <div class="note" style="background: #fff3e0; border-color: #f57c00; color: #7b3e00;">
                        ⏰ The reset link is valid for <strong>24 hours</strong>. The OTP code expires in <strong>5 minutes</strong>.
                        <br><br>
                        If you didn't request this, please ignore this email and your password will remain unchanged.
                    </div>
                </div>
                <div class="footer">
                    <p><strong>Laboratory Management System</strong></p>
                    <p>This is an automated email, please do not reply.</p>
                </div>
            </div>
        </body>
        </html>
        """, getCommonStyles(), fullName, resetLink, otpCode);
    }
}
