package com.example.iam.service;

import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;

    /**
     * Send OTP (Register, Forgot Password, or Generic)
     */
    public void sendOTP(String toEmail, String otpCode, String otpType) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom("noreply@labmanagement.com");
            helper.setTo(toEmail);

            if ("REGISTER".equals(otpType)) {
                helper.setSubject("✅ Verify Your Email - Laboratory Management System");
                helper.setText(buildRegistrationEmailHtml(otpCode), true);
            } else if ("FORGOT_PASSWORD".equals(otpType)) {
                helper.setSubject("🔒 Password Reset Code - Laboratory Management System");
                helper.setText(buildPasswordResetEmailHtml(otpCode), true);
            } else {
                helper.setSubject("🔔 OTP Verification - Laboratory Management System");
                helper.setText(buildGenericEmailHtml(otpCode, otpType), true);
            }

            mailSender.send(message);
            log.info("OTP HTML email sent successfully to: {}", toEmail);

        } catch (Exception e) {
            log.error("Failed to send OTP email to: {}. Error: {}", toEmail, e.getMessage(), e);
            throw new RuntimeException("Failed to send OTP email: " + e.getMessage());
        }
    }

    /**
     * HTML for registration OTP
     */
    private String buildRegistrationEmailHtml(String otpCode) {
        return String.format("""
        <!DOCTYPE html>
        <html lang="en">
        <head>
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;600;700&display=swap" rel="stylesheet">
            <style>
                body { font-family: 'Inter', sans-serif; background: #f4f6f9; margin: 0; padding: 0; color: #333; }
                .container { max-width: 600px; margin: 40px auto; background: #fff; border-radius: 16px; box-shadow: 0 4px 20px rgba(0,0,0,0.05); overflow: hidden; }
                .header { background: linear-gradient(135deg, #1976d2, #2196f3); color: #fff; text-align: center; padding: 40px 20px; }
                .header h1 { font-size: 24px; margin: 0; }
                .content { padding: 40px 30px; }
                .content h2 { font-size: 20px; margin-bottom: 10px; color: #111; }
                .content p { font-size: 15px; line-height: 1.7; margin-bottom: 25px; }
                .otp-box { background: #e3f2fd; border: 2px dashed #1976d2; text-align: center; padding: 30px 0; border-radius: 10px; margin-bottom: 25px; }
                .otp-code { font-size: 36px; font-weight: 700; color: #1976d2; letter-spacing: 10px; font-family: 'Courier New', monospace; }
                .note { background: #fff3cd; padding: 15px 20px; border-left: 4px solid #ffc107; border-radius: 6px; font-size: 14px; color: #6b4f00; }
                .footer { background: #f9f9f9; text-align: center; font-size: 13px; padding: 20px; color: #777; }
                .footer strong { color: #444; }
            </style>
        </head>
        <body>
            <div class="container">
                <div class="header">
                    <h1>🔬 Laboratory Management System</h1>
                </div>
                <div class="content">
                    <h2>Email Verification</h2>
                    <p>Thank you for registering! Please enter the verification code below to complete your registration:</p>
                    <div class="otp-box">
                        <div class="otp-code">%s</div>
                    </div>
                    <div class="note">⏰ This code is valid for <strong>5 minutes</strong>. Please use it soon.</div>
                </div>
                <div class="footer">
                    <p><strong>Laboratory Management System</strong></p>
                    <p>This is an automated email, please do not reply.</p>
                    <p>© 2025 All rights reserved.</p>
                </div>
            </div>
        </body>
        </html>
        """, otpCode);
    }

    /**
     * HTML for password reset OTP
     */
    private String buildPasswordResetEmailHtml(String otpCode) {
        return String.format("""
        <!DOCTYPE html>
        <html lang="en">
        <head>
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;600;700&display=swap" rel="stylesheet">
            <style>
                body { font-family: 'Inter', sans-serif; background: #f4f6f9; margin: 0; padding: 0; color: #333; }
                .container { max-width: 600px; margin: 40px auto; background: #fff; border-radius: 16px; box-shadow: 0 4px 20px rgba(0,0,0,0.05); overflow: hidden; }
                .header { background: linear-gradient(135deg, #c62828, #ef5350); color: #fff; text-align: center; padding: 40px 20px; }
                .header h1 { font-size: 24px; margin: 0; }
                .content { padding: 40px 30px; }
                .content h2 { font-size: 20px; color: #111; margin-bottom: 10px; }
                .otp-box { background: #ffebee; border: 2px dashed #c62828; text-align: center; padding: 30px 0; border-radius: 10px; margin-bottom: 25px; }
                .otp-code { font-size: 36px; font-weight: 700; color: #c62828; letter-spacing: 10px; font-family: 'Courier New', monospace; }
                .note { background: #fff3e0; padding: 15px 20px; border-left: 4px solid #f57c00; border-radius: 6px; font-size: 14px; color: #7b3e00; }
                .footer { background: #f9f9f9; text-align: center; font-size: 13px; padding: 20px; color: #777; }
            </style>
        </head>
        <body>
            <div class="container">
                <div class="header"><h1>🔒 Password Reset</h1></div>
                <div class="content">
                    <h2>Reset Request</h2>
                    <p>We received a request to reset your password. Use the code below to continue:</p>
                    <div class="otp-box"><div class="otp-code">%s</div></div>
                    <div class="note">⏰ This code will expire in <strong>5 minutes</strong>.</div>
                </div>
                <div class="footer">
                    <p><strong>Laboratory Management System</strong></p>
                    <p>This is an automated email, please do not reply.</p>
                    <p>© 2025 All rights reserved.</p>
                </div>
            </div>
        </body>
        </html>
        """, otpCode);
    }

    /**
     * HTML for generic OTP
     */
    private String buildGenericEmailHtml(String otpCode, String otpType) {
        return String.format("""
        <!DOCTYPE html>
        <html lang="en">
        <head>
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;600;700&display=swap" rel="stylesheet">
            <style>
                body { font-family: 'Inter', sans-serif; background: #f4f6f9; margin: 0; padding: 0; color: #333; }
                .container { max-width: 600px; margin: 40px auto; background: #fff; border-radius: 16px; box-shadow: 0 4px 20px rgba(0,0,0,0.05); overflow: hidden; }
                .header { background: linear-gradient(135deg, #667eea, #764ba2); color: #fff; text-align: center; padding: 40px 20px; }
                .header h1 { margin: 0; font-size: 24px; }
                .content { padding: 40px 30px; }
                .otp-box { background: linear-gradient(135deg, #4facfe, #00f2fe); text-align: center; padding: 35px 0; border-radius: 10px; margin: 30px 0; color: white; }
                .otp-code { font-size: 38px; font-weight: 700; letter-spacing: 8px; font-family: 'Courier New', monospace; }
                .note { background: #fff8e1; padding: 15px 20px; border-left: 4px solid #ffc107; border-radius: 6px; font-size: 14px; color: #6b4f00; }
                .footer { background: #f9f9f9; text-align: center; font-size: 13px; padding: 20px; color: #777; }
            </style>
        </head>
        <body>
            <div class="container">
                <div class="header"><h1>🔔 %s Code</h1></div>
                <div class="content">
                    <p>Please use the OTP code below for <strong>%s</strong>:</p>
                    <div class="otp-box"><div class="otp-code">%s</div></div>
                    <div class="note">⏰ This code will expire in <strong>5 minutes</strong>.</div>
                </div>
                <div class="footer">
                    <p><strong>Laboratory Management System</strong></p>
                    <p>This is an automated email, please do not reply.</p>
                    <p>© 2025 All rights reserved.</p>
                </div>
            </div>
        </body>
        </html>
        """, otpType, otpType, otpCode);
    }

    /**
     * Send account creation notification
     */
    public void sendAccountCreationNotification(String toEmail, String fullName, String email, String temporaryPassword) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom("noreply@labmanagement.com");
            helper.setTo(toEmail);
            helper.setSubject("👋 Your Account Has Been Created - Laboratory Management System");
            helper.setText(buildAccountCreationEmailHtml(fullName, email, temporaryPassword), true);

            mailSender.send(message);
            log.info("Account creation notification sent successfully to: {}", toEmail);

        } catch (Exception e) {
            log.error("Failed to send account creation email to: {}. Error: {}", toEmail, e.getMessage(), e);
            throw new RuntimeException("Failed to send account creation email: " + e.getMessage());
        }
    }

    /**
     * HTML for account creation notification
     */
    private String buildAccountCreationEmailHtml(String fullName, String email, String temporaryPassword) {
        return String.format("""
        <!DOCTYPE html>
        <html lang="en">
        <head>
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;600;700&display=swap" rel="stylesheet">
            <style>
                body { font-family: 'Inter', sans-serif; background: #f4f6f9; margin: 0; padding: 0; color: #333; }
                .container { max-width: 600px; margin: 40px auto; background: #fff; border-radius: 16px; box-shadow: 0 4px 20px rgba(0,0,0,0.05); overflow: hidden; }
                .header { background: linear-gradient(135deg, #1976d2, #2196f3); color: #fff; text-align: center; padding: 40px 20px; }
                .header h1 { margin: 0; font-size: 24px; }
                .content { padding: 40px 30px; }
                .greeting { font-size: 16px; margin-bottom: 20px; }
                .credentials { background: #e3f2fd; border: 2px dashed #1976d2; border-radius: 10px; padding: 25px; margin: 25px 0; }
                .cred-item { display: flex; justify-content: space-between; margin-bottom: 10px; font-size: 16px; }
                .cred-label { color: #444; font-weight: 600; }
                .cred-value { font-family: 'Inter', sans-serif; font-size: 18px; font-weight: 700; color: #1565c0; }
                .note { background: #fff3e0; padding: 15px 20px; border-left: 4px solid #f57c00; border-radius: 6px; font-size: 14px; color: #7b3e00; }
                .footer { background: #f9f9f9; text-align: center; font-size: 13px; padding: 20px; color: #777; }
            </style>
        </head>
        <body>
            <div class="container">
                <div class="header"><h1>👋 Welcome to Laboratory Management System</h1></div>
                <div class="content">
                    <p class="greeting">Hello, <strong>%s</strong>!</p>
                    <p>Your account has been created successfully. Here are your login credentials:</p>
                    <div class="credentials">
                        <div class="cred-item"><span class="cred-label">Email:</span><span class="cred-value">%s</span></div>
                        <div class="cred-item"><span class="cred-label">Temporary Password:</span><span class="cred-value">%s</span></div>
                    </div>
                    <div class="note">⚠️ Please log in and change your password immediately for security reasons.</div>
                </div>
                <div class="footer">
                    <p><strong>Laboratory Management System</strong></p>
                    <p>This is an automated email, please do not reply.</p>
                    <p>© 2025 All rights reserved.</p>
                </div>
            </div>
        </body>
        </html>
        """, fullName, email, temporaryPassword);
    }
}
