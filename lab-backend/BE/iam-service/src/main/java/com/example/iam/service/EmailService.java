package com.example.iam.service;

import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Email Service
 * Handles sending HTML emails for OTP verification, password reset, etc.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {
    
    private final JavaMailSender mailSender;
    
    /**
     * Send OTP code via HTML email
     * @param toEmail Recipient email address
     * @param otpCode 6-digit OTP code
     * @param otpType Type of OTP (for email subject/content)
     */
    public void sendOTP(String toEmail, String otpCode, String otpType) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setFrom("noreply@labmanagement.com");
            helper.setTo(toEmail);
            
            // Customize subject and content based on OTP type
            if("REGISTER".equals(otpType)) {
                helper.setSubject("Verify Your Registration - Laboratory Management System");
                helper.setText(buildRegistrationEmailHtml(otpCode), true);
            } else if ("FORGOT_PASSWORD".equals(otpType)) {
                helper.setSubject("Password Reset OTP - Laboratory Management System");
                helper.setText(buildPasswordResetEmailHtml(otpCode), true);
            } else {
                helper.setSubject("OTP Verification - Laboratory Management System");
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
     * Build HTML email content for registration OTP
     */
    private String buildRegistrationEmailHtml(String otpCode) {
        return String.format("""
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <style>
                    body {
                        margin: 0;
                        padding: 0;
                        font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
                        background-color: #f5f5f5;
                    }
                    .email-container {
                        max-width: 600px;
                        margin: 40px auto;
                        background-color: #ffffff;
                        border: 1px solid #e0e0e0;
                    }
                    .header {
                        background-color: #2c3e50;
                        padding: 30px;
                        text-align: center;
                    }
                    .header h1 {
                        margin: 0;
                        font-size: 24px;
                        font-weight: 600;
                        color: #ffffff;
                        letter-spacing: 0.5px;
                    }
                    .content {
                        padding: 40px 40px 30px;
                    }
                    .title {
                        font-size: 20px;
                        color: #1a1a1a;
                        font-weight: 600;
                        margin: 0 0 20px 0;
                    }
                    .message {
                        font-size: 15px;
                        color: #4a4a4a;
                        line-height: 1.6;
                        margin-bottom: 30px;
                    }
                    .otp-container {
                        background-color: #f8f9fa;
                        border: 2px solid #2c3e50;
                        padding: 30px;
                        text-align: center;
                        margin: 30px 0;
                    }
                    .otp-label {
                        color: #6c757d;
                        font-size: 13px;
                        font-weight: 500;
                        text-transform: uppercase;
                        letter-spacing: 1px;
                        margin-bottom: 15px;
                    }
                    .otp-code {
                        font-size: 36px;
                        font-weight: 700;
                        color: #2c3e50;
                        letter-spacing: 10px;
                        font-family: 'Courier New', Courier, monospace;
                        margin: 10px 0;
                    }
                    .info-box {
                        background-color: #fff8e1;
                        border-left: 3px solid #ffa726;
                        padding: 15px 20px;
                        margin: 25px 0;
                        font-size: 14px;
                        color: #5d4037;
                    }
                    .info-box strong {
                        color: #e65100;
                    }
                    .security-note {
                        font-size: 13px;
                        color: #757575;
                        line-height: 1.5;
                        margin-top: 25px;
                        padding-top: 20px;
                        border-top: 1px solid #e0e0e0;
                    }
                    .footer {
                        background-color: #fafafa;
                        padding: 25px;
                        text-align: center;
                        border-top: 1px solid #e0e0e0;
                    }
                    .footer p {
                        margin: 5px 0;
                        color: #9e9e9e;
                        font-size: 13px;
                    }
                    .footer .company-name {
                        font-weight: 600;
                        color: #616161;
                    }
                </style>
            </head>
            <body>
                <div class="email-container">
                    <div class="header">
                        <h1>Laboratory Management System</h1>
                    </div>
                    
                    <div class="content">
                        <p class="title">Email Verification</p>
                        
                        <p class="message">
                            Thank you for registering. To complete your registration and verify your email address, 
                            please enter the verification code below:
                        </p>
                        
                        <div class="otp-container">
                            <div class="otp-label">Verification Code</div>
                            <div class="otp-code">%s</div>
                        </div>
                        
                        <div class="info-box">
                            <strong>Valid for 5 minutes.</strong> Please enter this code to complete your registration.
                        </div>
                        
                        <div class="security-note">
                            If you did not request this code, please ignore this email. 
                            Your account security is important to us.
                        </div>
                    </div>
                    
                    <div class="footer">
                        <p class="company-name">Laboratory Management System</p>
                        <p>This is an automated message, please do not reply.</p>
                        <p>&copy; 2025 All rights reserved.</p>
                    </div>
                </div>
            </body>
            </html>
            """, otpCode);
    }
    
    /**
     * Build HTML email content for password reset OTP
     */
    private String buildPasswordResetEmailHtml(String otpCode) {
        return String.format("""
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <style>
                    body {
                        margin: 0;
                        padding: 0;
                        font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
                        background-color: #f5f5f5;
                    }
                    .email-container {
                        max-width: 600px;
                        margin: 40px auto;
                        background-color: #ffffff;
                        border: 1px solid #e0e0e0;
                    }
                    .header {
                        background-color: #c62828;
                        padding: 30px;
                        text-align: center;
                    }
                    .header h1 {
                        margin: 0;
                        font-size: 24px;
                        font-weight: 600;
                        color: #ffffff;
                        letter-spacing: 0.5px;
                    }
                    .content {
                        padding: 40px 40px 30px;
                    }
                    .title {
                        font-size: 20px;
                        color: #1a1a1a;
                        font-weight: 600;
                        margin: 0 0 20px 0;
                    }
                    .message {
                        font-size: 15px;
                        color: #4a4a4a;
                        line-height: 1.6;
                        margin-bottom: 30px;
                    }
                    .otp-container {
                        background-color: #f8f9fa;
                        border: 2px solid #c62828;
                        padding: 30px;
                        text-align: center;
                        margin: 30px 0;
                    }
                    .otp-label {
                        color: #6c757d;
                        font-size: 13px;
                        font-weight: 500;
                        text-transform: uppercase;
                        letter-spacing: 1px;
                        margin-bottom: 15px;
                    }
                    .otp-code {
                        font-size: 36px;
                        font-weight: 700;
                        color: #c62828;
                        letter-spacing: 10px;
                        font-family: 'Courier New', Courier, monospace;
                        margin: 10px 0;
                    }
                    .info-box {
                        background-color: #ffebee;
                        border-left: 3px solid #c62828;
                        padding: 15px 20px;
                        margin: 25px 0;
                        font-size: 14px;
                        color: #5d4037;
                    }
                    .info-box strong {
                        color: #c62828;
                    }
                    .security-note {
                        font-size: 13px;
                        color: #757575;
                        line-height: 1.5;
                        margin-top: 25px;
                        padding-top: 20px;
                        border-top: 1px solid #e0e0e0;
                    }
                    .footer {
                        background-color: #fafafa;
                        padding: 25px;
                        text-align: center;
                        border-top: 1px solid #e0e0e0;
                    }
                    .footer p {
                        margin: 5px 0;
                        color: #9e9e9e;
                        font-size: 13px;
                    }
                    .footer .company-name {
                        font-weight: 600;
                        color: #616161;
                    }
                </style>
            </head>
            <body>
                <div class="email-container">
                    <div class="header">
                        <h1>Laboratory Management System</h1>
                    </div>
                    
                    <div class="content">
                        <p class="title">Password Reset Request</p>
                        
                        <p class="message">
                            We received a request to reset your password. 
                            To proceed with resetting your password, please enter the code below:
                        </p>
                        
                        <div class="otp-container">
                            <div class="otp-label">Reset Code</div>
                            <div class="otp-code">%s</div>
                        </div>
                        
                        <div class="info-box">
                            <strong>Valid for 5 minutes.</strong> Use this code to reset your password.
                        </div>
                        
                        <div class="security-note">
                            If you did not request a password reset, please ignore this email. 
                            Consider changing your password if you suspect unauthorized access to your account.
                        </div>
                    </div>
                    
                    <div class="footer">
                        <p class="company-name">Laboratory Management System</p>
                        <p>This is an automated message, please do not reply.</p>
                        <p>&copy; 2025 All rights reserved.</p>
                    </div>
                </div>
            </body>
            </html>
            """, otpCode);
    }
    
    /**
     * Build generic HTML email content for other OTP types
     */
    private String buildGenericEmailHtml(String otpCode, String otpType) {
        return String.format("""
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <style>
                    body {
                        margin: 0;
                        padding: 0;
                        font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
                        background-color: #f4f7fa;
                    }
                    .email-container {
                        max-width: 600px;
                        margin: 40px auto;
                        background-color: #ffffff;
                        border-radius: 12px;
                        overflow: hidden;
                        box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
                    }
                    .header {
                        background: linear-gradient(135deg, #667eea 0%%, #764ba2 100%%);
                        padding: 40px 30px;
                        text-align: center;
                        color: white;
                    }
                    .header h1 {
                        margin: 0;
                        font-size: 28px;
                        font-weight: 600;
                    }
                    .header p {
                        margin: 10px 0 0 0;
                        font-size: 16px;
                        opacity: 0.9;
                    }
                    .content {
                        padding: 40px 30px;
                    }
                    .greeting {
                        font-size: 18px;
                        color: #333;
                        margin-bottom: 20px;
                    }
                    .message {
                        font-size: 15px;
                        color: #555;
                        line-height: 1.6;
                        margin-bottom: 30px;
                    }
                    .otp-container {
                        background: linear-gradient(135deg, #4facfe 0%%, #00f2fe 100%%);
                        border-radius: 10px;
                        padding: 30px;
                        text-align: center;
                        margin: 30px 0;
                    }
                    .otp-label {
                        color: white;
                        font-size: 14px;
                        font-weight: 500;
                        text-transform: uppercase;
                        letter-spacing: 1px;
                        margin-bottom: 15px;
                    }
                    .otp-code {
                        font-size: 42px;
                        font-weight: bold;
                        color: white;
                        letter-spacing: 8px;
                        font-family: 'Courier New', monospace;
                        text-shadow: 2px 2px 4px rgba(0,0,0,0.2);
                    }
                    .expiry-notice {
                        background-color: #fff3cd;
                        border-left: 4px solid #ffc107;
                        padding: 15px 20px;
                        margin: 25px 0;
                        border-radius: 4px;
                    }
                    .expiry-notice p {
                        margin: 0;
                        color: #856404;
                        font-size: 14px;
                    }
                    .footer {
                        background-color: #f8f9fa;
                        padding: 30px;
                        text-align: center;
                        border-top: 1px solid #e9ecef;
                    }
                    .footer p {
                        margin: 5px 0;
                        color: #6c757d;
                        font-size: 14px;
                    }
                    .footer .company-name {
                        font-weight: 600;
                        color: #495057;
                    }
                </style>
            </head>
            <body>
                <div class="email-container">
                    <div class="header">
                        <h1>🔔 OTP Verification</h1>
                        <p>Laboratory Management System</p>
                    </div>
                    
                    <div class="content">
                        <div class="greeting">
                            Hello! 👋
                        </div>
                        
                        <div class="message">
                            Please use the following OTP code for <strong>%s</strong>:
                        </div>
                        
                        <div class="otp-container">
                            <div class="otp-label">Verification Code</div>
                            <div class="otp-code">%s</div>
                        </div>
                        
                        <div class="expiry-notice">
                            <p><strong>⏰ Important:</strong> This code will expire in <strong>5 minutes</strong>.</p>
                        </div>
                    </div>
                    
                    <div class="footer">
                        <p class="company-name">Laboratory Management System</p>
                        <p>This is an automated message, please do not reply.</p>
                        <p>&copy; 2025 Laboratory Management. All rights reserved.</p>
                    </div>
                </div>
            </body>
            </html>
            """, otpType, otpCode);
    }
}
