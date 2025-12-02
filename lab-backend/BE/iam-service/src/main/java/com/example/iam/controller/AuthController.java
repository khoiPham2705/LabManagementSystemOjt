package com.example.iam.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.iam.dto.request.ChangePasswordRequest;
import com.example.iam.dto.request.ForgotPasswordRequest;
import com.example.iam.dto.request.LoginRequest;
import com.example.iam.dto.request.RegisterRequest;
import com.example.iam.dto.request.ResendOtpRequest;
import com.example.iam.dto.request.ResetPasswordRequest;
import com.example.iam.dto.request.VerifyOtpRequest;
import com.example.iam.dto.response.ApiResponse;
import com.example.iam.dto.response.LoginResponse;
import com.example.iam.dto.response.UserDTO;
import com.example.iam.service.AuthService;
import com.example.iam.service.UserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * Authentication Controller
 * Handles login, logout, and user profile operations
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "APIs for user authentication and password management")
public class AuthController {
    
    private final AuthService authService;
    private final UserService userService;
    
    @Value("${jwt.cookie-name}")
    private String cookieName;
    
    @Value("${jwt.expiration}")
    private long tokenExpiration;
    
    /**
     * User login
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletResponse response) {
        LoginResponse loginResponse = authService.login(request);
        
        // Set cookie with SameSite=None for cross-origin requests
        Cookie cookie = new Cookie(cookieName, loginResponse.getToken());
        cookie.setHttpOnly(true);
        cookie.setPath("/");
        cookie.setMaxAge((int) (tokenExpiration / 1000));
        cookie.setSecure(true); // Must be true for SameSite=None
        response.addCookie(cookie);
        
        // Add Set-Cookie header manually with SameSite=None for cross-origin support
        response.setHeader("Set-Cookie", 
            String.format("%s=%s; Path=/; Max-Age=%d; HttpOnly; Secure; SameSite=None",
                cookieName, loginResponse.getToken(), (int) (tokenExpiration / 1000)));
        
        return ResponseEntity.ok(ApiResponse.success(200, "Login successful", loginResponse));
    }
    
    /**
     * User registration with OTP verification
     */
    @PostMapping("/register")
    @Operation(
        summary = "Register new user",
        description = "Register a new user account. After successful registration, an OTP will be sent to the user's email for verification. The account will be in pending verification status until OTP is verified."
    )
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
        description = "User registration details",
        required = true,
        content = @Content(
            mediaType = "application/json",
            examples = {
                @ExampleObject(
                    name = "Valid Registration",
                    value = """
                        {
                            "fullName": "Nguyen Van A",
                            "email": "nguyenvana@example.com",
                            "password": "Password@123",
                            "confirmPassword": "Password@123",
                            "identifyNumber": "123456789",
                            "phoneNumber": "0987654321",
                            "gender": "MALE",
                            "dateOfBirth": "2000-01-31",
                            "address": "123 Main Street, Ho Chi Minh City"
                        }
                    """
                )
            }
        )
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "201",
            description = "User registered successfully. OTP sent to email.",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                        {
                            "status": 201,
                            "message": "Please verify your email using the OTP sent to your email address",
                            "data": {
                                "email": "nguyenvana@example.com",
                                "fullName": "Nguyen Van A"
                            }
                        }
                    """
                )
            )
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "Validation failed",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                        {
                            "status": 400,
                            "message": "Validation failed",
                            "errors": {
                                "email": "Email is already in use",
                                "confirmPassword": "Confirm password does not match password"
                            }
                        }
                    """
                )
            )
        )
    })
    public ResponseEntity<ApiResponse<Map<String, String>>> register(@Valid @RequestBody RegisterRequest request) {
        ApiResponse<Map<String, String>> response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    /**
     * Verify OTP for registration
     */
    @PostMapping("/verify-otp")
    @Operation(
        summary = "Verify OTP for email verification",
        description = "Verify the OTP code sent to user's email after registration. Successfully verified users will have their account activated and can login."
    )
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "OTP verified successfully. Account is now active.",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                        {
                            "status": 200,
                            "message": "Email verified successfully",
                            "data": {
                                "email": "user@example.com",
                                "message": "Account verified successfully. You can now login."
                            }
                        }
                    """
                )
            )
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "Invalid OTP, expired OTP, or already verified",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                        {
                            "status": 400,
                            "message": "Invalid OTP code"
                        }
                    """
                )
            )
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "User not found",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                        {
                            "status": 404,
                            "message": "User not found"
                        }
                    """
                )
            )
        )
    })
    public ResponseEntity<ApiResponse<Void>> verifyOtp(@Valid @RequestBody VerifyOtpRequest request) {
        ApiResponse<Void> response = authService.verifyOTP(request.getEmail(), request.getOtpCode());
        return ResponseEntity.ok(response);
    }
    
    /**
     * Resend OTP for registration or forgot password
     */
    @PostMapping("/resend-otp")
    @Operation(
        summary = "Resend OTP code",
        description = "Resend OTP code for registration or forgot password. Minimum 30 seconds cooldown between resend requests."
    )
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
        description = "Email and OTP type for resending",
        required = true,
        content = @Content(
            mediaType = "application/json",
            examples = {
                @ExampleObject(
                    name = "Resend Registration OTP",
                    value = """
                        {
                            "email": "nguyenvana@example.com",
                            "otpType": "REGISTER"
                        }
                    """
                ),
                @ExampleObject(
                    name = "Resend Forgot Password OTP",
                    value = """
                        {
                            "email": "nguyenvana@example.com",
                            "otpType": "FORGOT_PASSWORD"
                        }
                    """
                )
            }
        )
    )
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "OTP resent successfully",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                        {
                            "status": 200,
                            "message": "OTP has been resent to your email address"
                        }
                    """
                )
            )
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "Invalid request or email already verified",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                        {
                            "status": 400,
                            "message": "Email is already verified. Please login instead."
                        }
                    """
                )
            )
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "User not found",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                        {
                            "status": 404,
                            "message": "User not found with email: nguyenvana@example.com"
                        }
                    """
                )
            )
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "429",
            description = "Too many requests - cooldown period not met",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                        {
                            "status": 429,
                            "message": "Please wait 25 seconds before requesting a new OTP"
                        }
                    """
                )
            )
        )
    })
    public ResponseEntity<ApiResponse<String>> resendOtp(@Valid @RequestBody ResendOtpRequest request) {
        ApiResponse<String> response = authService.resendOTP(request.getEmail(), request.getOtpType());
        return ResponseEntity.ok(response);
    }
    
    /**
     * User logout
     */
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(HttpServletResponse response) {
        Cookie cookie = new Cookie(cookieName, "");
        cookie.setHttpOnly(true);
        cookie.setPath("/");
        cookie.setMaxAge(0);
        cookie.setSecure(true); // Must match login cookie settings
        response.addCookie(cookie);
        
        // Also set via header with SameSite=None
        response.setHeader("Set-Cookie", 
            String.format("%s=; Path=/; Max-Age=0; HttpOnly; Secure; SameSite=None", cookieName));
        
        return ResponseEntity.ok(ApiResponse.success(200, "Logged out"));
    }
    
    /**
     * Get current user profile
     */
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserDTO>> getMe(Authentication authentication) {
        String userId = (String) authentication.getPrincipal();
        UserDTO user = authService.getMe(userId);
        return ResponseEntity.ok(ApiResponse.success(200, "User retrieved", user));
    }
    
    /**
     * Change password for authenticated user
     * Required: Valid JWT token (from cookie)
     */
    @PutMapping("/change-password")
    @SecurityRequirement(name = "bearer-jwt")
    @Operation(
        summary = "Change user password",
        description = "Allow an authenticated user to change their own password. " +
                     "This API verifies the current password, checks that the new password is different from the old one, " +
                     "and ensures the confirm password matches. No specific role or privilege is required — only a valid authentication token (JWT in cookie)."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Password updated successfully",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                        {
                          "status": 200,
                          "message": "Password updated successfully",
                          "data": null
                        }
                        """
                )
            )
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "Validation failed - One or more input fields are missing or invalid",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    name = "Validation Errors",
                    value = """
                        {
                          "status": 400,
                          "message": "Validation failed",
                          "data": {
                            "oldPassword": "The provided old password is incorrect",
                            "newPassword": "The new password cannot be the same as the old one",
                            "confirmPassword": "Must match newPassword"
                          }
                        }
                        """
                )
            )
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "401",
            description = "Unauthenticated - Missing or invalid token in cookie",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                        {
                          "status": 401,
                          "message": "Unauthenticated",
                          "error": "Invalid or expired token"
                        }
                        """
                )
            )
        )
    })
    public ResponseEntity<ApiResponse<Void>> changePassword(
            @Valid @RequestBody ChangePasswordRequest request,
            Authentication authentication) {
        
        // Get current user ID from JWT token
        String userId = (String) authentication.getPrincipal();
        
        // Change password
        userService.changePassword(
            userId,
            request.getOldPassword(),
            request.getNewPassword(),
            request.getConfirmPassword()
        );
        
        return ResponseEntity.ok(ApiResponse.success(200, "Password updated successfully", null));
    }
    
    /**
     * Forgot Password - Send OTP
     */
    @PostMapping("/forgot-password")
    @Operation(
        summary = "Request password reset OTP",
        description = "Send OTP code to user's email for password reset. The OTP is valid for 10 minutes."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "OTP sent successfully",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                        {
                          "status": 200,
                          "message": "Password reset OTP has been sent to your email",
                          "data": null
                        }
                        """
                )
            )
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "User not found with this email",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                        {
                          "status": 404,
                          "message": "User not found with email: user@example.com"
                        }
                        """
                )
            )
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "Account not verified or locked",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                        {
                          "status": 400,
                          "message": "Account not verified. Please verify your account first."
                        }
                        """
                )
            )
        )
    })
    public ResponseEntity<ApiResponse<Void>> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request) {
        
        return ResponseEntity.ok(authService.forgotPassword(request.getEmail()));
    }
    
    /**
     * Resend OTP for Forgot Password
     */
    @PostMapping("/forgot-password/resend-otp")
    @Operation(
        summary = "Resend password reset OTP",
        description = "Resend a new OTP code to user's email for password reset"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "OTP resent successfully",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                        {
                          "status": 200,
                          "message": "New OTP has been sent to your email",
                          "data": null
                        }
                        """
                )
            )
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "No OTP request found",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                        {
                          "status": 400,
                          "message": "No OTP request found. Please request forgot password first."
                        }
                        """
                )
            )
        )
    })
    public ResponseEntity<ApiResponse<String>> resendForgotPasswordOTP(
            @Valid @RequestBody ForgotPasswordRequest request) {
        
        return ResponseEntity.ok(authService.resendOTP(request.getEmail(), "FORGOT_PASSWORD"));
    }
    
    /**
     * Verify OTP for Forgot Password
     */
    @PostMapping("/forgot-password/verify-otp")
    @Operation(
        summary = "Verify password reset OTP",
        description = "Verify the OTP code sent to user's email before allowing password reset"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "OTP verified successfully",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                        {
                          "status": 200,
                          "message": "OTP verified successfully. You can now reset your password.",
                          "data": null
                        }
                        """
                )
            )
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "Invalid or expired OTP",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                        {
                          "status": 400,
                          "message": "Invalid OTP"
                        }
                        """
                )
            )
        )
    })
    public ResponseEntity<ApiResponse<Void>> verifyForgotPasswordOTP(
            @Valid @RequestBody VerifyOtpRequest request) {
        
        return ResponseEntity.ok(authService.verifyForgotPasswordOTP(request.getEmail(), request.getOtpCode()));
    }
    
    /**
     * Reset Password with OTP
     */
    @PostMapping("/reset-password")
    @Operation(
        summary = "Reset password with OTP",
        description = "Reset user password after OTP verification. The OTP will be validated again before resetting the password.",
        security = {} // This endpoint does not require authentication
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Password reset successfully",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                        {
                          "status": 200,
                          "message": "Password has been reset successfully. You can now login with your new password.",
                          "data": null
                        }
                        """
                )
            )
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "Invalid OTP or validation failed",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                        {
                          "status": 400,
                          "message": "Invalid OTP"
                        }
                        """
                )
            )
        )
    })
    public ResponseEntity<ApiResponse<Void>> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request) {
        
        return ResponseEntity.ok(authService.resetPassword(
            request.getEmail(), 
            request.getOtpCode(), 
            request.getNewPassword(),
            request.getConfirmPassword()
        ));
    }
    
    /**
     * Verify email or password reset by clicking link in email (token-based verification)
     * This endpoint allows users to verify without entering OTP code manually
     */
    @GetMapping("/verify")
    @Operation(
        summary = "Verify by token from email link",
        description = "Verify email or password reset by clicking the link in the email. " +
                     "For registration: Activates the user account. " +
                     "For password reset: Returns OTP code to use in reset password form."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Verification successful",
            content = @Content(
                mediaType = "application/json",
                examples = {
                    @ExampleObject(
                        name = "Registration Verification",
                        value = """
                            {
                              "status": 200,
                              "message": "Email verified successfully! You can now login with your account.",
                              "data": {
                                "email": "user@example.com",
                                "fullName": "Nguyen Van A"
                              }
                            }
                            """
                    ),
                    @ExampleObject(
                        name = "Password Reset Verification",
                        value = """
                            {
                              "status": 200,
                              "message": "Verification link is valid. You can now reset your password.",
                              "data": {
                                "email": "user@example.com",
                                "fullName": "Nguyen Van A",
                                "otpCode": "123456"
                              }
                            }
                            """
                    )
                }
            )
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "Invalid or expired token",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                        {
                          "status": 400,
                          "message": "Invalid or expired verification link"
                        }
                        """
                )
            )
        )
    })
    public ResponseEntity<ApiResponse<Map<String, String>>> verifyByToken(
            @io.swagger.v3.oas.annotations.Parameter(description = "Verification token from email link", required = true)
            @org.springframework.web.bind.annotation.RequestParam String token,
            @io.swagger.v3.oas.annotations.Parameter(description = "Verification type: REGISTER or FORGOT_PASSWORD", required = true)
            @org.springframework.web.bind.annotation.RequestParam String type) {
        
        ApiResponse<Map<String, String>> response = authService.verifyByToken(token, type);
        return ResponseEntity.ok(response);
    }
    
}