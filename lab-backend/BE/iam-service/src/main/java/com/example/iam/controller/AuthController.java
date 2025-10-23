package com.example.iam.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.iam.dto.request.ChangePasswordRequest;
import com.example.iam.dto.request.LoginRequest;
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
        
        // Set cookie
        Cookie cookie = new Cookie(cookieName, loginResponse.getToken());
        cookie.setHttpOnly(true);
        cookie.setPath("/");
        cookie.setMaxAge((int) (tokenExpiration / 1000));
        response.addCookie(cookie);
        
        return ResponseEntity.ok(ApiResponse.success(200, "Login successful", loginResponse));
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
        response.addCookie(cookie);
        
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
    
}