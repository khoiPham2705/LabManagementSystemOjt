package com.example.iam.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.iam.dto.request.LoginRequest;
import com.example.iam.dto.response.ApiResponse;
import com.example.iam.dto.response.LoginResponse;
import com.example.iam.dto.response.UserDTO;
import com.example.iam.service.AuthService;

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
public class AuthController {
    
    private final AuthService authService;
    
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
    
}